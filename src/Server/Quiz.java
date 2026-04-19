package Server;

import java.util.Collections;
import java.util.List;

public class Quiz {
    private final String quizName;
    private final List<Question> questions;

    public Quiz(String quizName, List<Question> questions) {
        this.quizName = quizName;
        this.questions = questions;
    }

    public String getQuizName() {
        return quizName;
    }

    public List<Question> getQuestions() {return questions;}

    public void shuffleQuestions() {
        Collections.shuffle(questions);
    }

    public void shuffleAnswers() {
        for (Question q : questions) {
            List<String> options = q.getOptions();
            int correctIndex = q.getCorrectIndex();

            String correctAnswer = options.get(correctIndex);
            Collections.shuffle(options);

            int newCorrectIndex = options.indexOf(correctAnswer);

            q.setOptions(options);
            q.setCorrectIndex(newCorrectIndex);
        }
    }
}
