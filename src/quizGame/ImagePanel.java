package quizGame;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

public class ImagePanel extends JPanel {

    private final Image backgroundImage;
    private int offset = 0;

    private final int speed = 2;

    public ImagePanel(Image backgroundImage, LayoutManager layoutManager, Border border) {
        this.setLayout(layoutManager);
        this.setBorder(border);
        this.backgroundImage = backgroundImage;

        startAnimationThread();
    }

    private void startAnimationThread() {
        Thread animationThread = new Thread(() -> {

            while (true) {
                offset -= speed;

                int width = getWidth();

                if (width > 0 && offset <= -width) {
                    offset = 0;
                }

                // Ensure repaint happens on Swing thread
                SwingUtilities.invokeLater(this::repaint);

                try {
                    Thread.sleep(16); // ~60 FPS
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        });

        animationThread.setDaemon(true);
        animationThread.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (backgroundImage == null) return;

        int panelWidth = getWidth();
        int panelHeight = getHeight();

        // Draw two images for seamless scrolling
        g.drawImage(backgroundImage, offset, 0, panelWidth, panelHeight, this);
        g.drawImage(backgroundImage, offset + panelWidth -2 , 0, panelWidth, panelHeight, this);
    }
}
