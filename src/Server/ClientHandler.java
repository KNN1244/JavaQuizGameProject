package Server;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.sql.Connection;
import java.util.List;

public class ClientHandler {
    private ServerFrame frame;
    private Socket socket;
    private Connection connection;
    private ObjectOutputStream outputStream;
    private ObjectInputStream inputStream;
    private UserCRUD userCRUD;
    private List<Question> questions;

    public ClientHandler(ServerFrame frame, Socket socket, Connection connection, List<Question> questions) {
        this.frame = frame;
        this.socket = socket;
        this.questions = questions;
        this.connection = connection;
    }

    public void startIOStreams() {
        try {
            outputStream = new ObjectOutputStream(socket.getOutputStream());
            outputStream.flush();
            inputStream = new ObjectInputStream(socket.getInputStream());
            userCRUD = new UserCRUD(connection);
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error when starting IO streams: " + e);
        }
    }

    public void registerUser() {
        // Receive username from client
        try {
            String input = (String) inputStream.readObject();
            String[] tokens = input.split(",");
            String username = tokens[0];
            String password = tokens[1];
            System.out.println("Registration request from user: " + username);

            User user = userCRUD.getUser(username, password);

            String message = "Welcome, " + user.getUsername()
                    + "! youer highest score is " + user.getScore()
                    + "\n Game started!";
            outputStream.writeObject(message);
            outputStream.flush();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error when registering user: " + e);
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            System.out.println("Error when registering user: " + e);
        }
    }

    public void loginUser() {
        try {
            String input = (String) inputStream.readObject();
            String[] tokens = input.split(",");
            String username = tokens[0];
            String password = tokens[1];
            System.out.println("Registration request from user: " + username);

            User user = userCRUD.getUser(username, password);

            String message = "Welcome, " + user.getUsername()
                    + "! youer highest score is " + user.getScore()
                    + "\n Game started!";
            outputStream.writeObject(message);
            outputStream.flush();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error when registering user: " + e);
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            System.out.println("Error when registering user: " + e);
        }
    }

    public void sendQuestionAndReceiveAnswers() {
        try {
            for (Question question : questions) {
                outputStream.writeObject("Q: " + question.getQuestion());
                outputStream.flush();

                for (int i = 0; i < 4; i++) {
                    outputStream.writeObject((i + 1) + ")" + question.getOptions().get(i));
                    outputStream.flush();
                }
                outputStream.writeObject("Your answer is: ");
                outputStream.flush();

                String answer = (String) inputStream.readObject();
                if (frame.validateAnswers(question, answer)) {
                    //scoring
                }
            }

        } catch (IOException | ClassNotFoundException ex) {
            ex.printStackTrace();
        }
    }
}

