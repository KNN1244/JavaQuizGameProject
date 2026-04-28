package Server;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

public class ServerGameSession {
    private final ServerFrame frame;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    private Quiz selectedQuiz;
    private int selectedQuizIndex = -1;

    private boolean gameStarted;
    private boolean gameOver;
    private boolean countdownActive;
    private int countdownValue;
    private int currentQuestionIndex = -1;

    private final int[] answerCounts = new int[4];
    private final Map<String, PlayerState> players = new LinkedHashMap<>();

    private ScheduledFuture<?> questionTimerTask;
    private ScheduledFuture<?> preGameCountdownTask;
    private ScheduledFuture<?> delayedAdvanceTask;

    private long questionEndMillis;

    public ServerGameSession(ServerFrame frame) {
        this.frame = frame;
    }

    public synchronized void selectQuiz(int quizIndex, Quiz baseQuiz) {
        selectedQuizIndex = quizIndex;
        selectedQuiz = baseQuiz.copy();
        selectedQuiz.shuffleQuestions();
        selectedQuiz.shuffleAnswers();

        gameStarted = false;
        gameOver = false;
        countdownActive = false;
        countdownValue = 0;
        currentQuestionIndex = -1;

        Arrays.fill(answerCounts, 0);
        cancelAllScheduledTasks();

        for (PlayerState player : players.values()) {
            player.score = 0;
            player.correctCount = 0;
            player.answeredThisQuestion = false;
        }

        frame.setWaitingMessage(
                "Selected quiz: " + selectedQuiz.getQuizName()
                        + "<br>Clients can now log in and wait here.<br>Press Start when ready."
        );
        frame.setStartButtonEnabled(true);
        frame.showWaitingMode();
        frame.updateAnswerDistribution(answerCounts);
    }

    public synchronized void registerPlayer(String username) {
        PlayerState player = players.get(username);
        if (player == null) {
            player = new PlayerState();
            players.put(username, player);
        }

        if (!gameStarted) {
            player.score = 0;
            player.correctCount = 0;
            player.answeredThisQuestion = false;
        }
    }

    public synchronized void removePlayer(String username) {
        if (username == null) {
            return;
        }

        players.remove(username);

        if (gameStarted && !gameOver && currentQuestionIndex >= 0 && allPlayersAnswered()) {
            finishCurrentQuestion();
        }
    }

    public synchronized boolean hasQuizSelected() {
        return selectedQuiz != null;
    }

    public synchronized int getSelectedQuizIndex() {
        return selectedQuizIndex;
    }

    public synchronized String getCurrentQuizName() {
        return selectedQuiz != null ? selectedQuiz.getQuizName() : "Unknown Quiz";
    }

    public synchronized String getStatusFor(String username) {
        PlayerState player = players.get(username);
        if (player == null) {
            return "ERROR|Please log in first.";
        }

        if (selectedQuiz == null) {
            return "WAITING|Waiting for host to choose a quiz.";
        }

        if (countdownActive) {
            return "COUNTDOWN|" + countdownValue;
        }

        if (!gameStarted && !gameOver) {
            return "WAITING|Quiz selected: " + selectedQuiz.getQuizName() + ". Waiting for host to start the game.";
        }

        if (gameOver) {
            return buildGameResult(username);
        }

        if (currentQuestionIndex < 0 || currentQuestionIndex >= selectedQuiz.getQuestions().size()) {
            return buildGameResult(username);
        }

        return buildQuestionMessage();
    }

    public synchronized String submitAnswer(String username, int answerIndex) {
        PlayerState player = players.get(username);
        if (player == null) {
            return "ERROR|Please log in first.";
        }

        if (!gameStarted || selectedQuiz == null) {
            return gameOver ? buildGameResult(username) : "ERROR|No active game.";
        }

        if (gameOver) {
            return buildGameResult(username);
        }

        if (currentQuestionIndex < 0 || currentQuestionIndex >= selectedQuiz.getQuestions().size()) {
            return buildGameResult(username);
        }

        if (player.answeredThisQuestion) {
            return "ERROR|You already answered this question.";
        }

        if (answerIndex < 0 || answerIndex >= answerCounts.length) {
            return "ERROR|Answer index is out of range.";
        }

        Question question = selectedQuiz.getQuestions().get(currentQuestionIndex);
        boolean correct = answerIndex == question.getCorrectIndex();

        player.answeredThisQuestion = true;
        answerCounts[answerIndex]++;
        frame.updateAnswerDistribution(answerCounts);

        if (correct) {
            player.score += 100;
            player.correctCount++;
        }

        String response = "ANSWER_RESULT|"
                + correct
                + "|" + (correct ? "Correct!" : "Incorrect!")
                + "|" + question.getCorrectIndex()
                + "|" + answerIndex;

        if (allPlayersAnswered()) {
            finishCurrentQuestion();
        }

        return response;
    }

    public synchronized void startGame() {
        if (selectedQuiz == null || selectedQuiz.getQuestions().isEmpty()) {
            frame.appendLog("Cannot start game: no quiz selected.");
            return;
        }

        gameStarted = false;
        gameOver = false;
        countdownActive = true;
        countdownValue = 3;
        currentQuestionIndex = 0;

        cancelAllScheduledTasks();

        for (PlayerState player : players.values()) {
            player.score = 0;
            player.correctCount = 0;
            player.answeredThisQuestion = false;
        }

        frame.showWaitingMode();
        frame.setWaitingMessage(
                "Game starting in...<br><span style='font-size:32px;'>" + countdownValue + "</span>"
        );

        preGameCountdownTask = scheduler.scheduleAtFixedRate(() -> {
            synchronized (ServerGameSession.this) {
                countdownValue--;

                if (countdownValue > 0) {
                    frame.setWaitingMessage(
                            "Game starting in...<br><span style='font-size:32px;'>" + countdownValue + "</span>"
                    );
                } else {
                    cancelPreGameCountdown();
                    countdownActive = false;
                    gameStarted = true;
                    startCurrentQuestion();
                }
            }
        }, 1, 1, TimeUnit.SECONDS);
    }

    public synchronized void skipQuestion() {
        if (!gameStarted || gameOver || selectedQuiz == null) {
            return;
        }

        finishCurrentQuestion();
    }

    public synchronized int getPlayerScore(String username) {
        PlayerState player = players.get(username);
        return player == null ? 0 : player.score;
    }

    public synchronized void resetToWelcome() {
        cancelAllScheduledTasks();

        selectedQuiz = null;
        selectedQuizIndex = -1;
        gameStarted = false;
        gameOver = false;
        countdownActive = false;
        countdownValue = 0;
        currentQuestionIndex = -1;

        Arrays.fill(answerCounts, 0);
        players.clear();

        frame.setStartButtonEnabled(false);
        frame.updateAnswerDistribution(answerCounts);
        frame.setWelcomeMessage(
                "<html><div style='text-align:center;'>Welcome to Kaung's Quiz Game Server.<br>"
                        + "Press Next to select a quiz.</div></html>"
        );
        frame.showWelcomeMode();
    }

    private synchronized void startCurrentQuestion() {
        if (selectedQuiz == null || currentQuestionIndex < 0 || currentQuestionIndex >= selectedQuiz.getQuestions().size()) {
            finishGame();
            return;
        }

        Arrays.fill(answerCounts, 0);

        for (PlayerState player : players.values()) {
            player.answeredThisQuestion = false;
        }

        Question question = selectedQuiz.getQuestions().get(currentQuestionIndex);

        frame.showGameMode();
        frame.setQuestion(question, currentQuestionIndex + 1, selectedQuiz.getQuestions().size());
        frame.updateAnswerDistribution(answerCounts);
        frame.resetAnswerBarColors();

        cancelQuestionTimer();
        questionEndMillis = System.currentTimeMillis() + question.getTime() * 1000L;
        frame.updateTimer(question.getTime());

        questionTimerTask = scheduler.scheduleAtFixedRate(this::tickTimer, 1, 1, TimeUnit.SECONDS);
    }

    private synchronized void tickTimer() {
        if (!gameStarted || gameOver) {
            cancelQuestionTimer();
            return;
        }

        int secondsLeft = getSecondsLeft();
        frame.updateTimer(secondsLeft);

        if (secondsLeft <= 0) {
            finishCurrentQuestion();
        }
    }

    private synchronized int getSecondsLeft() {
        long millisLeft = questionEndMillis - System.currentTimeMillis();
        return Math.max(0, (int) Math.ceil(millisLeft / 1000.0));
    }

    private synchronized boolean allPlayersAnswered() {
        if (players.isEmpty()) {
            return false;
        }

        for (PlayerState player : players.values()) {
            if (!player.answeredThisQuestion) {
                return false;
            }
        }

        return true;
    }

    private synchronized void finishCurrentQuestion() {
        if (!gameStarted || gameOver || selectedQuiz == null) {
            return;
        }

        cancelQuestionTimer();

        Question question = selectedQuiz.getQuestions().get(currentQuestionIndex);
        frame.showCorrectAnswerBars(question.getCorrectIndex());

        if (delayedAdvanceTask != null && !delayedAdvanceTask.isDone()) {
            return;
        }

        delayedAdvanceTask = scheduler.schedule(() -> {
            synchronized (ServerGameSession.this) {
                delayedAdvanceTask = null;
                currentQuestionIndex++;

                if (currentQuestionIndex >= selectedQuiz.getQuestions().size()) {
                    finishGame();
                } else {
                    startCurrentQuestion();
                }
            }
        }, 1, TimeUnit.SECONDS);
    }

    private synchronized void finishGame() {
        cancelAllScheduledTasks();

        gameStarted = false;
        gameOver = true;
        countdownActive = false;
        countdownValue = 0;

        for (Map.Entry<String, PlayerState> entry : players.entrySet()) {
            Server.updateHighScore(entry.getKey(), entry.getValue().score);
        }

        frame.showResultsMode();
        frame.setResultsText(Server.buildLeaderboardText());
        frame.setStartButtonEnabled(false);
    }

    private synchronized String buildQuestionMessage() {
        Question question = selectedQuiz.getQuestions().get(currentQuestionIndex);
        StringBuilder message = new StringBuilder();
        message.append("QUESTION")
                .append("|").append(currentQuestionIndex + 1)
                .append("|").append(getSecondsLeft())
                .append("|").append(question.getQuestion());

        for (String option : question.getOptions()) {
            message.append("|").append(option);
        }

        return message.toString();
    }

    private synchronized String buildGameResult(String username) {
        PlayerState player = players.get(username);
        int score = player == null ? 0 : player.score;
        int correctCount = player == null ? 0 : player.correctCount;
        int totalQuestions = selectedQuiz == null ? 0 : selectedQuiz.getQuestions().size();

        StringBuilder message = new StringBuilder();
        message.append("GAME_RESULT")
                .append("|").append(username)
                .append("|").append(score)
                .append("|").append(correctCount)
                .append("|").append(totalQuestions);

        for (Map.Entry<String, PlayerState> entry : players.entrySet()) {
            PlayerState current = entry.getValue();
            message.append("|")
                    .append(entry.getKey())
                    .append(":")
                    .append(current.score)
                    .append(":")
                    .append(current.correctCount);
        }

        return message.toString();
    }

    private synchronized void cancelQuestionTimer() {
        if (questionTimerTask != null) {
            questionTimerTask.cancel(false);
            questionTimerTask = null;
        }
    }

    private synchronized void cancelPreGameCountdown() {
        if (preGameCountdownTask != null) {
            preGameCountdownTask.cancel(false);
            preGameCountdownTask = null;
        }
    }

    private synchronized void cancelDelayedAdvance() {
        if (delayedAdvanceTask != null) {
            delayedAdvanceTask.cancel(false);
            delayedAdvanceTask = null;
        }
    }

    private synchronized void cancelAllScheduledTasks() {
        cancelQuestionTimer();
        cancelPreGameCountdown();
        cancelDelayedAdvance();
    }

    private static class PlayerState {
        private int score;
        private int correctCount;
        private boolean answeredThisQuestion;
    }
}
