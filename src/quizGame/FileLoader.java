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
    public Integer timePerQuestion;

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
