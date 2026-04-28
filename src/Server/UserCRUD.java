package Server;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserCRUD {
    private final Connection connection;

    public UserCRUD(Connection connection) {
        this.connection = connection;
    }

    public User findUser(String username) {
        String sql = "SELECT username FROM users WHERE BINARY username = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return new User(
                            resultSet.getString("username"),
                            0
                    );
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to look up user: " + username, e);
        }
        return null;
    }

    public boolean usernameExists(String username) {
        return findUser(username) != null;
    }

    public boolean passwordMatches(String username, String password) {
        String sql = "SELECT password FROM users WHERE BINARY username = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return false;
                }
                String storedPassword = resultSet.getString("password");
                return storedPassword != null && storedPassword.equals(password);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to verify password for user: " + username, e);
        }
    }

    public User registerUser(String username, String password) {
        String sql = "INSERT INTO users(username, password, score_quiz_0, score_quiz_1, score_quiz_2, score_quiz_3) " +
                "VALUES (?, ?, 0, 0, 0, 0)";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, password);
            statement.executeUpdate();
            return new User(username, 0);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to register user: " + username, e);
        }
    }

    public User loginUser(String username, String password) {
        if (!passwordMatches(username, password)) {
            return null;
        }
        return findUser(username);
    }

    public void updateHighScore(String username, String scoreColumn, int newScore) {
        String sql = "UPDATE users SET " + scoreColumn + " = GREATEST(" + scoreColumn + ", ?) WHERE username = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, newScore);
            statement.setString(2, username);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update score for user: " + username, e);
        }
    }

    public List<User> getTopUsers(int limit) {
        String sql = "SELECT username, score FROM users ORDER BY score DESC, username ASC LIMIT ?";
        List<User> users = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, limit);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    users.add(new User(
                            resultSet.getString("username"),
                            resultSet.getInt("score")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to read leaderboard.", e);
        }

        return users;
    }

    public List<User> getTopUsersByQuiz(String scoreColumn, int limit) {
        String sql = "SELECT username, " + scoreColumn + " AS quiz_score " +
                "FROM users ORDER BY " + scoreColumn + " DESC, username ASC LIMIT ?";

        List<User> users = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, limit);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    users.add(new User(
                            resultSet.getString("username"),
                            resultSet.getInt("quiz_score")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to read leaderboard.", e);
        }

        return users;
    }
}
