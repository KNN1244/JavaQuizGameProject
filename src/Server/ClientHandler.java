package Server;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final ServerFrame frame;

    private ObjectOutputStream outputStream;
    private ObjectInputStream inputStream;
    private Connection connection;
    private UserCRUD userCRUD;

    private boolean authenticated;
    private String username;

    public ClientHandler(Socket socket, ServerFrame frame) {
        this.socket = socket;
        this.frame = frame;
    }

    @Override
    public void run() {
        frame.appendLog("Connected: " + socket.getRemoteSocketAddress());

        try {
            connection = DBConnection.getConnection();
            userCRUD = new UserCRUD(connection);

            outputStream = new ObjectOutputStream(socket.getOutputStream());
            outputStream.flush();
            inputStream = new ObjectInputStream(socket.getInputStream());

            while (!socket.isClosed()) {
                Object incoming = inputStream.readObject();

                if (!(incoming instanceof String request)) {
                    send("ERROR|Unsupported request from client.");
                    continue;
                }

                handleRequest(request);
            }
        } catch (EOFException ignored) {
            frame.appendLog("Client disconnected: " + socket.getRemoteSocketAddress());
        } catch (Exception e) {
            frame.appendLog("Client error: " + e.getMessage());
        } finally {
            closeResources();
        }
    }

    private void handleRequest(String request) throws IOException {
        List<String> parts = splitMessage(request);
        if (parts.isEmpty()) {
            send("ERROR|Empty request.");
            return;
        }

        String command = parts.getFirst();
        switch (command) {
            case "LOGIN" -> handleLogin(parts);
            case "REGISTER" -> handleRegister(parts);
            case "WAIT_STATUS" -> handleWaitStatus();
            case "ANSWER" -> handleAnswer(parts);
            default -> send("ERROR|Unknown request: " + command);
        }
    }

    private void handleLogin(List<String> parts) throws IOException {
        if (parts.size() < 3) {
            send("AUTH_FAIL|Username and password are required.");
            return;
        }

        String requestedUsername = parts.get(1).trim();
        String password = parts.get(2).trim();

        if (requestedUsername.isEmpty() || password.isEmpty()) {
            send("AUTH_FAIL|Username and password are required.");
            return;
        }

        try {
            User user = userCRUD.loginUser(requestedUsername, password);
            if (user == null) {
                send("AUTH_FAIL|Invalid username or password.");
                return;
            }

            if (authenticated && username != null && !username.equals(requestedUsername)) {
                Server.getGameSession().removePlayer(username);
            }

            authenticated = true;
            username = user.username();
            Server.getGameSession().registerPlayer(username);
            send("AUTH_OK|Welcome " + username + "!");
            frame.appendLog("Authenticated user: " + username);
        } catch (RuntimeException e) {
            send("AUTH_FAIL|" + e.getMessage());
        }
    }

    private void handleRegister(List<String> parts) throws IOException {
        if (parts.size() < 3) {
            send("AUTH_FAIL|Username and password are required.");
            return;
        }

        String requestedUsername = parts.get(1).trim();
        String password = parts.get(2).trim();

        if (requestedUsername.isEmpty() || password.isEmpty()) {
            send("AUTH_FAIL|Username and password are required.");
            return;
        }

        try {
            if (userCRUD.usernameExists(requestedUsername)) {
                send("AUTH_FAIL|Username already exists.");
                return;
            }

            User user = userCRUD.registerUser(requestedUsername, password);
            if (authenticated && username != null && !username.equals(requestedUsername)) {
                Server.getGameSession().removePlayer(username);
            }

            authenticated = true;
            username = user.username();
            Server.getGameSession().registerPlayer(username);
            send("AUTH_OK|Welcome " + username + "!");
            frame.appendLog("Registered user: " + username);
        } catch (RuntimeException e) {
            send("AUTH_FAIL|" + e.getMessage());
        }
    }

    private void handleWaitStatus() throws IOException {
        if (!authenticated) {
            send("ERROR|Please log in first.");
            return;
        }

        send(Server.getGameSession().getStatusFor(username));
    }

    private void handleAnswer(List<String> parts) throws IOException {
        if (!authenticated) {
            send("ERROR|Please log in first.");
            return;
        }
        if (parts.size() < 2) {
            send("ERROR|Missing answer index.");
            return;
        }

        int answerIndex;
        try {
            answerIndex = Integer.parseInt(parts.get(1));
        } catch (NumberFormatException e) {
            send("ERROR|Answer index must be a number.");
            return;
        }

        send(Server.getGameSession().submitAnswer(username, answerIndex));
    }

    private void send(String message) throws IOException {
        outputStream.writeObject(message);
        outputStream.flush();
    }

    private List<String> splitMessage(String message) {
        if (message == null || message.isEmpty()) {
            return new ArrayList<>();
        }
        return new ArrayList<>(List.of(message.split("\\|")));
    }

    private void closeResources() {
        if (authenticated && username != null) {
            Server.getGameSession().removePlayer(username);
        }

        try {
            if (inputStream != null) inputStream.close();
        } catch (IOException ignored) {
        }
        try {
            if (outputStream != null) outputStream.close();
        } catch (IOException ignored) {
        }
        try {
            if (connection != null) connection.close();
        } catch (Exception ignored) {
        }
        try {
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException ignored) {
        }

        Server.onClientDisconnected();
    }
}
