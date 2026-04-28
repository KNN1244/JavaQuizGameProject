package quizGame;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CardLayoutFrame extends JFrame {

    private static final String SCREEN_WELCOME = "WEL";
    private static final String SCREEN_AUTH = "AUT";
    private static final String SCREEN_SETTINGS = "SET";
    private static final String SCREEN_CREDITS = "CRE";
    private static final String SCREEN_WAITING = "WAI";
    private static final String SCREEN_GAME = "GME";
    private static final String SCREEN_FEEDBACK = "FED";
    private static final String SCREEN_RESULTS = "RES";

    private final QuizClientConnection connection;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);
    private final List<String> panelHistory = new ArrayList<>();

    private final MusicPlayer musicPlayer = new MusicPlayer();
    private final UiResources ui = new UiResources();
    private final SettingsState settings = new SettingsState();
    private final AuthUi auth = new AuthUi();
    private final WaitingUi waiting = new WaitingUi();
    private final GameUi game = new GameUi();
    private final FeedbackUi feedback = new FeedbackUi();
    private final ResultUi results = new ResultUi();

    private Timer waitPollTimer;
    private boolean waitPollInFlight;
    private boolean resultsSoundPlayed;

    public CardLayoutFrame(QuizClientConnection connection) {
        this.connection = connection;
        loadUiResources();
        musicPlayer.playBackgroundMusic();

        createWelcomePanel();
        createSettingsPanel();
        createCreditsPanel();
        createAuthPanel();
        createWaitingPanel();
        createGamePanel();
        createFeedbackPanel();
        createResultsPanel();

        add(cardPanel);
        showScreen(SCREEN_WELCOME);
    }

    private void showScreen(String screenName) {
        cardLayout.show(cardPanel, screenName);
        if (panelHistory.isEmpty() || !panelHistory.getLast().equals(screenName)) {
            panelHistory.add(screenName);
        }
    }

    private void goBack() {
        if (!panelHistory.isEmpty()) {
            panelHistory.removeLast();
        }

        if (panelHistory.isEmpty()) {
            showScreen(SCREEN_WELCOME);
        } else {
            cardLayout.show(cardPanel, panelHistory.getLast());
        }
    }

    private void toggleMute() {
        playPressed();
        settings.muted = game.muteCheckBox.isSelected();
        if (settings.muted) {
            musicPlayer.setVolume(0);
        } else {
            musicPlayer.setVolume(settings.volume);
        }
    }

    public void showQuestion(int questionId, int timeLimitSeconds, String questionText, List<String> options) {
        boolean newQuestion = game.currentQuestionId != questionId;

        if (game.freezeUpdates) {
            return;
        }

        if (newQuestion) {
            if (game.currentQuestionId > 0 && !game.waitingForNextQuestion && game.lastDisplayedTime <= 0) {
                musicPlayer.playSound("alarm");
            }
            game.currentQuestionId = questionId;
            game.waitingForNextQuestion = false;
        }

        game.lastDisplayedTime = timeLimitSeconds;
        game.questionLabel.setText(questionText);
        game.timerLabel.setText("Time: " + timeLimitSeconds);
        game.questionNumberLabel.setText(questionId <= 0 ? "Question" : "Question " + questionId);

        Color[] colors = {
                new Color(220, 53, 69),
                new Color(0, 123, 255),
                new Color(40, 167, 69),
                new Color(255, 193, 7)
        };

        for (int i = 0; i < game.answerButtons.length; i++) {
            boolean hasOption = i < options.size();
            game.answerButtons[i].setVisible(hasOption);
            game.answerButtons[i].setEnabled(hasOption && !game.waitingForNextQuestion);

            if (newQuestion) {
                game.answerButtons[i].setBackground(colors[i]);
            }

            if (hasOption) {
                game.answerButtons[i].setText(options.get(i));
            }
        }

        showScreen(SCREEN_GAME);
        startWaitPolling();
    }

    public void showResults(String resultText) {
        stopWaitPolling();
        results.resultArea.setText(resultText);

        if (!resultsSoundPlayed) {
            resultsSoundPlayed = true;
            musicPlayer.fadeStopMusic("finish");
        }

        showScreen(SCREEN_RESULTS);
    }

    public void showWaiting(String message) {
        waiting.messageLabel.setText("<html><div style='text-align:center;'>" + message + "</div></html>");
        showScreen(SCREEN_WAITING);
    }

    public void showError(String message) {
        setAuthBusy(false);
        musicPlayer.playSound("error");

        auth.errorPanel.setVisible(true);
        auth.errorLabel.setText(message);
        auth.errorPanel.setBackground(new Color(170, 60, 60));
    }

    public void setAuthBusy(boolean busy) {
        auth.authButton.setEnabled(!busy);
        auth.switchModeButton.setEnabled(!busy);
    }

    public void clearAuthFields() {
        auth.usernameField.setText("");
        auth.passwordField.setText("");
        auth.confirmPasswordField.setText("");
    }

    private void createWelcomePanel() {
        JPanel panel = createBackgroundPanel();
        panel.add(createTitlePanel("Welcome To Kaung's Quiz Game!", new Color(245, 137, 63)), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new GridLayout(1, 4, 10, 10));
        buttons.setOpaque(false);

        JButton startButton = createPrimaryButton("Start game!", ui.icon("gamepad.png"), new Color(0, 146, 219));
        JButton creditsButton = createPrimaryButton("Credits", ui.icon("waxTablet.png"), new Color(0, 146, 219));
        JButton settingsButton = createPrimaryButton("Settings", ui.icon("cog.png"), new Color(0, 146, 219));
        JButton quitButton = createPrimaryButton("Quit Game?", ui.icon("exit.png"), new Color(0, 146, 219));

        startButton.addActionListener(e -> { playPressed(); showScreen(SCREEN_AUTH); });
        creditsButton.addActionListener(e -> { playPressed(); showScreen(SCREEN_CREDITS); });
        settingsButton.addActionListener(e -> { playPressed(); showScreen(SCREEN_SETTINGS); });
        quitButton.addActionListener(e -> System.exit(0));

        buttons.add(startButton);
        buttons.add(creditsButton);
        buttons.add(settingsButton);
        buttons.add(quitButton);
        panel.add(buttons, BorderLayout.SOUTH);

        cardPanel.add(panel, SCREEN_WELCOME);
    }

    private void createSettingsPanel() {
        JPanel panel = createBackgroundPanel();
        panel.add(createTitlePanel("Settings", new Color(239, 119, 30)), BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(0, 2, 10, 10));
        center.setBackground(new Color(50, 50, 190, 128));
        center.setBorder(ui.blackLineBorder);

        center.add(createLabel("Volume", ui.icon("speaker.png"), ui.defaultFontBold));
        settings.volumeBar = new JProgressBar(0, 100);
        settings.volumeBar.setValue(settings.volume);
        settings.volumeBar.setStringPainted(true);
        settings.volumeBar.setFont(ui.defaultFontBold);
        settings.volumeBar.setBorder(ui.blackLineBorder);
        trackComponent(settings.volumeBar, null);
        center.add(wrap(settings.volumeBar));

        center.add(createLabel("Text Size", ui.icon("textSize.png"), ui.defaultFontBold));
        settings.textSizeBar = new JProgressBar(-10, 20);
        settings.textSizeBar.setValue(settings.scaleValue);
        settings.textSizeBar.setStringPainted(true);
        settings.textSizeBar.setString("Default");
        settings.textSizeBar.setFont(ui.defaultFontBold);
        settings.textSizeBar.setBorder(ui.blackLineBorder);
        trackComponent(settings.textSizeBar, null);
        center.add(wrap(settings.textSizeBar));

        for (int i = 0; i < 4; i++) center.add(new JLabel(""));

        settings.volumeBar.addMouseMotionListener(new MouseAdapter() {
            @Override public void mouseDragged(MouseEvent e) {
                int value = (int) (e.getX() / (float) settings.volumeBar.getWidth() * 100);
                settings.volume = Math.clamp(value, 0, 100);
                settings.volumeBar.setValue(settings.volume);
                if (!settings.muted) musicPlayer.setVolume(settings.volume);
            }
        });

        settings.textSizeBar.addMouseMotionListener(new MouseAdapter() {
            @Override public void mouseDragged(MouseEvent e) {
                int value = (int) (e.getX() / (float) settings.textSizeBar.getWidth() * 30) - 10;
                settings.scaleValue = Math.clamp(value, -10, 20);
                settings.textSizeBar.setValue(settings.scaleValue);
                if (settings.scaleValue < -5) settings.textSizeBar.setString("Small");
                else if (settings.scaleValue == 0) settings.textSizeBar.setString("Default");
                else if (settings.scaleValue < 5) settings.textSizeBar.setString("Medium");
                else if (settings.scaleValue < 15) settings.textSizeBar.setString("Big");
                else settings.textSizeBar.setString("Large");
                updateTrackedComponentSizes();
            }
        });

        JButton backButton = createPrimaryButton("Return", ui.icon("return.png"), new Color(146, 146, 219));
        backButton.addActionListener(e -> {
            playPressed();
            game.freezeUpdates = false;
            goBack();
        });

        panel.add(center, BorderLayout.CENTER);
        panel.add(backButton, BorderLayout.SOUTH);
        cardPanel.add(panel, SCREEN_SETTINGS);
    }

    private void createCreditsPanel() {
        JPanel panel = createBackgroundPanel();
        panel.add(createTitlePanel("Credits", new Color(70, 45, 180)), BorderLayout.NORTH);

        JTextArea textArea = new JTextArea("""
                Author : Kaung Nyi Naing
                Coded in : Java
                Using : IntelliJ

                Images
                Pattern Monster    https://pattern.monster/
                Game-icons.net     https://game-icons.net/

                Music and Sound Effects
                Pixabay            https://pixabay.com/

                Sound Editing
                123APPS            https://mp3cut.net/change-speed
                """);
        textArea.setEditable(false);
        textArea.setFont(ui.smallFontPlain);
        textArea.setBorder(BorderFactory.createCompoundBorder(ui.blackLineBorder, ui.smallGapBorder));
        textArea.setBackground(new Color(100, 10, 150));
        textArea.setForeground(Color.WHITE);

        JButton backButton = createPrimaryButton("Return", ui.icon("return.png"), new Color(146, 146, 219));
        backButton.addActionListener(e -> { playPressed(); goBack(); });

        panel.add(wrap(textArea), BorderLayout.CENTER);
        panel.add(backButton, BorderLayout.SOUTH);
        cardPanel.add(panel, SCREEN_CREDITS);
    }

    private void createAuthPanel() {
        JPanel panel = createBackgroundPanel();
        panel.add(createAuthTitlePanel("Login", new Color(74, 206,105)), BorderLayout.NORTH);
        panel.add(createAuthForm(), BorderLayout.CENTER);
        panel.add(createAuthButtons(), BorderLayout.SOUTH);
        cardPanel.add(panel, SCREEN_AUTH);
    }

    private JPanel createAuthTitlePanel(String text, Color color) {
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(color);

        auth.modeTitleLabel = new JLabel(text, SwingConstants.CENTER);
        auth.modeTitleLabel.setFont(ui.titleFontBold);
        auth.modeTitleLabel.setForeground(Color.WHITE);
        auth.modeTitleLabel.setBorder(BorderFactory.createCompoundBorder(ui.rainbowBorder, ui.smallGapBorder));

        titlePanel.add(auth.modeTitleLabel, BorderLayout.CENTER);
        trackComponent(auth.modeTitleLabel, null);

        return titlePanel;
    }

    private JPanel createAuthForm() {
        JPanel form = new JPanel(new GridLayout(0, 1, 10, 10));
        form.setOpaque(false);
        form.setBorder(ui.bigGapBorder);

        form.add(createLabel("Username:", null, ui.defaultFontBold));
        auth.usernameField = createTextField();
        form.add(auth.usernameField);

        form.add(createLabel("Password:", null, ui.defaultFontBold));
        auth.passwordField = createPasswordField();
        form.add(auth.passwordField);

        auth.confirmLabel = createLabel("Confirm Password:", null, ui.defaultFontBold);
        auth.confirmPasswordField = createPasswordField();
        auth.confirmLabel.setVisible(false);
        auth.confirmPasswordField.setVisible(false);
        form.add(auth.confirmLabel);
        form.add(auth.confirmPasswordField);

        return form;
    }

    private JPanel createAuthButtons() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        buttonPanel.setOpaque(false);

        auth.authButton = createPrimaryButton("Login", ui.icon("login.png"), new Color(0, 200, 255));
        auth.switchModeButton = createPrimaryButton("Create Account", null, new Color(0, 170, 220));

        auth.errorPanel = new JPanel(new BorderLayout());
        auth.errorPanel.setVisible(false);
        auth.errorLabel = createLabel("", null, ui.defaultFontBold);
        auth.errorPanel.add(auth.errorLabel, BorderLayout.CENTER);
        auth.errorPanel.setBorder(ui.blackLineBorder);

        auth.authButton.addActionListener(e -> submitAuth());
        auth.switchModeButton.addActionListener(e -> toggleAuthMode());

        buttonPanel.add(auth.authButton);
        buttonPanel.add(auth.switchModeButton);
        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(auth.errorPanel, BorderLayout.CENTER);
        return panel;
    }

    private void createWaitingPanel() {
        JPanel panel = createBackgroundPanel();
        panel.add(createTitlePanel("Waiting Room", new Color(66, 102, 180)), BorderLayout.NORTH);

        // Create the purple box panel
        waiting.messagePanel = new JPanel(new BorderLayout());
        waiting.messagePanel.setBackground(new Color(120, 70, 170)); // purple
        waiting.messagePanel.setBorder(ui.blackLineBorder);

        waiting.messageLabel = new JLabel("", SwingConstants.CENTER);
        waiting.messageLabel.setFont(ui.largeFontBold);
        waiting.messageLabel.setForeground(Color.WHITE);
        waiting.messageLabel.setBorder(ui.bigGapBorder);

        waiting.messagePanel.add(waiting.messageLabel, BorderLayout.CENTER);

        panel.add(waiting.messagePanel, BorderLayout.CENTER);
        cardPanel.add(panel, SCREEN_WAITING);
    }

    private void createGamePanel() {
        JPanel panel = createBackgroundPanel();

        JPanel top = new JPanel(new GridBagLayout());
        top.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(10, 10, 10, 10);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridy = 0;

        game.questionNumberLabel = createLabel("Question", null, ui.largeFontBold);
        game.questionNumberLabel.setOpaque(true);
        game.questionNumberLabel.setBackground(new Color(109, 155, 81));
        game.questionNumberLabel.setBorder(ui.blackLineBorder);
        game.questionNumberLabel.setHorizontalAlignment(SwingConstants.LEFT);

        game.timerLabel = createLabel("Time: 0", ui.icon("alarm.png"), ui.largeFontBold);
        game.timerLabel.setOpaque(true);
        game.timerLabel.setBackground(new Color(109, 155, 81));
        game.timerLabel.setBorder(ui.blackLineBorder);
        game.timerLabel.setHorizontalAlignment(SwingConstants.LEFT);

        c.gridx = 0; c.gridwidth = 3; c.weightx = 1.0; top.add(game.questionNumberLabel, c);
        c.gridx = 3; c.gridwidth = 2; top.add(game.timerLabel, c);

        c.gridwidth = 1; c.weightx = 0;
        JButton settingsButton = createMenuButton(ui.icon("cog.png"));
        settingsButton.addActionListener(e -> {
            playPressed();
            game.freezeUpdates = true;
            showScreen(SCREEN_SETTINGS);
        });
        c.gridx = 5; top.add(settingsButton, c);

        game.muteCheckBox = new JCheckBox(ui.icon("speaker.png"), false);
        trackComponent(game.muteCheckBox, ui.icon("speaker.png"));
        ui.originalImages.put(game.muteCheckBox, ui.icon("speaker.png").getImage());
        game.muteCheckBox.setSelectedIcon(ui.icon("speakerOff.png"));
        ui.selectedImages.put(game.muteCheckBox, ui.icon("speakerOff.png").getImage());
        game.muteCheckBox.setFocusPainted(false);
        game.muteCheckBox.setBorder(BorderFactory.createCompoundBorder(ui.blackLineBorder, ui.raisedBevelBorder));
        game.muteCheckBox.setBorderPainted(true);
        game.muteCheckBox.setBackground(new Color(109, 155, 81));
        game.muteCheckBox.addActionListener(e -> toggleMute());
        c.gridx = 6; top.add(game.muteCheckBox, c);

        panel.add(top, BorderLayout.NORTH);

        JPanel questionPanel = new JPanel(new BorderLayout());
        questionPanel.setBackground(Color.WHITE);
        questionPanel.setBorder(ui.blackLineBorder);
        game.questionLabel = new JLabel("Waiting for question...", SwingConstants.CENTER);
        game.questionLabel.setFont(ui.largeFontPlain);
        game.questionLabel.setBorder(ui.smallGapBorder);
        questionPanel.add(game.questionLabel, BorderLayout.CENTER);
        panel.add(questionPanel, BorderLayout.CENTER);

        JPanel answers = new JPanel(new GridLayout(2, 2, 10, 10));
        answers.setOpaque(false);
        answers.setBorder(ui.smallGapBorder);
        Color[] colors = {
                new Color(220, 53, 69),
                new Color(0, 123, 255),
                new Color(40, 167, 69),
                new Color(255, 193, 7)
        };

        for (int i = 0; i < game.answerButtons.length; i++) {
            final int answerIndex = i;
            JButton button = new JButton("Answer " + (i + 1));
            button.setFont(ui.defaultFontBold);
            button.setFocusPainted(false);
            button.setForeground(Color.WHITE);
            button.setBackground(colors[i]);
            button.setBorder(ui.buttonBorder);
            button.addActionListener(e -> submitAnswer(answerIndex));
            game.answerButtons[i] = button;
            answers.add(button);
        }

        panel.add(answers, BorderLayout.SOUTH);
        cardPanel.add(panel, SCREEN_GAME);
    }

    private void createFeedbackPanel() {
        JPanel panel = createBackgroundPanel();
        feedback.feedbackPanel = createTitlePanel("", new Color(60, 120, 220));
        feedback.feedbackLabel = createLabel("Waiting...", null, ui.titleFontBold);
        feedback.feedbackPanel.add(feedback.feedbackLabel, BorderLayout.CENTER);
        feedback.feedbackPanel.setBorder(ui.blackLineBorder);
        panel.add(feedback.feedbackPanel, BorderLayout.CENTER);
        cardPanel.add(panel, SCREEN_FEEDBACK);
    }

    private void createResultsPanel() {
        JPanel panel = createBackgroundPanel();
        panel.add(createTitlePanel("Results!", new Color(0, 219, 100)), BorderLayout.NORTH);

        results.resultArea = new JTextArea();
        results.resultArea.setEditable(false);
        results.resultArea.setFont(ui.defaultFontPlain);
        results.resultArea.setBorder(BorderFactory.createCompoundBorder(ui.blackLineBorder, ui.bigGapBorder));
        panel.add(wrap(results.resultArea), BorderLayout.CENTER);

        JButton restartButton = createPrimaryButton("Restart!", ui.icon("cycle.png"), new Color(0, 146, 219));
        restartButton.addActionListener(e -> {
            playPressed();
            clearAuthFields();
            stopWaitPolling();
            resultsSoundPlayed = false;
            game.currentQuestionId = 0;
            game.lastDisplayedTime = 0;
            game.waitingForNextQuestion = false;
            game.freezeUpdates = false;
            musicPlayer.playBackgroundMusic();
            showScreen(SCREEN_WELCOME);
        });
        panel.add(restartButton, BorderLayout.SOUTH);

        cardPanel.add(panel, SCREEN_RESULTS);
    }

    private void submitAuth() {
        playPressed();
        String username = auth.usernameField.getText().trim();
        String password = new String(auth.passwordField.getPassword()).trim();
        String confirm = new String(auth.confirmPasswordField.getPassword()).trim();

        auth.errorPanel.setVisible(true);

        if (username.isEmpty()) { showError("Please enter a username."); return; }
        if (password.isEmpty()) { showError("Please enter a password."); return; }
        if (auth.registerMode && !password.equals(confirm)) { showError("Passwords do not match."); return; }

        setAuthBusy(true);
        auth.errorPanel.setVisible(false);

        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                String authResponse;
                if (auth.registerMode) {
                    authResponse = connection.register(username, password);
                } else {
                    authResponse = connection.login(username, password);
                }

                List<String> authParts = QuizClientConnection.splitMessage(authResponse);
                if (authParts.isEmpty()) throw new RuntimeException("Empty server response.");
                if ("AUTH_FAIL".equals(authParts.getFirst()) || "ERROR".equals(authParts.getFirst())) {
                    throw new RuntimeException(authParts.size() > 1 ? authParts.get(1) : "Authentication failed.");
                }
                if (!"AUTH_OK".equals(authParts.getFirst())) {
                    throw new RuntimeException("Unexpected auth response: " + authResponse);
                }
                return authParts.size() > 1 ? authParts.get(1) : "Login successful.";
            }

            @Override
            protected void done() {
                try {
                    String authMessage = get();
                    setAuthBusy(false);
                    musicPlayer.playSound("success");
                    clearAuthFields();
                    showWaiting(authMessage + "<br>Waiting for host to choose a quiz and start the game...");
                    startWaitPolling();
                } catch (Exception e) {
                    handleGuiError(e);
                }
            }
        };

        worker.execute();
    }

    private void toggleAuthMode() {
        playPressed();

        setAuthBusy(false);

        auth.registerMode = !auth.registerMode;
        auth.modeTitleLabel.setText(auth.registerMode ? "Register" : "Login");
        auth.authButton.setText(auth.registerMode ? "Register" : "Login");
        auth.switchModeButton.setText(auth.registerMode ? "Back to Login" : "Create Account");
        auth.confirmLabel.setVisible(auth.registerMode);
        auth.confirmPasswordField.setVisible(auth.registerMode);

        auth.errorPanel.setVisible(false);
        auth.errorLabel.setText("");

        cardPanel.revalidate();
        cardPanel.repaint();
    }

    private void submitAnswer(int answerIndex) {
        playPressed();
        game.waitingForNextQuestion = true;

        for (JButton button : game.answerButtons) {
            button.setEnabled(false);
        }

        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                return connection.submitAnswer(answerIndex);
            }

            @Override
            protected void done() {
                try {
                    String response = get();
                    List<String> parts = QuizClientConnection.splitMessage(response);
                    if (parts.isEmpty()) throw new RuntimeException("Empty answer response.");
                    if ("ERROR".equals(parts.getFirst())) throw new RuntimeException(parts.size() > 1 ? parts.get(1) : "Answer failed.");
                    if (!"ANSWER_RESULT".equals(parts.getFirst())) throw new RuntimeException("Unexpected answer response: " + response);

                    boolean correct = parts.size() > 1 && Boolean.parseBoolean(parts.get(1));
                    int correctIndex = parts.size() > 3 ? Integer.parseInt(parts.get(3)) : -1;

                    musicPlayer.playSound(correct ? "correct" : "wrong");
                    highlightAnswerResult(correctIndex);

                    startWaitPolling();
                } catch (Exception e) {
                    handleGuiError(e);
                }
            }
        };

        worker.execute();
    }

    private void highlightAnswerResult(int correctIndex) {
        game.freezeUpdates = true;

        for (int i = 0; i < game.answerButtons.length; i++) {
            JButton button = game.answerButtons[i];
            if (!button.isVisible()) continue;

            if (i == correctIndex) {
                button.setBackground(new Color(40, 167, 69));
            } else {
                button.setBackground(new Color(220, 53, 69));
            }
        }

        // After 1 second, allow updates again
        Timer freezeTimer = new Timer(1000, e -> game.freezeUpdates = false);
        freezeTimer.setRepeats(false);
        freezeTimer.start();
    }

    private void startWaitPolling() {
        if (waitPollTimer == null) {
            waitPollTimer = new Timer(1000, e -> pollWaitStatus());
        }
        if (!waitPollTimer.isRunning()) {
            waitPollTimer.start();
        }
    }

    private void stopWaitPolling() {
        if (waitPollTimer != null) {
            waitPollTimer.stop();
        }
        waitPollInFlight = false;
    }

    private void pollWaitStatus() {
        if (waitPollInFlight) return;
        waitPollInFlight = true;

        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                return connection.requestWaitStatus();
            }

            @Override
            protected void done() {
                try {
                    String response = get();
                    waitPollInFlight = false;
                    List<String> parts = QuizClientConnection.splitMessage(response);
                    if (parts.isEmpty()) return;

                    String type = parts.getFirst();
                    switch (type) {
                        case "WAITING" -> {
                            String msg = parts.size() > 1 ? parts.get(1) : "Waiting for host...";
                            showWaiting(msg);
                        }
                        case "COUNTDOWN" -> {
                            String count = parts.size() > 1 ? parts.get(1) : "3";
                            showWaiting(
                                    "Game starting in...<br><span style='font-size:36px;'>" + count + "</span>"
                            );
                        }
                        case "QUESTION" -> {
                            int questionId = parts.size() > 1 ? Integer.parseInt(parts.get(1)) : 0;
                            int timeLimit = parts.size() > 2 ? Integer.parseInt(parts.get(2)) : 0;
                            String questionText = parts.size() > 3 ? parts.get(3) : "Question";
                            List<String> options = new ArrayList<>();
                            for (int i = 4; i < parts.size(); i++) {
                                options.add(parts.get(i));
                            }
                            showQuestion(questionId, timeLimit, questionText, options);
                        }
                        case "GAME_RESULT" -> showResults(formatGameResult(parts));
                        case "ERROR" -> showError(parts.size() > 1 ? parts.get(1) : "Unknown server error.");
                        default -> showError("Unexpected wait response: " + response);
                    }
                } catch (Exception e) {
                    waitPollInFlight = false;
                    showError(e.getMessage() == null ? "Unknown error" : e.getMessage());
                }
            }
        };

        worker.execute();
    }

    private void handleGuiError(Exception error) {
        setAuthBusy(false);

        String message = error.getMessage();

        if (message == null || message.isBlank()) {
            message = "Unknown error";
        }

        // Remove "java.lang.RuntimeException: " if present
        if (message.contains(":")) {
            message = message.substring(message.indexOf(":") + 1).trim();
        }

        showError(message);
    }

    private String formatGameResult(List<String> parts) {
        String player = parts.size() > 1 ? parts.get(1) : "Player";
        String score = parts.size() > 2 ? parts.get(2) : "0";
        String correct = parts.size() > 3 ? parts.get(3) : "0";
        String total = parts.size() > 4 ? parts.get(4) : "0";

        StringBuilder text = new StringBuilder();
        text.append("Your Result\n")
                .append("Player: ").append(player).append("\n")
                .append("Final Score: ").append(score).append("\n")
                .append("Correct Answers: ").append(correct).append("/").append(total)
                .append("\n\nCurrent Game Results\n");

        for (int i = 5; i < parts.size(); i++) {
            String[] row = parts.get(i).split(":");
            if (row.length >= 3) {
                text.append(row[0])
                        .append(" - Score: ").append(row[1])
                        .append(", Correct: ").append(row[2]).append("/").append(total)
                        .append("\n");
            }
        }
        return text.toString();
    }

    private JPanel createBackgroundPanel() {
        Image background = ui.image("backgroundPattern.png");
        return new ImagePanel(background, new BorderLayout(10, 10), ui.bigGapBorder);
    }

    private JPanel wrap(JComponent component) {
        JPanel panel = new JPanel(new GridLayout(1, 1));
        panel.setOpaque(false);
        panel.setBorder(ui.smallGapBorder);
        panel.add(component);
        return panel;
    }

    private JButton createMenuButton(ImageIcon icon) {
        JButton button = new JButton(icon);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(ui.blackLineBorder, ui.raisedBevelBorder));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(109, 155, 81));
        trackComponent(button, icon);
        return button;
    }

    private JButton createPrimaryButton(String text, ImageIcon icon, Color color) {
        JButton button = new JButton(text, icon);
        button.setFont(ui.defaultFontBold);
        button.setFocusPainted(false);
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setBorder(ui.buttonBorder);
        trackComponent(button, icon);
        return button;
    }

    private JLabel createLabel(String text, ImageIcon icon, Font font) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setIcon(icon);
        label.setFont(font);
        label.setForeground(Color.WHITE);
        label.setBorder(ui.smallGapBorder);
        trackComponent(label, icon);
        return label;
    }

    private JPanel createTitlePanel(String text, Color color) {
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(color);
        JLabel title = new JLabel(text, SwingConstants.CENTER);
        title.setFont(ui.titleFontBold);
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createCompoundBorder(ui.rainbowBorder, ui.smallGapBorder));
        titlePanel.add(title, BorderLayout.CENTER);
        trackComponent(title, null);
        return titlePanel;
    }

    private JTextField createTextField() {
        JTextField field = new JTextField();
        field.setFont(ui.defaultFontPlain);
        field.setBorder(BorderFactory.createCompoundBorder(ui.blackLineBorder, ui.bigGapBorder));
        field.setPreferredSize(new Dimension(250, 50));
        return field;
    }

    private JPasswordField createPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setFont(ui.defaultFontPlain);
        field.setBorder(BorderFactory.createCompoundBorder(ui.blackLineBorder, ui.bigGapBorder));
        field.setPreferredSize(new Dimension(250, 50));
        return field;
    }

    private void trackComponent(JComponent component, ImageIcon icon) {
        ui.scalableComponents.add(component);
        ui.originalImages.put(component, icon == null ? null : icon.getImage());
        ui.originalFonts.put(component, component.getFont());
    }

    private void updateTrackedComponentSizes() {
        for (JComponent component : ui.scalableComponents) {
            Font originalFont = ui.originalFonts.get(component);
            if (originalFont != null) {
                float newSize = Math.max(8, originalFont.getSize2D() + settings.scaleValue);
                component.setFont(originalFont.deriveFont(newSize));
            }

            if (component instanceof JProgressBar bar) {
                bar.repaint();
            }

            Image original = ui.originalImages.get(component);
            if (original != null) {
                int newWidth = Math.max(8, ui.iconWidth + settings.scaleValue);
                int newHeight = Math.max(8, ui.iconHeight + settings.scaleValue);

                Image scaled = original.getScaledInstance(newWidth, newHeight, Image.SCALE_SMOOTH);
                ImageIcon scaledIcon = new ImageIcon(scaled);

                switch (component) {
                    case JLabel label -> label.setIcon(scaledIcon);
                    case JButton button -> button.setIcon(scaledIcon);
                    case JCheckBox checkBox -> {
                        checkBox.setIcon(scaledIcon);

                        Image selectedOriginal = ui.selectedImages.get(checkBox);
                        if (selectedOriginal != null) {
                            Image scaledSelected = selectedOriginal.getScaledInstance(
                                    newWidth, newHeight, Image.SCALE_SMOOTH
                            );
                            checkBox.setSelectedIcon(new ImageIcon(scaledSelected));
                        }
                    }
                    default -> {
                    }
                }
            }
        }

        cardPanel.revalidate();
        cardPanel.repaint();
    }

    private void playPressed() { musicPlayer.playSound("pressed"); }

    private void loadUiResources() {
        FileLoader loader = new FileLoader();

        ui.smallFontPlain = new Font("Berlin Sans FB", Font.BOLD, 16);
        ui.defaultFontBold = new Font("Comic Sans MS", Font.BOLD, 20);
        ui.defaultFontPlain = new Font("Comic Sans MS", Font.PLAIN, 20);
        ui.largeFontPlain = new Font("Arial Black", Font.PLAIN, 24);
        ui.largeFontBold = new Font("Arial Black", Font.BOLD, 24);
        ui.titleFontBold = new Font("Impact", Font.BOLD, 36);

        ui.smallGapBorder = BorderFactory.createEmptyBorder(10, 10, 10, 10);
        ui.bigGapBorder = BorderFactory.createEmptyBorder(20, 20, 20, 20);
        ui.raisedBevelBorder = BorderFactory.createRaisedBevelBorder();
        ui.blackLineBorder = BorderFactory.createLineBorder(Color.BLACK, 2);
        ui.whiteLineBorder = BorderFactory.createLineBorder(Color.WHITE, 2);

        Border redLineBorder = BorderFactory.createLineBorder(new Color(250, 100, 100), 5);
        Border blueLineBorder = BorderFactory.createLineBorder(new Color(50, 183, 255), 5);
        Border greenLineBorder = BorderFactory.createLineBorder(new Color(90, 227, 69), 5);
        Border yellowLineBorder = BorderFactory.createLineBorder(new Color(255, 223, 75), 5);

        ui.buttonBorder = BorderFactory.createCompoundBorder(ui.blackLineBorder,
                BorderFactory.createCompoundBorder(ui.raisedBevelBorder, ui.bigGapBorder));

        ui.rainbowBorder = BorderFactory.createCompoundBorder(ui.whiteLineBorder,
                BorderFactory.createCompoundBorder(redLineBorder,
                        BorderFactory.createCompoundBorder(blueLineBorder,
                                BorderFactory.createCompoundBorder(greenLineBorder, yellowLineBorder))));

        ui.imageLibrary = loader.loadImages("src/quizGame/resources/images");
        ui.iconLibrary = loader.loadIcons("src/quizGame/resources/icons", ui.iconWidth, ui.iconHeight);
    }

    private static class UiResources {
        private final int iconWidth = 36;
        private final int iconHeight = 36;
        private final List<JComponent> scalableComponents = new ArrayList<>();
        private Map<String, Image> imageLibrary = new HashMap<>();
        private Map<String, ImageIcon> iconLibrary = new HashMap<>();
        private final Map<JComponent, Image> originalImages = new HashMap<>();
        private final Map<JComponent, Font> originalFonts = new HashMap<>();
        private final Map<JCheckBox, Image> selectedImages = new HashMap<>();

        private Font smallFontPlain;
        private Font defaultFontBold;
        private Font defaultFontPlain;
        private Font largeFontPlain;
        private Font largeFontBold;
        private Font titleFontBold;

        private Border smallGapBorder;
        private Border bigGapBorder;
        private Border raisedBevelBorder;
        private Border blackLineBorder;
        private Border whiteLineBorder;
        private Border buttonBorder;
        private Border rainbowBorder;

        private Image image(String name) { return imageLibrary.get(name); }
        private ImageIcon icon(String name) { return iconLibrary.get(name); }
    }

    private static class SettingsState {
        private int volume = 50;
        private int scaleValue = 0;
        private boolean muted;
        private JProgressBar volumeBar;
        private JProgressBar textSizeBar;
    }

    private static class AuthUi {
        private boolean registerMode;
        private JLabel modeTitleLabel;
        private JTextField usernameField;
        private JPasswordField passwordField;
        private JLabel confirmLabel;
        private JPasswordField confirmPasswordField;
        private JButton authButton;
        private JButton switchModeButton;
        private JPanel errorPanel;
        private JLabel errorLabel;
    }

    private static class WaitingUi {
        private JLabel messageLabel;
        private JPanel messagePanel;
    }

    private static class GameUi {
        private JLabel questionNumberLabel;
        private JLabel timerLabel;
        private JLabel questionLabel;
        private final JButton[] answerButtons = new JButton[4];
        private JCheckBox muteCheckBox;
        private boolean waitingForNextQuestion;
        private int currentQuestionId;
        private boolean freezeUpdates;
        private int lastDisplayedTime;
    }

    private static class FeedbackUi {
        private JPanel feedbackPanel;
        private JLabel feedbackLabel;
    }

    private static class ResultUi {
        private JTextArea resultArea;
    }
}
