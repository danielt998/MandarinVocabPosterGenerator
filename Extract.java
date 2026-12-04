import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public final class Extract {
    private static final String DEFAULT_DICTIONARY_FILENAME = "cedict_ts.u8";
    private static final char COMMENT_CHARACTER = '#';
    private static final Map<String, Word> simplifiedMapping = new HashMap<>();
    private static final Map<String, Word> traditionalMapping = new HashMap<>();

    private Extract() {
    }

    public static void readInDictionary() {
        readInDictionary(DEFAULT_DICTIONARY_FILENAME);
    }

    public static void readInDictionary(String filename) {
        simplifiedMapping.clear();
        traditionalMapping.clear();

        try (BufferedReader reader = Files.newBufferedReader(
                Path.of(filename), StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isEmpty() || line.charAt(0) == COMMENT_CHARACTER) {
                    continue;
                }

                String[] definitionParts = line.split(" /", 2);
                String[] wordParts = definitionParts[0].split("\\[", 2);
                String[] chineseParts = wordParts[0].trim().split("\\s+");
                String pinyin = wordParts[1].replace("]", "");
                String definition = definitionParts.length > 1 ? definitionParts[1] : "";

                Word word = new Word(
                        chineseParts[0],
                        chineseParts[1],
                        pinyin.replaceAll("[12345 ]", "").toLowerCase(),
                        pinyin.toLowerCase(),
                        definition);
                simplifiedMapping.put(word.getSimplifiedChinese(), word);
                traditionalMapping.put(word.getTraditionalChinese(), word);
            }
        } catch (IOException exception) {
            throw new UncheckedIOException("Unable to read dictionary: " + filename, exception);
        }
    }

    public static Word getWordFromChinese(char character) {
        return getWordFromChinese(String.valueOf(character));
    }

    public static Word getWordFromChinese(String chineseWord) {
        Word simplified = getWordFromSimplifiedChinese(chineseWord);
        return simplified != null ? simplified : getWordFromTraditionalChinese(chineseWord);
    }

    public static Word getWordFromTraditionalChinese(String chineseWord) {
        return traditionalMapping.get(chineseWord);
    }

    public static Word getWordFromSimplifiedChinese(String chineseWord) {
        return simplifiedMapping.get(chineseWord);
    }
}
