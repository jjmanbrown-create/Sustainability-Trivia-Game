package triviagame;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

public class GameResult {

    @FunctionalInterface
    public interface StartGameCallback {
        void onStart(String playerName, DifficultyLevel difficulty);
    }

    private static final double SQUARE_SIZE = 85;

    private final String playerName;
    private final String gameMode;
    private final DifficultyLevel difficulty;
    private final int correctAnswers;
    private final String playedAt;

    private final StartGameCallback onStartGame;
    private final Runnable onPlayAgain;
    private final Runnable onMainMenu;
    private final Runnable onViewLeaderboard;

    private String enteredName = "";

    // Constructor for pre-game setup (name box + Easy/Medium/Hard squares)
    public GameResult(String gameMode, StartGameCallback onStartGame) {
        this.gameMode = gameMode;
        this.onStartGame = onStartGame;
        this.playerName = "";
        this.difficulty = null;
        this.correctAnswers = 0;
        this.playedAt = "";
        this.onPlayAgain = null;
        this.onMainMenu = null;
        this.onViewLeaderboard = null;
    }

    // Constructor for completed match record + post-game actions
    public GameResult(
            String playerName,
            String gameMode,
            DifficultyLevel difficulty,
            int correctAnswers,
            String playedAt
    ) {
        this.playerName = playerName;
        this.gameMode = gameMode;
        this.difficulty = difficulty;
        this.correctAnswers = correctAnswers;
        this.playedAt = playedAt;
        this.onStartGame = null;
        this.onPlayAgain = null;
        this.onMainMenu = null;
        this.onViewLeaderboard = null;
    }

    public GameResult(
            GameResult completedResult,
            Runnable onPlayAgain,
            Runnable onMainMenu,
            Runnable onViewLeaderboard
    ) {
        this.playerName = completedResult.playerName;
        this.gameMode = completedResult.gameMode;
        this.difficulty = completedResult.difficulty;
        this.correctAnswers = completedResult.correctAnswers;
        this.playedAt = completedResult.playedAt;
        this.onStartGame = null;
        this.onPlayAgain = onPlayAgain;
        this.onMainMenu = onMainMenu;
        this.onViewLeaderboard = onViewLeaderboard;
    }

    public void showSetup(Stage stage) {
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(24));
        root.setBackground(new Background(
                new BackgroundFill(Color.PURPLE, CornerRadii.EMPTY, Insets.EMPTY)
        ));

        Rectangle nameBox = new Rectangle(260, 44);
        nameBox.setFill(Color.WHITE);
        nameBox.setStroke(Color.BLACK);
        nameBox.setStrokeWidth(2);

        TextField nameField = new TextField();
        nameField.setPromptText("Name");
        nameField.setMaxWidth(240);
        nameField.textProperty().addListener((obs, oldVal, newVal) ->
                this.enteredName = newVal.trim()
        );

        StackPane nameBoxContainer = new StackPane(nameBox, nameField);
        nameBoxContainer.setAlignment(Pos.CENTER);

        Label statusLabel = new Label("Enter your name and choose a difficulty");
        statusLabel.setTextFill(Color.WHITE);

        Button easySquare = createDifficultySquare("Easy", DifficultyLevel.EASY, statusLabel, stage);
        Button mediumSquare = createDifficultySquare("Medium", DifficultyLevel.MEDIUM, statusLabel, stage);
        Button hardSquare = createDifficultySquare("Hard", DifficultyLevel.HARD, statusLabel, stage);

        HBox difficultySquares = new HBox(16);
        difficultySquares.setAlignment(Pos.CENTER);
        difficultySquares.getChildren().addAll(easySquare, mediumSquare, hardSquare);

        root.getChildren().addAll(nameBoxContainer, difficultySquares, statusLabel);

        Scene scene = new Scene(root, 460, 340);
        stage.setTitle(gameMode + " - Setup");
        stage.setScene(scene);
        stage.show();
    }

    public void showCompletedResult(Stage stage) {
        VBox root = new VBox(14);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(24));
        root.setBackground(new Background(
                new BackgroundFill(Color.PURPLE, CornerRadii.EMPTY, Insets.EMPTY)
        ));

        Label summary = new Label(
                "Player: " + playerName + "\n" +
                "Mode: " + gameMode + "\n" +
                "Difficulty: " + difficulty + "\n" +
                "Correct Answers (Score): " + correctAnswers + "\n" +
                "Date/Time: " + playedAt
        );
        summary.setTextFill(Color.WHITE);

        Button playAgainBtn = new Button("Play Again");
        playAgainBtn.setOnAction(e -> {
            if (onPlayAgain != null) onPlayAgain.run();
        });

        Button mainMenuBtn = new Button("Return to Main Menu");
        mainMenuBtn.setOnAction(e -> {
            if (onMainMenu != null) onMainMenu.run();
        });

        Button leaderboardBtn = new Button("View Leaderboard");
        leaderboardBtn.setOnAction(e -> {
            if (onViewLeaderboard != null) onViewLeaderboard.run();
        });

        HBox actions = new HBox(12, playAgainBtn, mainMenuBtn, leaderboardBtn);
        actions.setAlignment(Pos.CENTER);

        root.getChildren().addAll(summary, actions);
        stage.setTitle("Game Results");
        stage.setScene(new Scene(root, 480, 320));
        stage.show();
    }

    private Button createDifficultySquare(
            String labelText,
            DifficultyLevel level,
            Label statusLabel,
            Stage stage
    ) {
        Button squareBtn = new Button(labelText);
        squareBtn.setMinSize(SQUARE_SIZE, SQUARE_SIZE);
        squareBtn.setPrefSize(SQUARE_SIZE, SQUARE_SIZE);
        squareBtn.setMaxSize(SQUARE_SIZE, SQUARE_SIZE);

        squareBtn.setOnAction(e -> {
            this.enteredName = this.enteredName.trim();
            if (this.enteredName.isEmpty()) {
                statusLabel.setText("Please type your name first.");
                return;
            }
            if (onStartGame != null) {
                onStartGame.onStart(this.enteredName, level);
            }
        });

        return squareBtn;
    }

    public String getPlayerName() { return playerName; }
    public String getGameMode() { return gameMode; }
    public DifficultyLevel getDifficulty() { return difficulty; }
    public int getCorrectAnswers() { return correctAnswers; }
    public String getPlayedAt() { return playedAt; }
}
