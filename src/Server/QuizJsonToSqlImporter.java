package Server;

import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.Reader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class QuizJsonToSqlImporter {

    // Change these to match your database
    private static final String DB_URL = "jdbc:mysql://localhost:3306/userdb";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "root1234";

    // Change these if your JSON files are elsewhere
    private static final String[] QUIZ_FILES = {
            "src/Server/resources/jsonFiles/questions0.json",
            "src/Server/resources/jsonFiles/questions1.json",
            "src/Server/resources/jsonFiles/questions2.json",
            "src/Server/resources/jsonFiles/questions3.json"
    };

    public static void main(String[] args) {
        Gson gson = new Gson();

        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            createQuizCatalogTable(connection);

            for (int i = 0; i < QUIZ_FILES.length; i++) {
                String filePath = QUIZ_FILES[i];
                QuizFile quizFile = readQuizFile(gson, filePath);

                String tableName = "quiz_" + i;
                createQuizTable(connection, tableName);
                clearQuizTable(connection, tableName);
                upsertQuizCatalog(connection, i, quizFile.quizName, tableName);
                insertQuestions(connection, tableName, quizFile.questions);

                System.out.println("Imported: " + quizFile.quizName + " -> " + tableName);
            }

            System.out.println("All quiz files imported successfully.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static QuizFile readQuizFile(Gson gson, String filePath) throws FileNotFoundException {
        try (Reader reader = new FileReader(filePath)) {
            QuizFile quizFile = gson.fromJson(reader, QuizFile.class);
            if (quizFile == null) {
                throw new RuntimeException("Could not read quiz file: " + filePath);
            }
            if (quizFile.quizName == null || quizFile.quizName.isBlank()) {
                throw new RuntimeException("Quiz name is missing in: " + filePath);
            }
            if (quizFile.questions == null) {
                quizFile.questions = new ArrayList<>();
            }
            return quizFile;
        } catch (Exception e) {
            throw new RuntimeException("Failed to load JSON file: " + filePath, e);
        }
    }

    private static void createQuizCatalogTable(Connection connection) throws SQLException {
        String sql = """
            CREATE TABLE IF NOT EXISTS quiz_catalog (
                quiz_index INT PRIMARY KEY,
                quiz_name VARCHAR(255) NOT NULL,
                table_name VARCHAR(255) NOT NULL UNIQUE
            )
            """;

        try (Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    private static void createQuizTable(Connection connection, String tableName) throws SQLException {
        String sql = String.format("""
            CREATE TABLE IF NOT EXISTS %s (
                id INT AUTO_INCREMENT PRIMARY KEY,
                question_text TEXT NOT NULL,
                choice_a VARCHAR(255) NOT NULL,
                choice_b VARCHAR(255) NOT NULL,
                choice_c VARCHAR(255) NOT NULL,
                choice_d VARCHAR(255) NOT NULL,
                answer_index INT NOT NULL,
                image_path VARCHAR(255),
                time_limit_seconds INT NOT NULL
            )
            """, tableName);

        try (Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    private static void clearQuizTable(Connection connection, String tableName) throws SQLException {
        String sql = "DELETE FROM " + tableName;
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(sql);
        }
    }

    private static void upsertQuizCatalog(Connection connection, int quizIndex, String quizName, String tableName)
            throws SQLException {

        String sql = """
            INSERT INTO quiz_catalog (quiz_index, quiz_name, table_name)
            VALUES (?, ?, ?)
            ON DUPLICATE KEY UPDATE
                quiz_name = VALUES(quiz_name),
                table_name = VALUES(table_name)
            """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, quizIndex);
            statement.setString(2, quizName);
            statement.setString(3, tableName);
            statement.executeUpdate();
        }
    }

    private static void insertQuestions(Connection connection, String tableName, List<QuestionJson> questions)
            throws SQLException {

        String sql = String.format("""
            INSERT INTO %s
            (question_text, choice_a, choice_b, choice_c, choice_d, answer_index, image_path, time_limit_seconds)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """, tableName);

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (QuestionJson question : questions) {
                validateQuestion(question);

                statement.setString(1, question.question);
                statement.setString(2, question.choices.get(0));
                statement.setString(3, question.choices.get(1));
                statement.setString(4, question.choices.get(2));
                statement.setString(5, question.choices.get(3));
                statement.setInt(6, question.answer);
                statement.setString(7, question.image == null ? "" : question.image);
                statement.setInt(8, question.time);
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private static void validateQuestion(QuestionJson question) {
        if (question == null) {
            throw new RuntimeException("Question entry is null.");
        }
        if (question.question == null || question.question.isBlank()) {
            throw new RuntimeException("Question text is missing.");
        }
        if (question.choices == null || question.choices.size() != 4) {
            throw new RuntimeException("Each question must have exactly 4 choices: " + question.question);
        }
        if (question.answer < 1 || question.answer > 4) {
            throw new RuntimeException("Answer must be between 1 and 4: " + question.question);
        }
        if (question.time <= 0) {
            throw new RuntimeException("Time must be greater than 0: " + question.question);
        }
    }

    private static class QuizFile {
        @SerializedName("quizName")
        String quizName;

        @SerializedName("questions")
        List<QuestionJson> questions;
    }

    private static class QuestionJson {
        @SerializedName("question")
        String question;

        @SerializedName("choices")
        List<String> choices;

        @SerializedName("answer")
        int answer;

        @SerializedName("image")
        String image;

        @SerializedName("time")
        int time;
    }
}
