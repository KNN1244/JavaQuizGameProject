package Server;

import java.sql.*;

public class UserCRUD {
    private Connection connection;

    public UserCRUD(Connection connection) {
        this.connection = connection;
    }

    public void listUsers() {
        String sql = "SELECT * FROM users";
        try {
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(sql);
            System.out.println("Current users: ");
            while (resultSet.next()) {
                System.out.println(resultSet.getInt("id") + " | "
                        + resultSet.getString("username"));
            }
        } catch (SQLException e) {
            System.out.println("Error listing users: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public User getUser(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ?";
        try {
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setString(1, username);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                int score = resultSet.getInt("score");
                System.out.println("Welcome back "
                        + username + "highest score = " + score);
            } else {
                return addUser(username, password);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new User(username, 0);
    }

    public User addUser(String username, String password) {
        String sql = "INSERT INTO users(username, password) VALUES (?, ?)";
        try {
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setString(1, username);
            preparedStatement.setString(2, password);
            preparedStatement.executeUpdate();
            System.out.println("New user registration: " + username);
            return new User(username, 0);

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new User(username, 0);
    }

    public void updateUser(int id, String username) {
        String sql = "UPDATE users SET username = ? WHERE id = ?";
        try {
            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setInt(2, id);
            int rows = pstmt.executeUpdate();
            System.out.println(rows > 0 ? "User updated: " + username : "User not found");
        } catch (SQLException e) {
            System.out.println("Error updating user: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void deleteUser(int id) {
        String sql = "DELETE FROM users WHERE id = ?";
        try {
            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.setInt(1, id);
            int rows = pstmt.executeUpdate();
            System.out.println(rows > 0 ? "User deleted with id: " + id : "User not found on id: " + id);
        } catch (SQLException e) {
            System.out.println("Error deleting user: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
