public class Word {
    private String traditionalChinese;
    private String simplifiedChinese;
    private String pinyinNoTones;
    private String pinyinWithTones;
    private String definition;

    public Word() {
    }

    public Word(
            String traditionalChinese,
            String simplifiedChinese,
            String pinyinNoTones,
            String pinyinWithTones,
            String definition) {
        this.traditionalChinese = traditionalChinese;
        this.simplifiedChinese = simplifiedChinese;
        this.pinyinNoTones = pinyinNoTones;
        this.pinyinWithTones = pinyinWithTones;
        this.definition = definition;
    }

    public String getTraditionalChinese() {
        return traditionalChinese;
    }

    public String getSimplifiedChinese() {
        return simplifiedChinese;
    }

    public String getPinyinNoTones() {
        return pinyinNoTones;
    }

    public String getPinyinWithTones() {
        return pinyinWithTones;
    }

    public String getDefinition() {
        return definition;
    }

    public void setTraditionalChinese(String traditionalChinese) {
        this.traditionalChinese = traditionalChinese;
    }

    public void setSimplifiedChinese(String simplifiedChinese) {
        this.simplifiedChinese = simplifiedChinese;
    }

    public void setPinyinNoTones(String pinyinNoTones) {
        this.pinyinNoTones = pinyinNoTones;
    }

    public void setPinyinWithTones(String pinyinWithTones) {
        this.pinyinWithTones = pinyinWithTones;
    }

    public void setDefinition(String definition) {
        this.definition = definition;
    }

    public String getFileOutput() {
        return traditionalChinese + " " + simplifiedChinese + " ["
                + pinyinWithTones + "] /" + definition;
    }

    public String getSpecialOutput() {
        return pinyinNoTones + " " + traditionalChinese + " " + simplifiedChinese
                + " [" + pinyinWithTones + "] /" + definition;
    }

    @Override
    public int hashCode() {
        return simplifiedChinese.hashCode();
    }
}
