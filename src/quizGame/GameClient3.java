package quizGame;

import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;

public class GameClient3 {
    private static final String SERVER = "localhost";
    private static final int PORT = 8081;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            QuizClientConnection connection = new QuizClientConnection(SERVER, PORT);
            CardLayoutFrame frame = new CardLayoutFrame(connection);

            frame.setTitle("Trivia Game by Kaung");
            frame.setSize(800, 1200);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLocationRelativeTo(null);

            frame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    try {
                        connection.close();
                    } catch (IOException ignored) {
                    }
                }
            });

            try {
                connection.connect();
                frame.setVisible(true);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(
                        frame,
                        "Could not connect to the quiz server: " + e.getMessage(),
                        "Connection error",
                        JOptionPane.ERROR_MESSAGE
                );
                frame.dispose();
                System.exit(0);
            }
        });
    }
}
