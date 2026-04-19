package quizGame;

import javax.swing.*;
import javax.swing.Timer;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.*;
import java.net.URL;
import java.util.*;
import java.util.List;

public class CardLayoutFrame extends JFrame {
    // General Variables
    private final JPanel cardPanel;
    private final CardLayout cardLayout;
    private final ButtonHandler handler;
    private final MouseActionListener barDragHandler;
    private final GridBagConstraints gbc;
    private final Stack<String> panelHistory = new Stack<>();
    private final Timer gameTimer;
    private final int maxNumberOfQuizes = 16;
    public int currentNumberOfQuizes = 4;

    private final List<JComponent> scalableComponentList = new ArrayList<>();

    // File Paths
    private final String iconPath = "src/quizGame/resources/icons";
    private final String imagePath = "src/quizGame/resources/images";

    // General Panel Buttons
    private JButton startButton;
    private JButton quitButton;
    private JButton settingsButton;
    private JButton settingsBackButton;
    private JButton creditsButton;
    private JButton creditsBackButton;
    private final List<JButton> quizSelectButtons = new ArrayList<>();
    private final JButton[] answerButtons = new JButton[4];
    private JButton skipQuizButton;
    private JButton restartButton;

    // Menu Buttons
    private JButton menuSettingsButton;
    private JCheckBox muteCheckBox;
    private JLabel menuLabel;

    // Sliders and Progress Bar
    private JProgressBar volumeBar;
    private int volume = 50;
    int lastVolume = volume;
    private JProgressBar textSizeBar;
    private int scaleValue = 0;

    // Panels in CardLayout
    private ImagePanel welcomePanel;
    private ImagePanel settingsPanel;
    private ImagePanel creditsPanel;
    private ImagePanel usernamePanel;
    private ImagePanel chooseQuizPanel;
    private ImagePanel gamePanel;
    private ImagePanel answerCheckPanel;
    private ImagePanel resultPanel;

    // Fonts
    private Font smallFontPlain;
    private Font defaultFontBold;
    private Font defaultFontPlain;
    private Font largeFontPlain;
    private Font largeFontBold;
    private Font titleFontBold;

    // Borders
    private Border smallGapBorder;
    private Border bigGapBorder;
    private Border raisedBevelBorder;
    private Border blackLineBorder;
    private Border whiteLineBorder;
    private Border buttonBorder;
    private Border redLineBorder;
    private Border blueLineBorder;
    private Border greenLineBorder;
    private Border yellowLineBorder;
    private Border rainbowBorder;

    // Images and Icons
    private final List<String> imageNames;
    private final List<String> iconNames;
    private final int iconWidth = 36;
    private final int iconHeight = 36;
    // Use a Map to store the original Image objects for scaling later
    private final Map<String, Image> imageLibrary = new HashMap<>();
    private final Map<String, ImageIcon> iconLibrary = new HashMap<>();
    private final Map<Object, Image> originalImages = new HashMap<>();

    // Username Panel variables
    private JPanel errorPromptPanel;
    private JTextField inputField;
    private JLabel errorPromptLabel;
    private String userName;
    private JLabel questionLabel;

    // Result Panel variables
    private final int maxPastResults = 10;
    private final List<JLabel> pastQuizLabels = new ArrayList<>();
    private final List<JLabel> pastUsernameLabels = new ArrayList<>();
    private final List<JLabel> pastScoreLabels = new ArrayList<>();
    private int pastPlays = 0;
    private final List<Integer> pastScores;
    private final List<String> pastUserNames;
    private final List<Integer> pastQuizes;
    private int points = 0;

    // Game Panel variables
    private int currentQuestionIdx;
    private int currentQuizIdx;
    private JLabel timerLabel;
    private final List<List<List<String>>> questionPairs;
    private final List<List<Integer>> correctAnswers;
    private List<String> quizNames;
    private final List<Integer> timePerQuestions;
    private int secondsRemaining;
    private Timer timerLabelUpdater;

    // Feedback Panel variables
    private JPanel feedbackPanel;
    private JLabel feedbackLabel;

    // Music Player variables
    private final MusicPlayer musicPlayer;

    private boolean isRegisterMode = false;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel confirmLabel;
    private JPasswordField confirmPasswordField;
    private JButton authButton;
    private JButton switchModeButton;

    // Main Constructor method
    public CardLayoutFrame() {
        musicPlayer = new MusicPlayer();
        musicPlayer.playBackgroundMusic();

        pastScores = new ArrayList<>();
        pastUserNames = new ArrayList<>();
        pastQuizes = new ArrayList<>();
        questionPairs = new ArrayList<>();
        correctAnswers = new ArrayList<>();
        quizNames = new ArrayList<>();
        timePerQuestions = new ArrayList<>();
        currentQuestionIdx = 0;

        gbc = new GridBagConstraints();

        FileLoader questionsLoader = new FileLoader();
        imageNames = questionsLoader.getFileNames(imagePath);
        iconNames = questionsLoader.getFileNames(iconPath);

        loadFonts();
        loadBorders();
        loadAllIcons();
        loadAllImages();

        gameTimer = new Timer(1000, e -> timeExpired());
        gameTimer.setRepeats(false);

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        handler = new ButtonHandler();
        barDragHandler = new MouseActionListener();

        createWelcomePanel();
        createSettingsPanel();
        createCreditsPanel();
        createAuthPanel();
        createGamePanel();
        createAnswerCheckPanel();
        createResultPanel();

        cardLayout.show(cardPanel, "W");
        panelHistory.push("W");
        add(cardPanel);
    }

    // Loads all predefined fonts
    private void loadFonts() {
        smallFontPlain = new Font ("Berlin Sans FB", Font.BOLD, 16);
        defaultFontBold = new Font("Comic Sans MS", Font.BOLD, 24);
        defaultFontPlain = new Font("Comic Sans MS", Font.PLAIN, 24);
        largeFontPlain = new Font("Ariel Black", Font.PLAIN, 32);
        largeFontBold = new Font("Ariel Black", Font.BOLD, 32);
        titleFontBold = new Font("Impact", Font.BOLD, 40);
    }

    // Loads all predefined borders
    private void loadBorders() {
        smallGapBorder = BorderFactory.createEmptyBorder(10,10,10,10);
        bigGapBorder = BorderFactory.createEmptyBorder(20,20,20,20);
        raisedBevelBorder = BorderFactory.createRaisedBevelBorder();
        blackLineBorder = BorderFactory.createLineBorder(Color.BLACK, 2);
        whiteLineBorder = BorderFactory.createLineBorder(Color.WHITE, 2);
        buttonBorder = BorderFactory.createCompoundBorder(blackLineBorder,
                BorderFactory.createCompoundBorder(raisedBevelBorder, bigGapBorder));
        redLineBorder = BorderFactory.createLineBorder(new Color(250, 100, 100),5);
        blueLineBorder = BorderFactory.createLineBorder(new Color(50, 183, 255), 5);
        greenLineBorder = BorderFactory.createLineBorder(new Color(90, 227, 69),5);
        yellowLineBorder = BorderFactory.createLineBorder(new Color(255, 223, 75),5);
        rainbowBorder = BorderFactory.createCompoundBorder(whiteLineBorder,
                BorderFactory.createCompoundBorder(redLineBorder,
                        BorderFactory.createCompoundBorder(blueLineBorder,
                                BorderFactory.createCompoundBorder(greenLineBorder, yellowLineBorder))));
    }

    private void updateComponentSizes() {
        float fontSize;
        // Update all Labels
        for (JComponent component : scalableComponentList) {
            // dynamically adjust font size based on font names
            Font font = component.getFont();
            if (font.getFontName().equals("Berlin Sans FB")) { fontSize = 16 + scaleValue; }
            else if (font.getFontName().equals("Comic Sans MS")) { fontSize = 24 + scaleValue; }
            else if (font.getFontName().equals("Ariel Black")) { fontSize = 32 + scaleValue; }
            else if (font.getFontName().equals("Impact")) { fontSize = 40 + scaleValue; }
            else { fontSize = 24 + scaleValue; }
            component.setFont(component.getFont().deriveFont(fontSize));

            // Update Icon if the label has one
            if (originalImages.containsKey(component)) {
                Image img = originalImages.get(component);
                if (img != null) {
                    img = img.getScaledInstance(iconWidth + scaleValue, iconHeight + scaleValue, Image.SCALE_SMOOTH);
                    ImageIcon icon = new ImageIcon(img);
                    // Check type only for the setIcon call
                    if (component instanceof JLabel) {
                        ((JLabel) component).setIcon(icon);
                    } else if (component instanceof JButton) {
                        ((JButton) component).setIcon(icon);
                    } else if (component instanceof JCheckBox) {
                        ((JCheckBox) component).setIcon(icon);
                    }
                }
            }
        }
        // Refresh the current visible panel in CardLayout
        cardPanel.revalidate();
        cardPanel.repaint();
    }

    private void loadAllIcons() {
        for (String name : iconNames) {
            String path = "resources/icons/" + name;
            URL imgURL = getClass().getResource(path);
            // check if image exists
            if (imgURL != null) {
                Image img = new ImageIcon(imgURL).getImage();
                img = img.getScaledInstance(iconWidth, iconHeight, Image.SCALE_SMOOTH);
                ImageIcon icon = new ImageIcon(img);
                iconLibrary.put(name, icon);
            } else {
                System.err.println("Could not find file: " + path);
            }
        }
    }
    
    private void loadAllImages() {
        for (String name : imageNames) {
            String path = "resources/images/" + name;
            URL imgURL = getClass().getResource(path);
            // check if image exists
            if (imgURL != null) {
                Image img = new ImageIcon(imgURL).getImage();
                imageLibrary.put(name, img);
            } else {
                System.err.println("Could not find file: " + path);
            }
        }
    }

    // Used for creating menu buttons
    private JButton createMenuButton(ImageIcon icon) {
        JButton button = new JButton(icon);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(blackLineBorder, raisedBevelBorder));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(109,155,81));
        scalableComponentList.add(button);
        if (icon != null) originalImages.put(button, icon.getImage());
        else originalImages.put(button, null);
        return button;
    }

    // Used to create all primary panel buttons
    private JButton createPrimaryButton(String text, ImageIcon icon, Color color) {
        JButton button = new JButton(text, icon);
        button.setFont(defaultFontBold);
        button.setFocusPainted(false);
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setBorder(buttonBorder);
        scalableComponentList.add(button);
        if (icon != null) originalImages.put(button, icon.getImage());
        else originalImages.put(button, null);
        return button;
    }

    // Used to create labels
    private JLabel createLabel(String text, ImageIcon icon, Font font) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setIcon(icon);
        label.setFont(font);
        label.setForeground(Color.WHITE);
        label.setBorder(smallGapBorder);
        scalableComponentList.add(label);
        if (icon != null) originalImages.put(label, icon.getImage());
        else originalImages.put(label, null);
        return label;
    }

    // Used to create a table style label
    private JLabel createResultLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(smallFontPlain);
        label.setBorder(blackLineBorder);
        label.setBorder(blackLineBorder);
        label.setOpaque(true);
        scalableComponentList.add(label);
        originalImages.put(label, null);
        return label;
    }

    // Used to create a title panel
    private JPanel createTitlePanel(String text, Color color) {
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(color);
        JLabel title = new JLabel(text, SwingConstants.CENTER);
        title.setFont(titleFontBold);
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createCompoundBorder(rainbowBorder, smallGapBorder));
        titlePanel.add(title, BorderLayout.CENTER);
        scalableComponentList.add(title);
        originalImages.put(title, null);
        return titlePanel;
    }

    // Welcome Panel
    // Title panel that welcomes the player
    private void createWelcomePanel() {
        welcomePanel = new ImagePanel(imageLibrary.get("backgroundPattern.png"), new BorderLayout(10,10), bigGapBorder);
        welcomePanel.add(new JButton("hello"));

        JPanel titlePanel = createTitlePanel("Welcome To Kaung's Quiz Game!",new Color(245, 137, 63));
        welcomePanel.add(titlePanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(0,4,10,10));
        buttonPanel.setOpaque(false);
        startButton = createPrimaryButton("Start game!", iconLibrary.get("gamepad.png"), new Color(0, 146, 219));
        buttonPanel.add(startButton);
        creditsButton = createPrimaryButton("Credits", iconLibrary.get("waxTablet.png"), new Color(0, 146, 219));
        buttonPanel.add(creditsButton);
        settingsButton = createPrimaryButton("Setting", iconLibrary.get("cog.png"), new Color(0, 146, 219));
        buttonPanel.add(settingsButton);
        quitButton = createPrimaryButton("Quit Game?", iconLibrary.get("exit.png"), new Color(0, 146, 219));
        buttonPanel.add(quitButton);
        welcomePanel.add(buttonPanel, BorderLayout.SOUTH);

        startButton.addActionListener(handler);
        quitButton.addActionListener(handler);
        settingsButton.addActionListener(handler);
        creditsButton.addActionListener(handler);

        cardPanel.add(welcomePanel, "W");
    }

    // Settings Panel
    // Used to change various settings regarding the game
    private void createSettingsPanel() {
        settingsPanel = new ImagePanel(imageLibrary.get("backgroundPattern.png"),  new BorderLayout(10,10), bigGapBorder);

        JPanel titlePanel = createTitlePanel("Settings", new Color(239,119,30));
        settingsPanel.add(titlePanel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new GridLayout(0,2,10,10));
        buttonPanel.setBackground(new Color(50, 50, 190, 128));
        buttonPanel.setBorder(blackLineBorder);
        JLabel volumeLabel = createLabel("Volume", iconLibrary.get("speaker.png"), defaultFontBold);
        buttonPanel.add(volumeLabel);

        JPanel volumePanel = new JPanel(new GridLayout(1,1));
        volumePanel.setBorder(smallGapBorder);
        volumePanel.setOpaque(false);
        volumeBar = new JProgressBar(0, 100);
        volumeBar.setValue(volume);
        volumeBar.setBorder(blackLineBorder);
        volumeBar.setFont(defaultFontBold);
        volumeBar.setStringPainted(true);
        volumePanel.add(volumeBar);
        buttonPanel.add(volumePanel);

        JLabel textSizeSliderLabel = createLabel("Text Size", iconLibrary.get("textSize.png"), defaultFontBold);
        buttonPanel.add(textSizeSliderLabel);

        JPanel textSizePanel = new JPanel(new GridLayout(1,1));
        textSizePanel.setBorder(smallGapBorder);
        textSizePanel.setOpaque(false);
        textSizeBar = new JProgressBar(-10,20);
        textSizeBar.setValue(scaleValue);
        textSizeBar.setString("Default");
        textSizeBar.setBorder(blackLineBorder);
        textSizeBar.setFont(defaultFontBold);
        textSizeBar.setStringPainted(true);
        textSizePanel.add(textSizeBar);
        buttonPanel.add(textSizePanel);

        // placeholder labels
        for (int i = 0; i < 4; i++) {
            buttonPanel.add(new JLabel(""));
        }
        settingsPanel.add(buttonPanel, BorderLayout.CENTER);

        settingsBackButton = createPrimaryButton("Return", iconLibrary.get("return.png"), new Color(146, 146, 219));
        settingsBackButton.addActionListener(handler);
        settingsPanel.add(settingsBackButton, BorderLayout.SOUTH);

        cardPanel.add(settingsPanel, "S");

        volumeBar.addMouseMotionListener(barDragHandler);
        textSizeBar.addMouseMotionListener(barDragHandler);
        textSizeBar.addMouseListener(barDragHandler);
    }

    // Credits Panel
    // credits to websites and tools used with links
    private void createCreditsPanel() {
        creditsPanel = new ImagePanel(imageLibrary.get("backgroundPattern.png"),  new BorderLayout(10,10), bigGapBorder);

        JPanel titlePanel = createTitlePanel("Credits", new Color(70,45,180));
        creditsPanel.add(titlePanel, BorderLayout.NORTH);

        JPanel textPanel = new JPanel(new GridLayout(1,1));
        textPanel.setOpaque(false);
        JTextArea textArea = new JTextArea(
                """
                Author : Kaung Nyi Naing
                Coded in : Java
                Using : IntelliJ
                
                Images
                Pattern Monster\thttps://pattern.monster/
                Game-icons.net\thttps://game-icons.net/
                
                Music and Sound Effects
                Pixabay\t\thttps://pixabay.com/
                
                Sound Editing
                123APPS\t\thttps://mp3cut.net/change-speed
                """
        );
        textArea.setEditable(false);
        textArea.setFont(smallFontPlain);
        textArea.setBorder(BorderFactory.createCompoundBorder(blackLineBorder, smallGapBorder));
        textArea.setBackground(new Color(100, 10, 150));
        textArea.setForeground(Color.WHITE);
        textPanel.add(textArea);
        creditsPanel.add(textPanel, BorderLayout.CENTER);

        creditsBackButton = createPrimaryButton("Return", iconLibrary.get("return.png"), new Color(146, 146, 219));
        creditsBackButton.addActionListener(handler);
        creditsPanel.add(creditsBackButton, BorderLayout.SOUTH);

        cardPanel.add(creditsPanel, "C");
    }

    private void createAuthPanel() {
        JPanel authPanel = new ImagePanel(
                imageLibrary.get("backgroundPattern.png"),
                new BorderLayout(10,10),
                bigGapBorder
        );

        // Title
        JLabel titleLabel = createLabel("Login", null, largeFontBold);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        authPanel.add(titleLabel, BorderLayout.NORTH);

        // Center form
        JPanel formPanel = createFormPanel();
        authPanel.add(formPanel, BorderLayout.CENTER);

        // Bottom buttons
        JPanel bottomPanel = createAuthButtons();
        authPanel.add(bottomPanel, BorderLayout.SOUTH);

        cardPanel.add(authPanel, "AUTH");
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10,10,10,10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        int y = 0;

        // Username
        gbc.gridx = 0; gbc.gridy = y;
        panel.add(createLabel("Username:", null, defaultFontBold), gbc);

        usernameField = createTextField();
        gbc.gridy = ++y;
        panel.add(usernameField, gbc);

        // Password
        gbc.gridy = ++y;
        panel.add(createLabel("Password:", null, defaultFontBold), gbc);

        passwordField = createPasswordField();
        gbc.gridy = ++y;
        panel.add(passwordField, gbc);

        // Confirm Password (hidden initially)
        gbc.gridy = ++y;
        confirmLabel = createLabel("Confirm Password:", null, defaultFontBold);
        panel.add(confirmLabel, gbc);

        confirmPasswordField = createPasswordField();
        gbc.gridy = ++y;
        panel.add(confirmPasswordField, gbc);

        confirmLabel.setVisible(false);
        confirmPasswordField.setVisible(false);

        return panel;
    }

    private JPanel createAuthButtons() {
        JPanel panel = new JPanel(new GridLayout(2,1,10,10));
        panel.setOpaque(false);

        // Main action button
        authButton = createPrimaryButton("Login", iconLibrary.get("login.png"), new Color(0,200,255));

        // Switch mode button
        switchModeButton = new JButton("Create Account");
        switchModeButton.setFocusPainted(false);
        switchModeButton.setBorder(buttonBorder);

        panel.add(authButton);
        panel.add(switchModeButton);

        // Error panel
        errorPromptPanel = new JPanel(new BorderLayout());
        errorPromptPanel.setBorder(blackLineBorder);
        errorPromptLabel = createLabel("", null, defaultFontBold);
        errorPromptPanel.add(errorPromptLabel, BorderLayout.CENTER);
        errorPromptPanel.setVisible(false);

        panel.add(errorPromptPanel);

        // Listeners
        authButton.addActionListener(handler);
        switchModeButton.addActionListener(handler);

        return panel;
    }

    private JTextField createTextField() {
        JTextField field = new JTextField();
        field.setFont(defaultFontPlain);
        field.setBorder(BorderFactory.createCompoundBorder(blackLineBorder, bigGapBorder));
        return field;
    }

    private JPasswordField createPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setFont(defaultFontPlain);
        field.setBorder(BorderFactory.createCompoundBorder(blackLineBorder, bigGapBorder));
        return field;
    }

    private void toggleMode() {
        isRegisterMode = !isRegisterMode;

        confirmLabel.setVisible(isRegisterMode);
        confirmPasswordField.setVisible(isRegisterMode);

        authButton.setText(isRegisterMode ? "Register" : "Login");
        switchModeButton.setText(isRegisterMode ? "Back to Login" : "Create Account");
    }

    // Game Panel
    // User plays the quizes with questions and four choices
    private void createGamePanel() {
        gamePanel = new ImagePanel(imageLibrary.get("backgroundPattern.png"),  new BorderLayout(10,10), bigGapBorder);

        JPanel menuButtonPanel = new JPanel(new GridBagLayout());
        menuButtonPanel.setOpaque(false);
        //menuButtonPanel.setBackground(new Color(109,155,81));
        int gap = 10;
        gbc.insets = new Insets(gap, gap, gap, gap);

        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Menu Label (spans 5 columns)
        menuLabel = createLabel("Menu", null, largeFontBold);
        menuLabel.setOpaque(true);
        menuLabel.setBackground(new Color(109,155,81));
        menuLabel.setBorder(blackLineBorder);
        menuLabel.setHorizontalAlignment(SwingConstants.LEFT);

        if (timePerQuestions.size() == 0) {
            timerLabel = createLabel("Time: " + 0, iconLibrary.get("alarm.png"), largeFontBold);
        } else {
            timerLabel = createLabel("Time: " + timePerQuestions.get(currentQuizIdx), iconLibrary.get("alarm.png"), largeFontBold);
        }
        timerLabel.setOpaque(true);
        timerLabel.setBackground(new Color(109,155,81));
        timerLabel.setBorder(blackLineBorder);
        timerLabel.setHorizontalAlignment(SwingConstants.LEFT);

        gbc.gridx = 0;
        gbc.gridwidth = 3;
        gbc.weightx = 1.0;
        menuButtonPanel.add(menuLabel, gbc);

        gbc.gridx = 3;
        gbc.gridwidth = 2;
        menuButtonPanel.add(timerLabel, gbc);

        // Buttons
        gbc.gridwidth = 1;
        gbc.weightx = 0;

        menuSettingsButton = createMenuButton(iconLibrary.get("cog.png"));
        gbc.gridx = 5;
        menuButtonPanel.add(menuSettingsButton, gbc);

        muteCheckBox = new JCheckBox(iconLibrary.get("speaker.png"), false);
        muteCheckBox.setSelectedIcon(iconLibrary.get("speakerOff.png"));
        muteCheckBox.setFocusPainted(false);
        muteCheckBox.setBorder(BorderFactory.createCompoundBorder(blackLineBorder, raisedBevelBorder));
        muteCheckBox.setBorderPainted(true);
        muteCheckBox.setForeground(Color.WHITE);
        muteCheckBox.setBackground(new Color(109,155,81));
        gbc.gridx = 6;
        menuButtonPanel.add(muteCheckBox, gbc);

        skipQuizButton = createMenuButton(iconLibrary.get("truce.png"));
        gbc.gridx = 7;
        menuButtonPanel.add(skipQuizButton, gbc);

        gamePanel.add(menuButtonPanel, BorderLayout.NORTH);

        // Question Panel
        JPanel questionLabelPanel = new JPanel(new BorderLayout(10,10));
        questionLabelPanel.setBackground(Color.WHITE);
        questionLabelPanel.setBorder(blackLineBorder);

        questionLabel = new JLabel("", SwingConstants.CENTER);
        questionLabel.setFont(largeFontPlain);
        questionLabel.setBorder(smallGapBorder);

        questionLabelPanel.add(questionLabel, BorderLayout.CENTER);
        gamePanel.add(questionLabelPanel, BorderLayout.CENTER);

        // Answer Buttons Panel
        JPanel answerButtonsPanel = new JPanel(new GridLayout(2,2,10,10));
        answerButtonsPanel.setOpaque(false);
        answerButtonsPanel.setBorder(smallGapBorder);

        Color[] buttonColors = {
                new Color(220, 53, 69),   // Red
                new Color(0, 123, 255),   // Blue
                new Color(40, 167, 69),   // Green
                new Color(255, 193, 7)    // Yellow
        };

        for (int i = 0; i < 4; i++) {
            answerButtons[i] = new JButton("Answer " + (i+1));
            answerButtons[i].setFont(defaultFontBold);
            answerButtons[i].setFocusPainted(false);
            answerButtons[i].setForeground(Color.WHITE);
            answerButtons[i].setBackground(buttonColors[i]);
            answerButtons[i].setBorder(buttonBorder);

            answerButtons[i].addActionListener(new AnswerButtonHandler(i));
            answerButtonsPanel.add(answerButtons[i]);
        }

        gamePanel.add(answerButtonsPanel, BorderLayout.SOUTH);

        menuSettingsButton.addActionListener(handler);
        muteCheckBox.addActionListener(handler);
        skipQuizButton.addActionListener(handler);

        cardPanel.add(gamePanel, "G");
    }

    private void createAnswerCheckPanel() {
        answerCheckPanel = new ImagePanel(imageLibrary.get("backgroundPattern.png"),  new BorderLayout(10,10), bigGapBorder);

        feedbackPanel = createTitlePanel("", null);
        feedbackLabel = createLabel("", null, titleFontBold);
        feedbackPanel.add(feedbackLabel, BorderLayout.CENTER);
        feedbackPanel.setBorder(blackLineBorder);
        answerCheckPanel.add(feedbackPanel, BorderLayout.CENTER);

        cardPanel.add(answerCheckPanel, "A");
    }

    private void createResultPanel() {
        resultPanel = new ImagePanel(imageLibrary.get("backgroundPattern.png"),  new BorderLayout(10,10), bigGapBorder);

        JPanel titlePanel = createTitlePanel("Results!", new Color(0,219,100));
        resultPanel.add(titlePanel, BorderLayout.NORTH);

        restartButton = createPrimaryButton("Restart!", iconLibrary.get("cycle.png"), new Color(0, 146, 219));
        resultPanel.add(restartButton, BorderLayout.SOUTH);

        JPanel scorePanel = new JPanel(new GridLayout(0, 3));
        scorePanel.setOpaque(false);
        JLabel pastQuizLabel = createResultLabel("Quiz Name");
        JLabel pastUsernameLabel = createResultLabel("Username");
        JLabel pastScoreLabel = createResultLabel("Score");
        pastQuizLabels.add(pastQuizLabel);
        pastUsernameLabels.add(pastUsernameLabel);
        pastScoreLabels.add(pastScoreLabel);
        scorePanel.add(pastQuizLabels.getFirst());
        scorePanel.add(pastUsernameLabels.getFirst());
        scorePanel.add(pastScoreLabels.getFirst());

        for (int i = 0; i < maxPastResults; i++) {
            pastQuizLabel = createResultLabel("");
            pastUsernameLabel = createResultLabel("");
            pastScoreLabel = createResultLabel("");
            pastQuizLabels.add(pastQuizLabel);
            pastUsernameLabels.add(pastUsernameLabel);
            pastScoreLabels.add(pastScoreLabel);
            scorePanel.add(pastQuizLabels.get(i+1));
            scorePanel.add(pastUsernameLabels.get(i+1));
            scorePanel.add(pastScoreLabels.get(i+1));
        }
        resultPanel.add(scorePanel, BorderLayout.CENTER);

        restartButton.addActionListener(handler);
        cardPanel.add(resultPanel, "R");
    }

    private void updateResultPanel() {
        pastPlays++;
        pastScores.add(points);
        pastUserNames.add(userName);

        for (int i = 1; i < maxPastResults+1; i++) {
            if (i <= pastPlays) {
                pastQuizLabels.get(i).setText(quizNames.get(pastQuizes.get(i-1)));
                pastUsernameLabels.get(i).setText(pastUserNames.get(i-1));
                pastScoreLabels.get(i).setText(Integer.toString(pastScores.get(i-1)));
            }
        }
        cardLayout.show(cardPanel, "R");
        panelHistory.push("R");
    }

    private void startTimerLabelUpdater() {
        if (timerLabelUpdater != null) {
            timerLabelUpdater.stop();
        }
        timerLabelUpdater = new Timer(1000, e -> {
            secondsRemaining--;
            if (secondsRemaining <= 0) {
                timerLabel.setText("Time: 0");
                timerLabelUpdater.stop();
            }
            else {
                timerLabel.setText("Time: " + secondsRemaining);
                if (secondsRemaining <= 5) {
                    timerLabel.setForeground(Color.RED);
                    timerLabel.setIcon(iconLibrary.get("alarmRed.png"));
                }
                else {
                    timerLabel.setForeground(Color.WHITE);
                    timerLabel.setIcon(iconLibrary.get("alarm.png"));
                }
                if (Objects.equals(panelHistory.peek(), "S")) {
                    cardLayout.show(cardPanel, "S");
                } else {
                    cardLayout.show(cardPanel, "G");
                }
            }
        });
        timerLabelUpdater.start();
    }

    private void timeExpired() {
        musicPlayer.playSound("alarm");
        feedbackLabel.setText("Time's Up!");
        feedbackLabel.setIcon(iconLibrary.get("alarm.png"));
        feedbackPanel.setBackground(Color.BLUE);
        cardLayout.show(cardPanel, "A");

        Timer feedbackTimer = new Timer(700, e -> showNextQuestion());
        feedbackTimer.setRepeats(false);
        feedbackTimer.start();
    }

    private void showNextQuestion() {
        currentQuestionIdx++;
        if (questionPairs == null || currentQuestionIdx >= questionPairs.get(currentQuizIdx).size()) {
            musicPlayer.fadeStopMusic("finish");
            updateResultPanel();
            return;
        }
        if (Objects.equals(panelHistory.peek(), "S")) {
            cardLayout.show(cardPanel, "S");
        } else {
            cardLayout.show(cardPanel, "G");
        }
        loadNextQuestion();

        secondsRemaining = timePerQuestions.get(pastQuizes.getLast());
        timerLabel.setForeground(Color.WHITE);
        timerLabel.setIcon(iconLibrary.get("alarm"));
        timerLabel.setText("Time: " + secondsRemaining);

        gameTimer.setInitialDelay(secondsRemaining * 1000);
        gameTimer.restart();

        startTimerLabelUpdater();
    }

    private void handleAnswer(boolean correct) {
        if (correct) {
            musicPlayer.playSound("correct");
            points += (int) (((float) secondsRemaining / (float) timePerQuestions.get(currentQuizIdx)) * 100.0);
            feedbackLabel.setText("Correct!");
            feedbackLabel.setIcon(iconLibrary.get("check.png"));
            feedbackPanel.setBackground(Color.GREEN);
            cardLayout.show(cardPanel, "A");
        } else {
            musicPlayer.playSound("wrong");
            feedbackLabel.setText("Incorrect!");
            feedbackLabel.setIcon(iconLibrary.get("cross.png"));
            feedbackPanel.setBackground(Color.RED);
            cardLayout.show(cardPanel, "A");
        }

        Timer feedbackTimer = new Timer(700, e -> showNextQuestion());
        feedbackTimer.setRepeats(false);
        feedbackTimer.start();
    }

    private class QuizSelectButtonHandler implements ActionListener {
        private final int index;

        public QuizSelectButtonHandler(int index) { this.index = index; }

        @Override
        public void actionPerformed(ActionEvent event) {
            musicPlayer.playSound("pressed");
            if (event.getSource() == quizSelectButtons.get(index)) {
                pastQuizes.add(index);

                currentQuestionIdx = 0;
                currentQuizIdx = index;
                points = 0;

                cardLayout.show(cardPanel, "G");
                panelHistory.push("G");
                loadNextQuestion();
                startTimerLabelUpdater();

                secondsRemaining = timePerQuestions.get(pastQuizes.getLast());
                timerLabel.setText("Time: " + secondsRemaining);
                gameTimer.setInitialDelay(secondsRemaining * 1000);
                gameTimer.restart();
            }
        }
    }

    private class AnswerButtonHandler implements ActionListener {
        private final int index;

        public AnswerButtonHandler(int index) { this.index = index; }

        @Override
        public void actionPerformed(ActionEvent event) {
            musicPlayer.playSound("pressed");
            if (event.getSource() == answerButtons[index]) {
                gameTimer.stop();
                boolean correct = (index == correctAnswers.get(currentQuizIdx).get(currentQuestionIdx) - 1);
                handleAnswer(correct);
                timerLabelUpdater.stop();
            }
        }
    }

    private class ButtonHandler implements ActionListener {

        @Override
        public void actionPerformed(ActionEvent event) {
            musicPlayer.playSound("pressed");
            if (event.getSource() == startButton) {
                cardLayout.show(cardPanel, "U");
                panelHistory.push("U");
            }
            else if (event.getSource() == settingsButton) {
                cardLayout.show(cardPanel, "S");
                panelHistory.push("S");
            }
            else if (event.getSource() == creditsButton) {
                cardLayout.show(cardPanel, "C");
                panelHistory.push("C");
            }
            else if (event.getSource() == menuSettingsButton) {
                cardLayout.show(cardPanel, "S");
                panelHistory.push("S");
            }
            else if (event.getSource() == quitButton) {
                System.exit(0);
            }
            else if (event.getSource() == settingsBackButton
                    || event.getSource() == creditsBackButton) {
                if (!panelHistory.isEmpty()) {
                    panelHistory.pop();
                    String previousPanel = panelHistory.pop();
                    cardLayout.show(cardPanel, previousPanel);
                    panelHistory.push(previousPanel);
                } else {
                    cardLayout.show(cardPanel, "W");
                    panelHistory.push("W");
                }
            }
            else if (event.getSource() == authButton) {
                handleAuthSubmit();
            }
            else if (event.getSource() == switchModeButton) {
                toggleMode();
            }
            else if (event.getSource() == muteCheckBox) {
                if (muteCheckBox.isSelected()) {
                    lastVolume = volume;
                    volume = 0;
                    musicPlayer.setVolume(volume);
                    volumeBar.setValue(volume);
                }
                else {
                    volume = lastVolume;
                    musicPlayer.setVolume(volume);
                    volumeBar.setValue(volume);
                }
            }
            else if (event.getSource() == skipQuizButton) {
                musicPlayer.fadeStopMusic("giveUp");
                updateResultPanel();
                timerLabelUpdater.stop();
                gameTimer.stop();
            }
            else if (event.getSource() == restartButton) {
                panelHistory.clear();
                cardLayout.show(cardPanel, "W");
                panelHistory.push("W");
                points = 0;
                currentQuestionIdx = 0;
                userName = "John Doe";
                errorPromptPanel.setVisible(false);
                musicPlayer.playBackgroundMusic();
            }
        }
    }

    private class MouseActionListener implements MouseMotionListener, MouseListener {

        @Override
        public void mouseDragged(MouseEvent e) {
            if (e.getSource() == volumeBar) {
                volume = (int) (e.getX() / (float) volumeBar.getWidth() * (volumeBar.getMaximum() - volumeBar.getMinimum()));
                volumeBar.setValue(volume);
                musicPlayer.setVolume(volume);
            }
            if (e.getSource() == textSizeBar) {
                scaleValue = (int) (e.getX() / (float) textSizeBar.getWidth() * (textSizeBar.getMaximum() - textSizeBar.getMinimum())) - 10;
                if (scaleValue < -5) textSizeBar.setString("Small");
                else if (scaleValue == 0) textSizeBar.setString("Default");
                else if (scaleValue < 5) textSizeBar.setString("Medium");
                else if (scaleValue < 15) textSizeBar.setString("Big");
                else textSizeBar.setString("Large");
                textSizeBar.setValue(scaleValue);
            }
        }

        @Override
        public void mouseReleased(MouseEvent e) {
            // Only update when mouse is released from progress bar
            updateComponentSizes();
            cardLayout.show(cardPanel, "S");
            System.out.println(scaleValue);
        }

        @Override
        public void mouseMoved(MouseEvent e) {}

        @Override
        public void mouseClicked(MouseEvent e) {}

        @Override
        public void mousePressed(MouseEvent e) {}

        @Override
        public void mouseEntered(MouseEvent e) {}

        @Override
        public void mouseExited(MouseEvent e) {}
    }

    private void loadNextQuestion() {
        if (questionPairs == null || currentQuestionIdx > questionPairs.get(currentQuizIdx).size()-1) {
            menuLabel.setText("Menu");
            return;
        }
        menuLabel.setText("Question: "+(currentQuestionIdx+1)+"/"+questionPairs.get(currentQuizIdx).size());
        questionLabel.setText((questionPairs.get(currentQuizIdx).get(currentQuestionIdx).get(0)));
        for (int i = 0; i < 4; i++) {
            answerButtons[i].setText(questionPairs.get(currentQuizIdx).get(currentQuestionIdx).get(i+1));
        }
    }

    private Color getQuizButtonColor(int index) {
        int maxButtons = 16;
        float hue = (float) index / maxButtons; // move around color wheel
        float saturation = 0.8f;                // strong color
        float brightness = 0.9f;                // bright
        return Color.getHSBColor(hue, saturation, brightness);
    }

    private void handleAuthSubmit(int method) {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String confirmPassword = new String(confirmPasswordField.getPassword()).trim();

        errorPromptPanel.setVisible(true);

        // ===== LOCAL VALIDATION =====
        if (username.isEmpty()) {
            showError("Please enter a username.");
            return;
        }

        if (password.isEmpty()) {
            showError("Please enter a password.");
            return;
        }

        if (isRegisterMode && !password.equals(confirmPassword)) {
            showError("Passwords do not match.");
            return;
        }

        // ===== BUILD REQUEST =====
        AuthRequest request = new AuthRequest(
                isRegisterMode ? "REGISTER" : "LOGIN",
                username,
                password
        );

        // Optional: show loading state
        authButton.setEnabled(false);
        errorPromptLabel.setText("Connecting...");
        errorPromptPanel.setBackground(Color.GRAY);

        // ===== SEND TO SERVER =====
        client.sendAuthRequest(request, response -> {
            SwingUtilities.invokeLater(() -> {
                authButton.setEnabled(true);

                if (response.isSuccess()) {
                    musicPlayer.playSound("success");

                    errorPromptLabel.setText("Welcome " + username + "!");
                    errorPromptPanel.setBackground(Color.GREEN);

                    Timer timer = new Timer(500, e -> {
                        cardLayout.show(cardPanel, "G");
                        panelHistory.push("G");
                    });
                    timer.setRepeats(false);

                    if (method == 1) {
                        timer.start();
                    }

                } else {
                    musicPlayer.playSound("error");
                    errorPromptLabel.setText(response.getMessage());
                    errorPromptPanel.setBackground(Color.RED);
                }
            });
        });
    }

    private void showError(String message) {
        musicPlayer.playSound("error");
        errorPromptLabel.setText(message);
        errorPromptPanel.setBackground(Color.RED);
    }

}
