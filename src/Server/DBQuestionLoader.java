package Server;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DBQuestionLoader {

    public Quiz loadQuiz(int quizIndex) {
        String quizName = getQuizName(quizIndex);
        String tableName = getQuizTableName(quizIndex);

        List<Question> questions = new ArrayList<>();

        String sql = "SELECT question_text, choice_a, choice_b, choice_c, choice_d, answer_index, image_path, time_limit_seconds " +
                "FROM " + tableName + " ORDER BY id";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                String questionText = resultSet.getString("question_text");

                List<String> options = new ArrayList<>();
                options.add(resultSet.getString("choice_a"));
                options.add(resultSet.getString("choice_b"));
                options.add(resultSet.getString("choice_c"));
                options.add(resultSet.getString("choice_d"));

                int correctIndex = resultSet.getInt("answer_index") - 1;
                String imagePath = resultSet.getString("image_path");
                int time = resultSet.getInt("time_limit_seconds");

                questions.add(new Question(questionText, options, correctIndex, imagePath, time));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to load quiz from table: " + tableName, e);
        }

        if (questions.isEmpty()) {
            throw new RuntimeException("Quiz table is empty: " + tableName);
        }

        return new Quiz(quizName, questions);
    }

    public List<String> getQuizNames() {
        List<String> quizNames = new ArrayList<>();

        String sql = "SELECT quiz_name FROM quiz_catalog ORDER BY quiz_index";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                quizNames.add(resultSet.getString("quiz_name"));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to load quiz names from quiz_catalog.", e);
        }

        return quizNames;
    }

    public int getQuizCount() {
        String sql = "SELECT COUNT(*) FROM quiz_catalog";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {
                return resultSet.getInt(1);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to count quizzes in quiz_catalog.", e);
        }

        return 0;
    }

    private String getQuizName(int quizIndex) {
        String sql = "SELECT quiz_name FROM quiz_catalog WHERE quiz_index = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, quizIndex);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getString("quiz_name");
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to load quiz name for index " + quizIndex, e);
        }

        throw new RuntimeException("Quiz index not found in quiz_catalog: " + quizIndex);
    }

    private String getQuizTableName(int quizIndex) {
        String sql = "SELECT table_name FROM quiz_catalog WHERE quiz_index = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, quizIndex);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getString("table_name");
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to load quiz table name for index " + quizIndex, e);
        }

        throw new RuntimeException("Quiz index not found in quiz_catalog: " + quizIndex);
    }
}
