package Server;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

public class ServerFrame extends JFrame {

    private JButton nextButton;

    private CardLayout cardLayout;
    private JPanel cardPanel;

    private String username;
    private int currentQuestionIdx;
    private List<Question> questions;

    // ActionListeners
    ButtonHandler handler;
    
    // Panels
    private JPanel welcomePanel;
    private JPanel selectPanel;
    private JPanel waitingPanel;
    private JPanel gamePanel;
    private JPanel resultPanel;

    // Game UI
    private JLabel questionLabel;
    private JProgressBar[] answerBars = new JProgressBar[4];
    private JLabel[] answerOptionsLables = new JLabel[4];
    private JLabel timerLabel;
    private JLabel playerCountLabel;

    public ServerFrame() {
        username = "Player 1";
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        currentQuestionIdx = 0;

        createWelcomePanel();
        createSelectPanel();
        createWaitingPanel();
        createGamePanel();
        createResultPanel();

        add(cardPanel);

        handler = new ButtonHandler();
        nextButton.addActionListener(handler);
        //loadNextQuestion();
        cardLayout.show(cardPanel, "W");
    }
    
    // WELCOME PANEL
    private void createWelcomePanel() {
        welcomePanel = new JPanel(new BorderLayout());

        JLabel title = new JLabel("Kaung's Quiz Game Server", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 36));

        JButton startBtn = new JButton("Start");
        startBtn.addActionListener(e -> cardLayout.show(cardPanel, "Q"));

        welcomePanel.add(title, BorderLayout.CENTER);
        welcomePanel.add(startBtn, BorderLayout.SOUTH);

        cardPanel.add(welcomePanel, "W");
    }
    
    // QUIZ SELECTION PANEL
    private void createSelectPanel() {
        List<String> quizNames = new ArrayList<>();
        List<JButton> quizSelectButtons = new ArrayList<>();
        for (int i = 0; i < Server.numberOfQuizes; i++) {
            quizNames.add(Server.quizzes.get(i).getQuizName());
        }

        selectPanel = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Select Quiz", SwingConstants.CENTER);
        selectPanel.add(title, BorderLayout.NORTH);

        JPanel quizSelectButtonsPanel = new JPanel(new GridLayout(4,4));
        quizSelectButtonsPanel.setBackground(new Color(160,0,160, 128));
        //quizSelectButtonsPanel.setBorder(BorderFactory.createCompoundBorder(blackLineBorder, smallGapBorder));

        for (int i = 0; i < 16; i++) {
            quizSelectButtons.add(new JButton(""));

            if (i < Server.numberOfQuizes) {
                quizSelectButtons.get(i).setVisible(true);
                quizSelectButtons.get(i).setText(quizNames.get(i));
                //quizSelectButtons.get(i).setBackground(getQuizButtonColor(i));
                int finalI = i;
                quizSelectButtons.get(i).addActionListener(e -> {
                    cardLayout.show(cardPanel, "J");
                    parseQuiestionsFromQuiz(finalI);
                    Server.startServer = true;
                    loadNextQuestion();
                });
            }
            else if (i == Server.numberOfQuizes) {
                quizSelectButtons.get(i).setVisible(true);
                quizSelectButtons.get(i).setText("add");
                //quizSelectButtons.get(i).setIcon(iconLibrary.get("plus.png"));
                //quizSelectButtons.get(i).setBackground(getQuizButtonColor(i));
                quizSelectButtons.get(i).addActionListener(e -> {
                    // create more quizzes
                });
            }
            else {
                quizSelectButtons.get(i).setVisible(false);
            }
            quizSelectButtonsPanel.add(quizSelectButtons.get(i));
        }
        selectPanel.add(quizSelectButtonsPanel, BorderLayout.CENTER);

        cardPanel.add(selectPanel, "Q");
    }

    
    // WAITING PANEL
    
    private void createWaitingPanel() {
        waitingPanel = new JPanel(new BorderLayout());

        JLabel waitingLabel = new JLabel("Waiting for players...", SwingConstants.CENTER);
        waitingLabel.setFont(new Font("Arial", Font.BOLD, 28));

        playerCountLabel = new JLabel("Players: 0", SwingConstants.CENTER);

        JButton startGameBtn = new JButton("Start Game");
        startGameBtn.addActionListener(e -> cardLayout.show(cardPanel, "G"));

        waitingPanel.add(waitingLabel, BorderLayout.CENTER);
        waitingPanel.add(playerCountLabel, BorderLayout.NORTH);
        waitingPanel.add(startGameBtn, BorderLayout.SOUTH);

        cardPanel.add(waitingPanel, "J");
    }

    
    // GAME PANEL
    private void createGamePanel() {
        gamePanel = new JPanel(new BorderLayout());

        questionLabel = new JLabel("Question here", SwingConstants.CENTER);
        questionLabel.setFont(new Font("Arial", Font.BOLD, 24));

        timerLabel = new JLabel("Time: 10", SwingConstants.CENTER);

        JPanel answersPanel = new JPanel(new GridLayout(4, 2, 10, 10));

        for (int i = 0; i < 4; i++) {
            answerOptionsLables[i] = new JLabel("Option " + (i + 1));
            answerOptionsLables[i].setFont(new Font("Arial", Font.BOLD, 24));
            answersPanel.add(answerOptionsLables[i]);

            answerBars[i] = new JProgressBar(0, 100);
            answerBars[i].setStringPainted(true);
            answerBars[i].setString("Option " + (i + 1));
            answersPanel.add(answerBars[i]);
        }

        nextButton = new JButton("Go to results");
        nextButton.addActionListener(e -> cardLayout.show(cardPanel, "R"));

        gamePanel.add(questionLabel, BorderLayout.NORTH);
        gamePanel.add(answersPanel, BorderLayout.CENTER);
        gamePanel.add(timerLabel, BorderLayout.WEST);
        gamePanel.add(nextButton, BorderLayout.SOUTH);

        cardPanel.add(gamePanel, "G");
    }

    
    // RESULT PANEL
    
    private void createResultPanel() {
        resultPanel = new JPanel(new BorderLayout());

        JLabel resultTitle = new JLabel("Leaderboard", SwingConstants.CENTER);
        resultTitle.setFont(new Font("Arial", Font.BOLD, 28));

        JTextArea leaderboardArea = new JTextArea();
        leaderboardArea.setEditable(false);

        JButton nextButton = new JButton("Next Question");
        nextButton.addActionListener(e -> cardLayout.show(cardPanel, "G"));

        resultPanel.add(resultTitle, BorderLayout.NORTH);
        resultPanel.add(new JScrollPane(leaderboardArea), BorderLayout.CENTER);
        resultPanel.add(nextButton, BorderLayout.SOUTH);

        cardPanel.add(resultPanel, "R");
    }

    
    // UPDATE METHODS (IMPORTANT)
    

    public void updateAnswerBars(Question q) {
        for (int i = 0; i < 4; i++) {
            // get live update of people's answers
            answerBars[i].setValue(0);
        }
    }

    public void updateTimer(int timeLeft) {
        timerLabel.setText("Time: " + timeLeft);
    }

    public void updatePlayerCount(int count) {
        playerCountLabel.setText("Players: " + count);
    }

    public void updateAnswerDistribution(int[] counts) {
        int total = 0;
        for (int c : counts) total += c;

        for (int i = 0; i < counts.length; i++) {
            int percent = (total == 0) ? 0 : (counts[i] * 100 / total);
            answerBars[i].setValue(percent);
        }
    }

    private void createResultsPanel() {
        JPanel resultsPanel = new JPanel();
        resultsPanel.add(new JLabel("Results Screen: " + username));
        cardPanel.add(resultsPanel, "R");
    }

    private class ButtonHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (e.getSource() == nextButton) {
                cardLayout.show(cardPanel, "R"); // show results
            }
        }
    }

    private void parseQuiestionsFromQuiz(int index) {
        Server.currentQuizIdx = index;
        Quiz currentQuiz =  Server.quizzes.get(index);
        questions =  currentQuiz.getQuestions();
    }

    private void loadNextQuestion() {
        if (questions == null || currentQuestionIdx >= questions.size()) {
            createResultsPanel();
            cardLayout.show(cardPanel, "R"); // show results
            return;
        }
        questionLabel.setText(questions.get(currentQuestionIdx).getQuestion());
        for (int i = 0; i < 4; i++) {
            answerOptionsLables[i].setText(questions.get(currentQuestionIdx).getOptions().get(i));
        }
    }

    public boolean validateAnswers(Question q, String answer) {
        if (answer != null && Integer.parseInt(answer) - 1 == q.getCorrectIndex()) {
            JOptionPane.showMessageDialog(null, "Correct!");

            // go to the next question
            currentQuestionIdx++;
            loadNextQuestion();
            return true;
        } else {
            JOptionPane.showMessageDialog(null, "that was incorrect.");

            // go to the next question
            currentQuestionIdx++;
            loadNextQuestion();
            return false;
        }
    }

}

