package Server;

import javax.swing.*;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class Server {
    public static final int PORT = 8081;
    public static final int MAX_CLIENT_THREADS = 20;

    private static final List<Quiz> quizzes = new ArrayList<>();
    private static final AtomicInteger connectedClients = new AtomicInteger(0);

    private static ServerFrame frame;
    private static ServerGameSession gameSession;

    public static void main(String[] args) {
        loadQuizzes();
        startServerFrame();

        gameSession = new ServerGameSession(frame);
        configureServerFrame();

        ExecutorService clientPool = Executors.newFixedThreadPool(MAX_CLIENT_THREADS);
        frame.setServerStatus("Listening on port " + PORT + " with max " + MAX_CLIENT_THREADS + " workers");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            frame.appendLog("Server started on port " + PORT);

            while (true) {
                Socket socket = serverSocket.accept();
                int count = connectedClients.incrementAndGet();
                frame.updateConnectedClients(count);
                frame.appendLog("Accepted connection from " + socket.getRemoteSocketAddress());

                clientPool.submit(new ClientHandler(socket, frame));
            }
        } catch (IOException e) {
            frame.setServerStatus("Server stopped");
            frame.appendLog("Server error: " + e.getMessage());
        } finally {
            clientPool.shutdown();
        }
    }

    public static ServerGameSession getGameSession() {
        return gameSession;
    }

    public static void updateHighScore(String username, int score) {
        try (Connection connection = DBConnection.getConnection()) {
            String scoreColumn = getCurrentScoreColumn();
            new UserCRUD(connection).updateHighScore(username, scoreColumn, score);
        } catch (SQLException | RuntimeException e) {
            if (frame != null) {
                frame.appendLog("Failed to update score for " + username + ": " + e.getMessage());
            }
        }
    }

    public static String buildLeaderboardText() {
        String quizName = gameSession != null
                ? gameSession.getCurrentQuizName()
                : "Unknown Quiz";

        StringBuilder text = new StringBuilder("Top 10 Leaderboard for " + quizName + "\n\n");

        try (Connection connection = DBConnection.getConnection()) {
            String scoreColumn = getCurrentScoreColumn();
            List<User> users = new UserCRUD(connection).getTopUsersByQuiz(scoreColumn, 10);

            if (users.isEmpty()) {
                text.append("No leaderboard data yet.");
            } else {
                int rank = 1;
                for (User user : users) {
                    text.append(rank)
                            .append(". ")
                            .append(user.username())
                            .append(" - ")
                            .append(user.score())
                            .append("\n");
                    rank++;
                }
            }
        } catch (SQLException | RuntimeException e) {
            text.append("Could not load leaderboard: ").append(e.getMessage());
        }

        return text.toString();
    }

    public static void onClientDisconnected() {
        if (frame == null) return;
        int count = Math.max(0, connectedClients.decrementAndGet());
        frame.updateConnectedClients(count);
    }

    private static void loadQuizzes() {
        DBQuestionLoader questionLoader = new DBQuestionLoader();
        quizzes.clear();

        int quizCount = questionLoader.getQuizCount();
        for (int i = 0; i < quizCount; i++) {
            quizzes.add(questionLoader.loadQuiz(i));
        }

        if (quizzes.isEmpty()) {
            throw new IllegalStateException("No quizzes were loaded from the database.");
        }
    }

    public static String getCurrentScoreColumn() {
        int quizIndex = gameSession.getSelectedQuizIndex();
        if (quizIndex < 0) {
            throw new RuntimeException("No quiz is currently selected.");
        }
        return "score_quiz_" + quizIndex;
    }

    private static void configureServerFrame() {
        List<String> quizNames = new ArrayList<>();
        for (Quiz quiz : quizzes) {
            quizNames.add(quiz.getQuizName());
        }
        frame.setQuizButtons(quizNames);
        frame.setWelcomeMessage(
                "<html><div style='text-align:center;'>"
                        + "Welcome to Kaung's Quiz Game Server.<br>"
                        + "Loaded " + quizNames.size() + " quizzes.<br>"
                        + "Press Next to select one."
                        + "</div></html>"
        );

        frame.setListener(new ServerFrame.ServerUiListener() {
            @Override
            public void onNextFromWelcome() {
                frame.showQuizSelectMode();
            }

            @Override
            public void onQuizSelected(int quizIndex) {
                if (quizIndex < 0 || quizIndex >= quizzes.size()) {
                    return;
                }

                Quiz chosenQuiz = quizzes.get(quizIndex);
                frame.appendLog("Selected quiz: " + chosenQuiz.getQuizName());
                gameSession.selectQuiz(quizIndex, chosenQuiz);
            }

            @Override
            public void onStartRequested() {
                if (!gameSession.hasQuizSelected()) {
                    frame.appendLog("Cannot start game: no quiz selected.");
                    return;
                }

                frame.appendLog("Game started by host.");
                gameSession.startGame();
            }

            @Override
            public void onSkipRequested() {
                frame.appendLog("Host skipped current question.");
                gameSession.skipQuestion();
            }

            @Override
            public void onAddQuizRequested() {
                frame.appendLog("Add Quiz clicked. Hook this to your quiz creation flow.");
            }

            @Override
            public void onRestartRequested() {
                frame.appendLog("Server restarted to welcome screen.");
                gameSession.resetToWelcome();
            }
        });
    }

    private static void startServerFrame() {
        try {
            SwingUtilities.invokeAndWait(() -> {
                frame = new ServerFrame();
                frame.setSize(1000, 760);
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);
            });
        } catch (Exception e) {
            throw new RuntimeException("Failed to start server frame.", e);
        }
    }
}
