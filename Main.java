import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

public final class Main {
    private static final int RENDER_SCALE = 2;
    private static final int CELL_WIDTH = 220 * RENDER_SCALE;
    private static final int CELL_HEIGHT = 100 * RENDER_SCALE;
    private static final int LEFT_MARGIN = 100 * RENDER_SCALE;
    private static final double TARGET_ASPECT_RATIO = Math.sqrt(2);
    private static final int MAX_DEFINITION_LENGTH = 35;
    private static final int WORDS_PER_PAGE = 300;
    private static final String FONT_FAMILY = "Noto Sans CJK SC";
    private static final int WORD_FONT_SIZE = 40 * RENDER_SCALE;
    private static final int PINYIN_FONT_SIZE = 15 * RENDER_SCALE;
    private static final int DEFINITION_FONT_SIZE = 10 * RENDER_SCALE;
    private static final Path INPUT_FILE = Path.of("pleco-out.txt");
    private static final Path OUTPUT_FILE = Path.of("output_image.jpg");
    private static final String PAGE_OUTPUT_FORMAT = "output_page_%03d.jpg";

    private Main() {
    }

    public static void paintStuff() {
        Extract.readInDictionary();
        List<String> words = readWords();
        renderPoster(words, OUTPUT_FILE);

        for (int start = 0, page = 1; start < words.size(); start += WORDS_PER_PAGE, page++) {
            int end = Math.min(start + WORDS_PER_PAGE, words.size());
            renderPoster(words.subList(start, end), Path.of(String.format(PAGE_OUTPUT_FORMAT, page)));
        }
    }

    private static void renderPoster(List<String> words, Path outputFile) {
        int columnCount = calculateColumnCount(words.size());
        int rowCount = (words.size() + columnCount - 1) / columnCount;
        int gridWidth = LEFT_MARGIN + columnCount * CELL_WIDTH;
        int gridHeight = rowCount * CELL_HEIGHT;
        int imageWidth = Math.max(gridWidth, (int) Math.ceil(gridHeight * TARGET_ASPECT_RATIO));
        int imageHeight = (int) Math.ceil(imageWidth / TARGET_ASPECT_RATIO);
        BufferedImage image = new BufferedImage(
                imageWidth, imageHeight, BufferedImage.TYPE_3BYTE_BGR);
        Font wordFont = new Font(FONT_FAMILY, Font.PLAIN, WORD_FONT_SIZE);
        Font pinyinFont = new Font(FONT_FAMILY, Font.PLAIN, PINYIN_FONT_SIZE);
        Font definitionFont = new Font(FONT_FAMILY, Font.PLAIN, DEFINITION_FONT_SIZE);

        try {
            Graphics2D graphics = image.createGraphics();
            try {
                drawWords(words, columnCount, graphics, wordFont, pinyinFont, definitionFont);
            } finally {
                graphics.dispose();
            }
            if (!ImageIO.write(image, "jpg", outputFile.toFile())) {
                throw new IOException("No JPEG writer is available");
            }
        } catch (IOException exception) {
            throw new UncheckedIOException("Unable to create " + outputFile, exception);
        }
    }

    private static List<String> readWords() {
        List<String> words = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(INPUT_FILE, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.isEmpty() && line.charAt(0) == '\uFEFF') {
                    line = line.substring(1);
                }
                if (Extract.getWordFromChinese(line) == null) {
                    System.err.println("Warning: no dictionary entry found for \"" + line + "\"");
                    continue;
                }
                words.add(line);
            }
        } catch (IOException exception) {
            throw new UncheckedIOException("Unable to read " + INPUT_FILE, exception);
        }

        return words;
    }

    private static int calculateColumnCount(int wordCount) {
        if (wordCount == 0) {
            return 1;
        }

        double cellAspectRatio = (double) CELL_WIDTH / CELL_HEIGHT;
        return Math.max(1, (int) Math.round(
                Math.sqrt(wordCount * TARGET_ASPECT_RATIO / cellAspectRatio)));
    }

    private static void drawWords(
            List<String> words,
            int columnCount,
            Graphics2D graphics,
            Font wordFont,
            Font pinyinFont,
            Font definitionFont) {
        for (int index = 0; index < words.size(); index++) {
            String line = words.get(index);
            Word word = Extract.getWordFromChinese(line);
            int column = index % columnCount;
            int row = index / columnCount;
            int x = LEFT_MARGIN + CELL_WIDTH * column;
            int y = CELL_HEIGHT * (row + 1);

            graphics.setFont(wordFont);
            graphics.drawString(line, x, y);

            String pinyin = word.getPinyinWithTones();
            String definition = word.getDefinition();
            if (definition.length() > MAX_DEFINITION_LENGTH) {
                definition = definition.substring(0, MAX_DEFINITION_LENGTH);
            }

            graphics.setFont(pinyinFont);
            graphics.drawString(pinyin, x, y + CELL_HEIGHT / 4);
            graphics.setFont(definitionFont);
            graphics.drawString(definition, x, y + CELL_HEIGHT / 2);
        }
    }

    public static void main(String[] args) {
        paintStuff();
    }
}
