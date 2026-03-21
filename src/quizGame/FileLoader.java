package quizGame;

import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class FileLoader {
    public List<List<String>> questionPairs;
    public List<Integer> correctAnswers;
    public List<String> imagePaths;
    public Integer timePerQuestion;

    public void readJSONFile(int index) {
        try {
            questionPairs = new ArrayList<>();
            correctAnswers = new ArrayList<>();
            imagePaths = new ArrayList<>();

            //getFileNames("src/quizGame/resources/jsonFiles");

            String content = new String(
                    Files.readAllBytes(Paths.get("src/quizGame/resources/jsonFiles/questions" + index + ".json"))
            );
            JSONObject quizObject = new JSONObject(content);
            timePerQuestion = quizObject.getInt("timePerQuestion");

            JSONArray questionsArray = quizObject.getJSONArray("questions");
            for (int i = 0; i < questionsArray.length(); i++) {
                JSONObject q = questionsArray.getJSONObject(i);
                List<String> questionList = new ArrayList<>();
                // question text
                questionList.add(q.getString("question"));

                // answer choices
                JSONArray choices = q.getJSONArray("choices");
                for (int j = 0; j < choices.length(); j++) {
                    questionList.add(choices.getString(j));
                }

                questionPairs.add(questionList);

                // correct answer index
                correctAnswers.add(q.getInt("answer"));

                // image path
                imagePaths.add(q.getString("image"));
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public List<String> getQuizNames() {
        try {
            List<String> quizNames = new ArrayList<>();
            for (int i = 1; i <= Main.numberOfQuizes; i++) {
                String content = new String(
                        Files.readAllBytes(Paths.get("src/quizGame/resources/jsonFiles/questions" + i + ".json"))
                );
                JSONObject quizObject = new JSONObject(content);
                quizNames.add(quizObject.getString("quizName"));
            }
            return quizNames;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public List<String> getFileNames(String directoryPath) {
        String path = directoryPath;
        try (Stream<Path> list = Files.list(Paths.get(path))) {
            List<String> fileNames = list
                    .filter(Files::isRegularFile) // Filters out directories
                    .map(Path::getFileName)       // Maps Path objects to their file names
                    .map(Path::toString)          // Converts Path objects to Strings
                    .toList();                    // Collects names into a List
            return fileNames;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
