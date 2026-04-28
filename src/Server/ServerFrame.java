package Server;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ServerFrame extends JFrame {

    public interface ServerUiListener {
        default void onNextFromWelcome() {}
        default void onQuizSelected(int quizIndex) {}
        default void onStartRequested() {}
        default void onSkipRequested() {}
        default void onAddQuizRequested() {}
        default void onRestartRequested() {}
    }

    private static final String MODE_WELCOME = "WELCOME";
    private static final String MODE_QUIZ_SELECT = "QUIZ_SELECT";
    private static final String MODE_WAITING = "WAITING";
    private static final String MODE_GAME = "GAME";
    private static final String MODE_RESULTS = "RESULTS";

    private final CardLayout contentLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(contentLayout);

    private final UiTheme ui = new UiTheme();
    private ServerUiListener listener;

    private JLabel statusLabel;
    private JLabel playerCountLabel;
    private JLabel welcomeMessageLabel;
    private JPanel quizButtonsPanel;
    private final List<JButton> quizButtons = new ArrayList<>();
    private JLabel waitingLabel;
    private JButton startGameButton;
    private JLabel questionNumberLabel;
    private JLabel timerLabel;
    private JLabel questionLabel;
    private final JLabel[] answerOptionLabels = new JLabel[4];
    private final JProgressBar[] answerBars = new JProgressBar[4];
    private JTextArea resultsArea;
    private JTextArea logArea;

    public ServerFrame() {
        super("Kaung's Quiz Game Server");
        initializeTheme();
        setLayout(new BorderLayout(10, 10));
        getRootPane().setBorder(ui.bigGapBorder);

        add(createStatusPanel(), BorderLayout.NORTH);
        add(createContentPanel(), BorderLayout.CENTER);
        add(createLogPanel(), BorderLayout.SOUTH);

        showWelcomeMode();
    }

    public void setListener(ServerUiListener listener) {
        this.listener = listener;
    }

    public void showWelcomeMode() {
        contentLayout.show(contentPanel, MODE_WELCOME);
        setStatus("Ready");
    }

    public void showQuizSelectMode() {
        contentLayout.show(contentPanel, MODE_QUIZ_SELECT);
        setStatus("Select a quiz");
    }

    public void showWaitingMode() {
        contentLayout.show(contentPanel, MODE_WAITING);
        setStatus("Waiting room");
    }

    public void showGameMode() {
        contentLayout.show(contentPanel, MODE_GAME);
        setStatus("Game in progress");
    }

    public void showResultsMode() {
        contentLayout.show(contentPanel, MODE_RESULTS);
        setStatus("Showing results");
    }

    public void setWelcomeMessage(String message) {
        SwingUtilities.invokeLater(() -> welcomeMessageLabel.setText(message));
    }

    public void setWaitingMessage(String message) {
        SwingUtilities.invokeLater(() -> waitingLabel.setText("<html><div style='text-align:center;'>" + message + "</div></html>"));
    }

    public void setStartButtonEnabled(boolean enabled) {
        SwingUtilities.invokeLater(() -> startGameButton.setEnabled(enabled));
    }

    public void updateTimer(int timeLeft) {
        SwingUtilities.invokeLater(() -> timerLabel.setText("Time: " + Math.max(0, timeLeft)));
    }

    public void setServerStatus(String status) {
        SwingUtilities.invokeLater(() -> setStatus(status));
    }

    public void updateConnectedClients(int count) {
        SwingUtilities.invokeLater(() -> playerCountLabel.setText("Connected Clients: " + count));
    }

    public void setQuizButtons(List<String> quizNames) {
        SwingUtilities.invokeLater(() -> {
            quizButtonsPanel.removeAll();
            quizButtons.clear();

            int slots = Math.max(quizNames.size() + 1, 16);
            quizButtonsPanel.setLayout(new GridLayout(4, 4, 12, 12));

            for (int i = 0; i < quizNames.size(); i++) {
                final int quizIndex = i;
                JButton button = createPrimaryButton(quizNames.get(i), null, getQuizButtonColor(i));
                button.addActionListener(e -> {
                    if (listener != null) listener.onQuizSelected(quizIndex);
                });
                quizButtons.add(button);
                quizButtonsPanel.add(button);
            }

            JButton addQuizButton = createPrimaryButton("Add Quiz", null, new Color(86, 136, 219));
            addQuizButton.addActionListener(e -> {
                if (listener != null) listener.onAddQuizRequested();
            });
            quizButtonsPanel.add(addQuizButton);

            while (quizButtonsPanel.getComponentCount() < slots) {
                JPanel filler = new JPanel();
                filler.setOpaque(false);
                quizButtonsPanel.add(filler);
            }

            quizButtonsPanel.revalidate();
            quizButtonsPanel.repaint();
        });
    }

    public void setQuestion(Question question, int questionNumber, int totalQuestions) {
        SwingUtilities.invokeLater(() -> {
            questionNumberLabel.setText("Question " + questionNumber + " / " + totalQuestions);
            timerLabel.setText("Time: " + question.getTime());
            questionLabel.setText(question.getQuestion());

            List<String> options = question.getOptions();
            for (int i = 0; i < answerOptionLabels.length; i++) {
                if (i < options.size()) {
                    answerOptionLabels[i].setText(options.get(i));
                    answerOptionLabels[i].setVisible(true);
                    answerBars[i].setVisible(true);
                    answerBars[i].setValue(0);
                    answerBars[i].setString("0 votes (0%)");
                } else {
                    answerOptionLabels[i].setVisible(false);
                    answerBars[i].setVisible(false);
                }
            }
        });
    }

    public void updateAnswerDistribution(int[] counts) {
        SwingUtilities.invokeLater(() -> {
            int total = 0;
            for (int count : counts) total += count;
            for (int i = 0; i < answerBars.length; i++) {
                int count = i < counts.length ? counts[i] : 0;
                int percent = total == 0 ? 0 : (count * 100 / total);
                answerBars[i].setValue(percent);
                answerBars[i].setString(count + " votes (" + percent + "%)");
            }
        });
    }

    public void setResultsText(String text) {
        SwingUtilities.invokeLater(() -> resultsArea.setText(text));
    }

    public void appendLog(String message) {
        SwingUtilities.invokeLater(() -> {
            logArea.append(message + System.lineSeparator());
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    private JPanel createStatusPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 10, 10));
        panel.setBorder(ui.panelBorder);
        panel.setBackground(ui.panelColor);

        statusLabel = createInfoLabel("Status: Starting...");
        playerCountLabel = createInfoLabel("Connected Clients: 0");

        panel.add(statusLabel);
        panel.add(playerCountLabel);
        return panel;
    }

    private JPanel createContentPanel() {
        contentPanel.setOpaque(false);
        contentPanel.add(createWelcomeModePanel(), MODE_WELCOME);
        contentPanel.add(createQuizSelectPanel(), MODE_QUIZ_SELECT);
        contentPanel.add(createWaitingPanel(), MODE_WAITING);
        contentPanel.add(createGamePanel(), MODE_GAME);
        contentPanel.add(createResultsPanel(), MODE_RESULTS);
        return contentPanel;
    }

    private JPanel createWelcomeModePanel() {
        JPanel panel = createModePanel();
        panel.add(createTitlePanel("Server Dashboard"), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setOpaque(false);
        center.setBorder(ui.bigGapBorder);

        welcomeMessageLabel = new JLabel("Place holder", SwingConstants.CENTER);
        welcomeMessageLabel.setFont(ui.largeFontPlain);
        welcomeMessageLabel.setForeground(Color.WHITE);
        welcomeMessageLabel.setBorder(ui.innerPaddingBorder);
        center.add(welcomeMessageLabel, BorderLayout.CENTER);

        JButton nextButton = createPrimaryButton("Next", null, new Color(86, 136, 219));
        nextButton.addActionListener(e -> {
            showQuizSelectMode();
            if (listener != null) listener.onNextFromWelcome();
        });

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setOpaque(false);
        buttonPanel.add(nextButton);
        center.add(buttonPanel, BorderLayout.SOUTH);

        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createQuizSelectPanel() {
        JPanel panel = createModePanel();
        panel.add(createTitlePanel("Select Quiz"), BorderLayout.NORTH);

        quizButtonsPanel = new JPanel(new GridLayout(4, 4, 12, 12));
        quizButtonsPanel.setOpaque(false);
        quizButtonsPanel.setBorder(ui.bigGapBorder);

        panel.add(quizButtonsPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createWaitingPanel() {
        JPanel panel = createModePanel();
        panel.add(createTitlePanel("Waiting Room"), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setOpaque(false);
        center.setBorder(ui.bigGapBorder);

        waitingLabel = new JLabel(
                "<html><div style='text-align:center;'>Waiting for host setup...</div></html>",
                SwingConstants.CENTER
        );
        waitingLabel.setFont(ui.largeFontPlain);
        waitingLabel.setForeground(Color.WHITE);
        waitingLabel.setBorder(ui.innerPaddingBorder);
        center.add(waitingLabel, BorderLayout.CENTER);

        startGameButton = createPrimaryButton("Start Game", null, new Color(86, 136, 219));
        startGameButton.setEnabled(false);
        startGameButton.addActionListener(e -> {
            if (listener != null) listener.onStartRequested();
        });

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setOpaque(false);
        buttonPanel.add(startGameButton);
        center.add(buttonPanel, BorderLayout.SOUTH);

        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createGamePanel() {
        JPanel panel = createModePanel();

        JPanel top = new JPanel(new GridBagLayout());
        top.setOpaque(false);
        top.setBorder(ui.bigGapBorder);

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(10, 10, 10, 10);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridy = 0;

        questionNumberLabel = createSectionLabel("Question");
        timerLabel = createSectionLabel("Time: 0");

        c.gridx = 0;
        c.gridwidth = 3;
        c.weightx = 1.0;
        top.add(questionNumberLabel, c);

        c.gridx = 3;
        c.gridwidth = 1;
        c.weightx = 0.4;
        top.add(timerLabel, c);

        JButton skipQuestionButton = createPrimaryButton("Skip Question", null, new Color(180, 88, 88));
        skipQuestionButton.addActionListener(e -> {
            if (listener != null) listener.onSkipRequested();
        });

        c.gridx = 4;
        c.gridwidth = 1;
        c.weightx = 0.4;
        top.add(skipQuestionButton, c);

        panel.add(top, BorderLayout.NORTH);

        JPanel questionPanel = new JPanel(new BorderLayout());
        questionPanel.setBackground(Color.WHITE);
        questionPanel.setBorder(ui.blackLineBorder);

        questionLabel = new JLabel("Waiting for question...", SwingConstants.CENTER);
        questionLabel.setFont(ui.largeFontPlain);
        questionLabel.setForeground(Color.BLACK);
        questionLabel.setBorder(ui.bigGapBorder);
        questionPanel.add(questionLabel, BorderLayout.CENTER);

        panel.add(questionPanel, BorderLayout.CENTER);

        JPanel answersPanel = new JPanel(new GridLayout(4, 2, 12, 12));
        answersPanel.setOpaque(false);
        answersPanel.setBorder(ui.bigGapBorder);

        for (int i = 0; i < 4; i++) {
            answerOptionLabels[i] = createAnswerLabel("Option " + (i + 1), getAnswerColor(i));
            answersPanel.add(answerOptionLabels[i]);

            answerBars[i] = new JProgressBar(0, 100);
            answerBars[i].setValue(0);
            answerBars[i].setString("0 votes (0%)");
            answerBars[i].setStringPainted(true);
            answerBars[i].setFont(ui.defaultFontBold);
            answerBars[i].setBorder(ui.blackLineBorder);
            answersPanel.add(answerBars[i]);
        }

        panel.add(answersPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createResultsPanel() {
        JPanel panel = createModePanel();
        panel.add(createTitlePanel("Results"), BorderLayout.NORTH);

        resultsArea = new JTextArea();
        resultsArea.setEditable(false);
        resultsArea.setFont(ui.defaultFontPlain);
        resultsArea.setBorder(BorderFactory.createCompoundBorder(ui.blackLineBorder, ui.bigGapBorder));

        JButton restartButton = createPrimaryButton("Restart", null, new Color(86, 136, 219));
        restartButton.addActionListener(e -> {
            if (listener != null) listener.onRestartRequested();
        });

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setOpaque(false);
        bottomPanel.add(restartButton);

        panel.add(new JScrollPane(resultsArea), BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createLogPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(ui.panelBorder);
        panel.setBackground(ui.panelColor);

        logArea = new JTextArea(8, 20);
        logArea.setEditable(false);
        logArea.setFont(ui.smallFontPlain);
        logArea.setBorder(ui.blackLineBorder);

        panel.add(new JScrollPane(logArea), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createModePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(ui.backgroundColor);
        panel.setBorder(ui.panelBorder);
        return panel;
    }

    private JPanel createTitlePanel(String text) {
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(ui.titleColor);

        JLabel title = new JLabel(text, SwingConstants.CENTER);
        title.setFont(ui.titleFontBold);
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createCompoundBorder(ui.blackLineBorder, ui.smallGapBorder));

        titlePanel.add(title, BorderLayout.CENTER);
        return titlePanel;
    }

    private JLabel createSectionLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(ui.largeFontBold);
        label.setForeground(Color.WHITE);
        label.setOpaque(true);
        label.setBackground(ui.sectionColor);
        label.setBorder(ui.blackLineBorder);
        return label;
    }

    private JLabel createInfoLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.LEFT);
        label.setFont(ui.defaultFontBold);
        label.setForeground(Color.WHITE);
        label.setOpaque(true);
        label.setBackground(ui.sectionColor);
        label.setBorder(BorderFactory.createCompoundBorder(ui.blackLineBorder, ui.smallGapBorder));
        return label;
    }

    private JLabel createAnswerLabel(String text, Color color) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(ui.defaultFontBold);
        label.setForeground(Color.WHITE);
        label.setOpaque(true);
        label.setBackground(color);
        label.setBorder(ui.buttonBorder);
        return label;
    }

    private JButton createPrimaryButton(String text, Icon icon, Color color) {
        JButton button = new JButton(text, icon);
        button.setFont(ui.defaultFontBold);
        button.setFocusPainted(false);
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setBorder(ui.buttonBorder);
        return button;
    }

    private Color getAnswerColor(int index) {
        Color[] colors = {
                new Color(220, 53, 69),
                new Color(0, 123, 255),
                new Color(40, 167, 69),
                new Color(255, 193, 7)
        };
        return colors[index % colors.length];
    }

    public void showCorrectAnswerBars(int correctIndex) {
        SwingUtilities.invokeLater(() -> {
            for (int i = 0; i < answerBars.length; i++) {
                if (i == correctIndex) {
                    answerBars[i].setForeground(new Color(40, 167, 69));
                } else {
                    answerBars[i].setForeground(new Color(220, 53, 69));
                }
            }
        });
    }

    public void resetAnswerBarColors() {
        SwingUtilities.invokeLater(() -> {
            for (JProgressBar bar : answerBars) {
                bar.setForeground(new Color(0, 123, 255));
            }
        });
    }

    private Color getQuizButtonColor(int index) {
        float hue = (float) index / 16f;
        return Color.getHSBColor(hue, 0.75f, 0.88f);
    }

    private void setStatus(String status) {
        statusLabel.setText("Status: " + status);
    }

    private void initializeTheme() {
        ui.smallFontPlain = new Font("Consolas", Font.BOLD, 16);
        ui.defaultFontBold = new Font("Comic Sans MS", Font.BOLD, 20);
        ui.defaultFontPlain = new Font("Comic Sans MS", Font.PLAIN, 20);
        ui.largeFontPlain = new Font("Arial Black", Font.PLAIN, 24);
        ui.largeFontBold = new Font("Arial Black", Font.BOLD, 24);
        ui.titleFontBold = new Font("Impact", Font.BOLD, 30);

        ui.smallGapBorder = BorderFactory.createEmptyBorder(10, 10, 10, 10);
        ui.bigGapBorder = BorderFactory.createEmptyBorder(20, 20, 20, 20);
        ui.innerPaddingBorder = BorderFactory.createEmptyBorder(30, 30, 30, 30);
        ui.raisedBevelBorder = BorderFactory.createRaisedBevelBorder();
        ui.blackLineBorder = BorderFactory.createLineBorder(Color.BLACK, 2);

        ui.buttonBorder = BorderFactory.createCompoundBorder(
                ui.blackLineBorder,
                BorderFactory.createCompoundBorder(ui.raisedBevelBorder, ui.smallGapBorder)
        );

        ui.panelBorder = BorderFactory.createCompoundBorder(ui.blackLineBorder, ui.smallGapBorder);

        ui.backgroundColor = new Color(39, 51, 77);
        ui.panelColor = new Color(52, 73, 109);
        ui.titleColor = new Color(75, 114, 191);
        ui.sectionColor = new Color(85, 116, 76);
    }

    private static class UiTheme {
        private Font smallFontPlain;
        private Font defaultFontBold;
        private Font defaultFontPlain;
        private Font largeFontPlain;
        private Font largeFontBold;
        private Font titleFontBold;

        private Border smallGapBorder;
        private Border bigGapBorder;
        private Border innerPaddingBorder;
        private Border raisedBevelBorder;
        private Border blackLineBorder;
        private Border buttonBorder;
        private Border panelBorder;

        private Color backgroundColor;
        private Color panelColor;
        private Color titleColor;
        private Color sectionColor;
    }
}
