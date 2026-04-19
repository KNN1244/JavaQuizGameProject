package Server;


import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class FileLoader {

    // Create a quiz object by parsing info into question objects
    public Quiz loadQuiz(int index) {
        try {
            String content = new String(Files.readAllBytes(Paths.get("src/Server/resources/jsonFiles/questions" + index + ".json")));
            JSONObject quizObject = new JSONObject(content);

            String quizName = quizObject.getString("quizName");
            JSONArray questionsArray = quizObject.getJSONArray("questions");
            List<Question> questions = new ArrayList<>();

            // get the question and make Question Objects
            for (int i = 0; i < questionsArray.length(); i++) {
                JSONObject q = questionsArray.getJSONObject(i);

                String questionText = q.getString("question");

                JSONArray choicesArray = q.getJSONArray("choices");
                List<String> options = new ArrayList<>();

                for (int j = 0; j < choicesArray.length(); j++) {
                    options.add(choicesArray.getString(j));
                }

                int correctIndex = q.getInt("answer");
                String imagePath = q.getString("image");
                int time = q.getInt("time");

                // Create Question object
                Question question = new Question(questionText, options, correctIndex, imagePath, time);

                questions.add(question);
            }
            return new Quiz(quizName, questions);

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    public List<String> getQuizNames(int numberOfQuizzes) {
        List<String> quizNames = new ArrayList<>();
        try {
            for (int i = 1; i <= numberOfQuizzes; i++) {
                String content = new String(Files.readAllBytes(Paths.get("src/quizGame/resources/jsonFiles/questions" + i + ".json")));
                JSONObject quizObject = new JSONObject(content);
                quizNames.add(quizObject.getString("quizName"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return quizNames;
    }
}
