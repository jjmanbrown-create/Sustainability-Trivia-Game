package triviagame;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class main extends Application {

    private static final double SCENE_WIDTH = 500;
    private static final double SCENE_HEIGHT = 500;
    private static final double BUTTON_SIZE = 72;

    @Override
    public void start(Stage stage) {
        showMainMenu(stage);
    }

    public void showMainMenu(Stage stage) {
        StackPane root = new StackPane();

        // Classpath asset works whether launched from Eclipse or another directory.
        Image img = new Image(getClass().getResource(
                "/game1/assets/project.png").toExternalForm());
        ImageView bgView = new ImageView(img);
        bgView.setPreserveRatio(false);
        bgView.setSmooth(true);

        Button singlePlayerBtn = createSquareButton("Single\nPlayer", () ->
                openGameResultSetup(stage, "Single Player")
        );

        Button timeBasedBtn = createSquareButton("Time\nBased", () ->
                openGameResultSetup(stage, "Time-Based")
        );

        HBox modeButtons = new HBox(14);
        modeButtons.setAlignment(Pos.CENTER);
        modeButtons.getChildren().addAll(singlePlayerBtn, timeBasedBtn);

        Button leaderboardBtn = new Button("Leaderboard");
        leaderboardBtn.setOnAction(e -> openLeaderboardWindow(stage));

        Label titleLabel = new Label("Sustainability Trivia Game");
        titleLabel.setTextFill(Color.WHITE);
        titleLabel.setStyle("-fx-font-size: 23px; -fx-font-weight: bold; "
                + "-fx-background-color: rgba(42, 15, 64, 0.84); -fx-padding: 8 14;");

        Label introLabel = new Label(
            "Collect coins, answer campus sustainability questions, and test your knowledge!");
        introLabel.setTextFill(Color.WHITE);
        introLabel.setWrapText(true);
        introLabel.setMaxWidth(410);
        introLabel.setStyle("-fx-font-size: 13px; "
                + "-fx-background-color: rgba(42, 15, 64, 0.84); -fx-padding: 9 12;");

        VBox centerLayout = new VBox(14);
        centerLayout.setAlignment(Pos.CENTER);
        centerLayout.getChildren().addAll(titleLabel, introLabel, modeButtons, leaderboardBtn);

        root.getChildren().addAll(bgView, centerLayout);

        Scene scene = new Scene(root, SCENE_WIDTH, SCENE_HEIGHT);
        bgView.fitWidthProperty().bind(scene.widthProperty());
        bgView.fitHeightProperty().bind(scene.heightProperty());

        stage.setTitle("Sustainability Trivia Game");
        stage.setScene(scene);
        stage.show();
    }

    private Button createSquareButton(String text, Runnable onAction) {
        Button button = new Button(text);
        button.setMinSize(BUTTON_SIZE, BUTTON_SIZE);
        button.setPrefSize(BUTTON_SIZE, BUTTON_SIZE);
        button.setMaxSize(BUTTON_SIZE, BUTTON_SIZE);
        button.setOnAction(e -> onAction.run());
        return button;
    }

    private void openGameResultSetup(Stage stage, String selectedMode) {
        GameResult setupScreen = new GameResult(selectedMode, (playerName, difficulty) ->
                launchGameplayMode(stage, selectedMode, playerName, difficulty)
        );
        setupScreen.showSetup(stage);
    }

    private void launchGameplayMode(Stage stage, String mode, String playerName, DifficultyLevel difficulty) {
        TriviaGame gameRef;
        if ("Single Player".equals(mode)) {
            SinglePlayerGame spGame = new SinglePlayerGame();
            spGame.setDifficulty(difficulty);
            gameRef = spGame;
        } else {
            TimeBasedGame tbGame = new TimeBasedGame();
            tbGame.setDifficulty(difficulty);
            gameRef = tbGame;
        }

        Stage gameStage = new Stage();
        gameRef.setPlayerName(playerName);
        gameRef.openGame(gameStage);

        gameStage.setOnHidden(ev -> {
            // The player clicked X early: return to menu, do not save an unfinished score.
            if (!gameRef.isCompletedNormally()) {
                showMainMenu(stage);
                return;
            }

            String timestamp = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            GameResult completed = new GameResult(
                    playerName,
                    gameRef.getModeName(),
                    difficulty,
                    gameRef.getCorrectAnswers(),
                    timestamp
            );
            try {
                Leaderboard.addResult(completed);
            } catch (IllegalStateException error) {
                Alert warning = new Alert(Alert.AlertType.ERROR);
                warning.setTitle("Leaderboard Save Failed");
                warning.setHeaderText("Your score could not be saved");
                warning.setContentText(error.getMessage());
                warning.showAndWait();
            }

            GameResult postGameView = new GameResult(
                    completed,
                    () -> launchGameplayMode(stage, mode, playerName, difficulty),
                    () -> showMainMenu(stage),
                    () -> openLeaderboardWindow(stage)
            );
            postGameView.showCompletedResult(stage);
            stage.show();
        });
    }

    private void openLeaderboardWindow(Stage ownerStage) {
        Stage leaderboardStage = new Stage();
        leaderboardStage.initOwner(ownerStage);
        leaderboardStage.setTitle("Leaderboard");

        Label titleLabel = new Label("Select Leaderboard Mode");
        TextArea resultsArea = new TextArea();
        resultsArea.setEditable(false);
        resultsArea.setPrefHeight(220);

        Button singlePlayerLeaderboardBtn = new Button("Single Player");
        singlePlayerLeaderboardBtn.setOnAction(e ->
                resultsArea.setText(formatResults("Single Player", Leaderboard.getResultsByMode("Single Player")))
        );

        Button timeBasedLeaderboardBtn = new Button("Time Based");
        timeBasedLeaderboardBtn.setOnAction(e ->
                resultsArea.setText(formatResults("Time-Based", Leaderboard.getResultsByMode("Time-Based")))
        );

        Button clearLeaderboardBtn = new Button("Clear Leaderboard");
        clearLeaderboardBtn.setOnAction(e -> {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Permanently delete all saved leaderboard scores?",
                    ButtonType.YES, ButtonType.NO);
            confirm.setTitle("Confirm Clear Leaderboard");
            confirm.setHeaderText("This cannot be undone");
            if (confirm.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
                return;
            }
            try {
                Leaderboard.clearLeaderboard();
                resultsArea.setText("Leaderboard cleared.");
            } catch (IllegalStateException error) {
                Alert warning = new Alert(Alert.AlertType.ERROR);
                warning.setTitle("Clear Failed");
                warning.setContentText(error.getMessage());
                warning.showAndWait();
            }
        });

        HBox modeSelector = new HBox(16);
        modeSelector.setAlignment(Pos.CENTER);
        modeSelector.getChildren().addAll(singlePlayerLeaderboardBtn, timeBasedLeaderboardBtn);

        VBox layout = new VBox(12, titleLabel, modeSelector, resultsArea, clearLeaderboardBtn);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(16));

        Scene leaderboardScene = new Scene(layout, 480, 380);
        leaderboardStage.setScene(leaderboardScene);
        leaderboardStage.show();
    }

    private String formatResults(String modeLabel, List<GameResult> entries) {
        if (entries.isEmpty()) {
            return "No saved results for " + modeLabel + " yet.";
        }
        StringBuilder sb = new StringBuilder("=== " + modeLabel + " Leaderboard ===\n\n");
        for (int i = 0; i < entries.size(); i++) {
            GameResult r = entries.get(i);
            sb.append((i + 1)).append(". ")
              .append(r.getPlayerName())
              .append(" | Difficulty: ").append(r.getDifficulty())
              .append(" | Correct: ").append(r.getCorrectAnswers())
              .append(" | Date: ").append(r.getPlayedAt())
              .append("\n");
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        Application.launch(main.class, args);
    }
}