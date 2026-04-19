package quizGame;

import javax.swing.*;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.Scanner;

public class GameClient {
    private static final String SERVER = "localhost";
    private static final int PORT = 8081;

    public static int frameWidth = 800;
    public static int frameHeight = 600;
    public static int numberOfQuizes = 4;

    public static void main(String[] args) {
        CardLayoutFrame frame = new CardLayoutFrame();
        numberOfQuizes = frame.currentNumberOfQuizes;
        frame.setTitle("Trivia Game by Kaung");
        frame.setSize(frameWidth, frameHeight);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);                      // starts the frame in the middle of the display
        frame.setVisible(true);

        try {
            Socket socket = new Socket(SERVER, PORT);
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());

            Scanner scanner = new Scanner(System.in);
            System.out.println("Enter your username and password below.(username, password)");
            String username = scanner.nextLine();
            out.writeObject(username);

            String message = (String) in.readObject();
            System.out.println("Server says " + message);

            String line;
            while ((line = (String) in.readObject()) != null) {
                if (line.startsWith("Your answer is: ")) {
                    System.out.println(line);
                    String scannerInput = scanner.nextLine();

                    //send userInput back to server
                    out.writeObject(scannerInput);
                    out.flush();
                } else {
                    System.out.println(line);
                }
            }
            socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }
}
