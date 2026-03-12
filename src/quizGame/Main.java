package quizGame;

import javax.swing.*;
import java.awt.*;
import java.io.*;

public class Main {
    public static int frameWidth = 800;
    public static int frameHeight = 600;
    public static int numberOfQuizes = 4;

    public static void main (String[] args) {
        CardLayoutFrame frame = new CardLayoutFrame();
        numberOfQuizes = frame.currentNumberOfQuizes;
        frame.setTitle("Trivia Game by Kaung");
        frame.setSize(frameWidth, frameHeight);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);                      // starts the frame in the middle of the display
        frame.setVisible(true);
    }
}

