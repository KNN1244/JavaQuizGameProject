package Server;

import javax.swing.*;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Server {
    public static final int PORT = 8081;
    public static final int queueLength = 10;
    public static List<Quiz> quizzes = new ArrayList<>();
    public static int numberOfQuizes = 4;
    public static int currentQuizIdx = 0;
    public static boolean startServer = true;

    public static void main(String[] args) throws IOException {
        System.out.println("Loading Quizzes...");
        loadQuizzes();

        System.out.println("Loading Frame...");
        ServerFrame frame = new ServerFrame();
        frame.setSize(800, 600);
        frame.setTitle("Kaung's Quiz Game Server");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        System.out.println("Game Server starting...");
        if (startServer) {
            try {
                Connection connection = DBConnection.getConnection();
                ServerSocket serverSocket = new ServerSocket(PORT, queueLength);
                System.out.println("Server is listening on port " + PORT);
                Socket socket = serverSocket.accept();
                System.out.println("Client connected: " + socket);
                ClientHandler client = new ClientHandler(frame, socket, connection, quizzes.get(currentQuizIdx).getQuestions());
                client.startIOStreams();
                client.registerUser();
                client.sendQuestionAndReceiveAnswers();
                System.out.println("Game Server started!");
            } catch (IOException e) {
                e.printStackTrace();
                System.out.println("IO exception on Server: " + e);
            } catch (SQLException e) {
                e.printStackTrace();
                System.out.println("SQL exception on Server: " + e);
            }
        }
    }

    private static void loadQuizzes() {
        FileLoader fileLoader = new FileLoader();
        for (int i = 0; i < numberOfQuizes; i++) {
            quizzes.add(fileLoader.loadQuiz(i));
            System.out.println("Loaded Quiz " + i);
        }
    }
}

