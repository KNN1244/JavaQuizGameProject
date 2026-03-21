package Server;


import Server.Question;

import javax.swing.*;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class Server {
    public static final int PORT = 42000;
    public static final int queueLength = 10;
    public static List<Question> questions = new ArrayList<>();

    public static void main(String[] args) throws IOException {
        loadSampleQuestions();
        System.out.println("Game Server started...");

        ServerFrame frame = new ServerFrame();
        frame.setSize(800, 600);
        frame.setTitle("Trivia Game_by Bryan");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        try {
            ServerSocket serverSocket = new ServerSocket(PORT, queueLength);
            Socket socket = serverSocket.accept();
            ClientHandler client = new ClientHandler(frame, socket, questions);
            client.sendQuestionsReceiveAnswers();
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    private static void loadSampleQuestions() {
        questions.add(new Question("What is the capital of France?",
                new String[]{"Paris", "London", "Berlin", "Rome"}, 0));
        questions.add(new Question("Which planet is known as the Red Planet?",
                new String[]{"Earth", "Venus", "Mars", "Jupiter"}, 2));
    }

}

