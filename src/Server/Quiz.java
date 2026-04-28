package Server;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Quiz {
    private final String quizName;
    private final List<Question> questions;

    public Quiz(String quizName, List<Question> questions) {
        this.quizName = quizName;
        this.questions = new ArrayList<>(questions);
    }

    public Quiz copy() {
        List<Question> copiedQuestions = new ArrayList<>();
        for (Question question : questions) {
            copiedQuestions.add(question.copy());
        }
        return new Quiz(quizName, copiedQuestions);
    }

    public String getQuizName() {
        return quizName;
    }

    public List<Question> getQuestions() {
        return new ArrayList<>(questions);
    }

    public void shuffleQuestions() {
        Collections.shuffle(questions);
    }

    public void shuffleAnswers() {
        for (Question question : questions) {
            List<String> options = question.getOptions();
            int correctIndex = question.getCorrectIndex();
            String correctAnswer = options.get(correctIndex);

            Collections.shuffle(options);
            int newCorrectIndex = options.indexOf(correctAnswer);

            question.setOptions(options);
            question.setCorrectIndex(newCorrectIndex);
        }
    }
}
