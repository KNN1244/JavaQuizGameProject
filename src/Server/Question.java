package Server;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Question implements Serializable {
    private final String question;
    private List<String> options;
    private int correctIndex;
    private final String imagePath;
    private final int time;

    public Question(String question, List<String> options, int correctIndex, String imagePath, int time) {
        this.question = question;
        this.options = new ArrayList<>(options);
        this.correctIndex = correctIndex;
        this.imagePath = imagePath;
        this.time = time;
    }

    public Question copy() {
        return new Question(question, new ArrayList<>(options), correctIndex, imagePath, time);
    }

    public void setOptions(List<String> options) {
        this.options = new ArrayList<>(options);
    }

    public void setCorrectIndex(int correctIndex) {
        this.correctIndex = correctIndex;
    }

    public String getQuestion() {
        return question;
    }

    public List<String> getOptions() {
        return new ArrayList<>(options);
    }

    public int getCorrectIndex() {
        return correctIndex;
    }

    public String getImagePath() {
        return imagePath;
    }

    public int getTime() {
        return time;
    }
}
