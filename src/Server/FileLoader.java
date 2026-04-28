package Server;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class FileLoader {

    public Quiz loadQuiz(int quizNumber) {
        Path path = findQuizFile(quizNumber);
        if (path == null) {
            throw new RuntimeException("Could not find questions" + quizNumber + ".json in any known quiz directory.");
        }

        try {
            String content = Files.readString(path);
            JSONObject quizObject = new JSONObject(content);

            String quizName = quizObject.getString("quizName");
            JSONArray questionsArray = quizObject.getJSONArray("questions");
            List<Question> questions = new ArrayList<>();

            for (int i = 0; i < questionsArray.length(); i++) {
                JSONObject q = questionsArray.getJSONObject(i);

                String questionText = q.getString("question");
                JSONArray choicesArray = q.getJSONArray("choices");
                List<String> options = new ArrayList<>();

                for (int j = 0; j < choicesArray.length(); j++) {
                    options.add(choicesArray.getString(j));
                }

                int correctIndex = q.getInt("answer") - 1;
                String imagePath = q.optString("image", "");
                int time = q.optInt("time", 10);

                questions.add(new Question(questionText, options, correctIndex, imagePath, time));
            }

            return new Quiz(quizName, questions);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read quiz file: " + path, e);
        }
    }

    public List<String> getQuizNames(int numberOfQuizzes) {
        List<String> quizNames = new ArrayList<>();
        for (int i = 0; i < numberOfQuizzes; i++) {
            quizNames.add(loadQuiz(i).getQuizName());
        }
        return quizNames;
    }

    private Path findQuizFile(int quizNumber) {
        String fileName = "questions" + quizNumber + ".json";
        Path candidate = Path.of("src/Server/resources/jsonFiles" , fileName);
        if (Files.exists(candidate)) {
            return candidate;
        }
        return null;
    }
}
