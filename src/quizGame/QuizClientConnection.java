package quizGame;

import java.io.Closeable;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class QuizClientConnection implements Closeable {
    private final String host;
    private final int port;

    private Socket socket;
    private ObjectOutputStream outputStream;
    private ObjectInputStream inputStream;

    public QuizClientConnection(String host, int port) {
        this.host = Objects.requireNonNull(host, "host");
        this.port = port;
    }

    public synchronized void connect() throws IOException {
        if (isConnected()) return;
        socket = new Socket(host, port);
        outputStream = new ObjectOutputStream(socket.getOutputStream());
        outputStream.flush();
        inputStream = new ObjectInputStream(socket.getInputStream());
    }

    public synchronized boolean isConnected() {
        return socket != null && socket.isConnected() && !socket.isClosed();
    }

    public synchronized String sendAndRead(String request) throws IOException, ClassNotFoundException {
        ensureConnected();
        outputStream.writeObject(request);
        outputStream.flush();

        Object response = inputStream.readObject();
        if (!(response instanceof String)) {
            throw new IOException("Server returned unsupported payload: " +
                    (response == null ? "null" : response.getClass().getName()));
        }
        return (String) response;
    }

    public String login(String username, String password) throws IOException, ClassNotFoundException {
        return sendAndRead("LOGIN|" + username + "|" + password);
    }

    public String register(String username, String password) throws IOException, ClassNotFoundException {
        return sendAndRead("REGISTER|" + username + "|" + password);
    }

    public String submitAnswer(int answerIndex) throws IOException, ClassNotFoundException {
        return sendAndRead("ANSWER|" + answerIndex);
    }

    public String requestWaitStatus() throws IOException, ClassNotFoundException {
        return sendAndRead("WAIT_STATUS");
    }

    public static List<String> splitMessage(String message) {
        if (message == null || message.isEmpty()) {
            return new ArrayList<>();
        }
        return new ArrayList<>(List.of(message.split("\\|")));
    }

    private void ensureConnected() throws IOException {
        if (!isConnected() || outputStream == null || inputStream == null) {
            throw new IOException("Client is not connected to the server.");
        }
    }

    @Override
    public synchronized void close() throws IOException {
        IOException first = null;
        try {
            if (inputStream != null) inputStream.close();
        } catch (IOException e) {
            first = e;
        }
        try {
            if (outputStream != null) outputStream.close();
        } catch (IOException e) {
            if (first == null) first = e;
        }
        try {
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException e) {
            if (first == null) first = e;
        }
        inputStream = null;
        outputStream = null;
        socket = null;
        if (first != null) throw first;
    }
}
