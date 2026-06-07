package com.example.lingoflow.model;

public class Word {
    private int id;
    private String word;
    private String translation;
    private String pronunciation;
    private String category;
    private String language;
    private boolean isLearned;
    private int timesTested;
    private int timesCorrect;

    public Word(int id, String word, String translation, String pronunciation, String category, String language, boolean isLearned, int timesTested, int timesCorrect) {
        this.id = id;
        this.word = word;
        this.translation = translation;
        this.pronunciation = pronunciation;
        this.category = category;
        this.language = language;
        this.isLearned = isLearned;
        this.timesTested = timesTested;
        this.timesCorrect = timesCorrect;
    }

    public int getId() { return id; }
    public String getWord() { return word; }
    public String getTranslation() { return translation; }
    public String getPronunciation() { return pronunciation; }
    public String getCategory() { return category; }
    public String getLanguage() { return language; }
    public boolean isLearned() { return isLearned; }
    public int getTimesTested() { return timesTested; }
    public int getTimesCorrect() { return timesCorrect; }

    public void setLearned(boolean learned) { isLearned = learned; }
    public void setTimesTested(int timesTested) { this.timesTested = timesTested; }
    public void setTimesCorrect(int timesCorrect) { this.timesCorrect = timesCorrect; }
}
