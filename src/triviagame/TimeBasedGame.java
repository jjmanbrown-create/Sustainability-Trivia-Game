package triviagame;

// JavaFX application and window components

import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;

// Images and visual elements
import javafx.scene.image.ImageView;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;

// Animation, keyboard, and alerts
import javafx.animation.AnimationTimer;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.KeyCode;
import javafx.scene.control.Alert;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Alert.AlertType;

// Java utility classes
import java.util.Random;
import java.util.ArrayList;
import java.util.Collections;
import javafx.application.Platform;


public class TimeBasedGame extends TriviaGame {
    private ArrayList<Question> questionPool;
    private int correctAnswers = 0;
    private int questionsAttempted = 0;
    private boolean triviaOpen = false;

    // Eduvie can read this value when recording the final leaderboard result.
    @Override
    public int getCorrectAnswers() { return correctAnswers; }
    @Override
    public String getModeName() { return "Time-Based"; }


    // GAME SETTINGS
    private DifficultyLevel difficulty = DifficultyLevel.EASY;
    private boolean difficultyProvidedByMenu = false;

    // Main.java can select the difficulty before start(stage).
    public void setDifficulty(DifficultyLevel level) {
        if (level == null) {
            throw new IllegalArgumentException("Difficulty cannot be null");
        }
        difficulty = level;
        difficultyProvidedByMenu = true;
    }

    public DifficultyLevel getDifficulty() {
        return difficulty;
    }


    private int timeRemaining;
    private int startingTime;
    private int respawnCooldown = 0;

    // Tracks time between animation frames
    private long lastFrameTime = -1L;

    // PLAYER MOVEMENT VARIABLES
    private double playerX = 0;
    private double playerY = 0;

    private double nextPlayerX = 0;
    private double nextPlayerY = 0;

    private boolean gameEnded = false;

    private final Random rand = new Random();


    @Override
    public void start(Stage ps) {
        openGame(ps);
    }

    // START THE GAME
    @Override
    public void openGame(Stage ps) {

        resetCompletion();
        correctAnswers = 0;
        questionsAttempted = 0;
        triviaOpen = false;
        respawnCooldown = 0;
        lastFrameTime = -1L;
        playerX = 0;
        playerY = 0;
        nextPlayerX = 0;
        nextPlayerY = 0;
        gameEnded = false;

        // When run on its own, ask once. Main.java can use setDifficulty()
        // so the player is not asked twice.
        if (!difficultyProvidedByMenu) {
            ChoiceDialog<DifficultyLevel> picker = new ChoiceDialog<>(
                    difficulty, DifficultyLevel.values());
            picker.setTitle("Choose Difficulty");
            picker.setHeaderText("Select your difficulty before playing");
            picker.setContentText("Difficulty:");
            difficulty = picker.showAndWait().orElse(difficulty);
        }


        // Load questions from questions.txt before starting gameplay.
        // Missing or malformed data is reported as a user-friendly error.
        try {
            questionPool = QuestionBank.createQuestions();
        } catch (IllegalStateException error) {
            Alert alert = new Alert(AlertType.ERROR);
            alert.setTitle("Question File Error");
            alert.setHeaderText("Cannot start the game");
            alert.setContentText(error.getMessage());
            alert.showAndWait();
            ps.close();
            return;
        }

        // Load the background image
        javafx.scene.image.Image campus = new javafx.scene.image.Image(
                getClass().getResource(
                    "/game1/assets/Colorful University Campus Map.png").toExternalForm());
        javafx.scene.image.Image coinImage = new javafx.scene.image.Image(
                getClass().getResource(
                    "/game1/assets/CoinPixel.png").toExternalForm());


        // SET UP BACKGROUND
        ImageView campusView = new ImageView(campus);

        campusView.setFitWidth(800);
        campusView.setFitHeight(600);

        Pane pane = new Pane(campusView);


        // CREATE PLAYER USING PLAYER CLASS
        Player playerCharacter = new Player(getPlayerName());

        ImageView playerView = playerCharacter.getView();

        playerView.setFitWidth(50);
        playerView.setFitHeight(50);
        playerView.setPreserveRatio(true);

        playerView.setLayoutX(370);
        playerView.setLayoutY(270);


        // CREATE ENEMIES — more traffic as difficulty increases.
        // Every enemy has a view, hitbox, direction and cooldown at the same index.
        int enemyCount;
        switch (difficulty) {
            case MEDIUM: enemyCount = 2; break;
            case HARD:   enemyCount = 3; break;
            case EASY:
            default:     enemyCount = 1; break;
        }

        ImageView[] enemyViews = new ImageView[enemyCount];
        double[][] enemyStarts = {
            {200, 200}, {400, 200}, {600, 200}
        };

        for (int i = 0; i < enemyViews.length; i++) {
            Enemy enemy = new Enemy();
            enemyViews[i] = enemy.getView();
            enemyViews[i].setFitWidth(60);
            enemyViews[i].setFitHeight(60);
            enemyViews[i].setPreserveRatio(true);
            enemyViews[i].setLayoutX(enemyStarts[i][0]);
            enemyViews[i].setLayoutY(enemyStarts[i][1]);
        }


        // SET UP MAZE WALLS
        Rectangle[] mazeWalls = {

            // Outer border
            new Rectangle(40, 35, 720, 25),
            new Rectangle(40, 540, 720, 25),
            new Rectangle(40, 35, 25, 530),
            new Rectangle(735, 35, 25, 530),

            // Upper-left
            new Rectangle(90, 120, 150, 14),
            new Rectangle(90, 120, 14, 85),
            new Rectangle(226, 120, 14, 85),

            // Upper-middle
            new Rectangle(325, 120, 150, 14),
            new Rectangle(325, 120, 14, 85),
            new Rectangle(461, 120, 14, 85),

            // Upper-right
            new Rectangle(560, 120, 150, 14),
            new Rectangle(560, 120, 14, 85),
            new Rectangle(696, 120, 14, 85),

            // Middle-left
            new Rectangle(90, 270, 140, 14),
            new Rectangle(90, 284, 14, 40),
            new Rectangle(216, 284, 14, 40),

            // Center
            new Rectangle(340, 255, 110, 14),
            new Rectangle(436, 269, 14, 51),
            new Rectangle(340, 320, 110, 14),

            // Middle-right
            new Rectangle(570, 270, 140, 14),
            new Rectangle(570, 284, 14, 40),
            new Rectangle(696, 284, 14, 40),

            // Lower-left
            new Rectangle(90, 390, 150, 14),
            new Rectangle(90, 390, 14, 85),
            new Rectangle(226, 390, 14, 85),

            // Lower-middle
            new Rectangle(325, 390, 150, 14),
            new Rectangle(325, 390, 14, 85),
            new Rectangle(461, 390, 14, 85),

            // Lower-right
            new Rectangle(560, 390, 150, 14),
            new Rectangle(560, 390, 14, 85),
            new Rectangle(696, 390, 14, 85)
        };

        // Style all maze walls
        for (Rectangle wall : mazeWalls) {

            wall.setFill(Color.MEDIUMPURPLE);
            wall.setStroke(Color.BLACK);
            wall.setStrokeWidth(2);
        }


        // SET UP SUSTAINABILITY COLLECTIBLES
        // Easy keeps Jalen's original layout; Medium and Hard have
        // progressively farther, more maze-dependent coin locations.
        double[][] tokenCoords = CoinLayouts.getPositions(difficulty);

        // Each image and its Collectible model share the same list index.
        ArrayList<ImageView> collectibles = new ArrayList<>();
        ArrayList<Collectible> collectibleModels = new ArrayList<>();
        ArrayList<Question> selectedQuestions = new ArrayList<>(questionPool);
        Collections.shuffle(selectedQuestions, rand);
        final int[] nextQuestionIndex = {tokenCoords.length};

        for (int i = 0; i < tokenCoords.length; i++) {
            double x = tokenCoords[i][0];
            double y = tokenCoords[i][1];
            ImageView coin = new ImageView(coinImage);
            coin.setFitWidth(28);
            coin.setFitHeight(28);
            coin.setPreserveRatio(true);
            coin.setSmooth(false);
            coin.setLayoutX(x - 14);
            coin.setLayoutY(y - 14);
            collectibles.add(coin);

            // The model stores approximate logical row/column for now;
            // Jalen's maze uses pixel coordinates for actual hit detection.
            int row = (int) (y / 40);
            int column = (int) (x / 40);
            collectibleModels.add(new Collectible(
                    row, column, selectedQuestions.get(i)));
        }


        // SET UP COLLISION HITBOXES
        Rectangle playerHitbox = new Rectangle(24, 24);

        playerHitbox.setLayoutX(playerView.getLayoutX() + 13);
        playerHitbox.setLayoutY(playerView.getLayoutY() + 13);

        // Every enemy needs its own collision hitbox, direction and cooldown.
        Rectangle[] enemyHitboxes = new Rectangle[enemyViews.length];
        int[] enemyDirections = new int[enemyViews.length];
        int[] enemyTurnCooldowns = new int[enemyViews.length];
        int[] initialDirections = {0, 2, 1}; // right, up, left
        for (int i = 0; i < enemyViews.length; i++) {
            enemyHitboxes[i] = new Rectangle(30, 30);
            enemyDirections[i] = initialDirections[i];
        }


        // ADD GAME OBJECTS TO WINDOW
        pane.getChildren().addAll(mazeWalls);
        pane.getChildren().addAll(collectibles);
        pane.getChildren().add(playerView);
        pane.getChildren().addAll(enemyViews);


        // SET UP TIMER
        // Starting time depends on difficulty
        if (difficulty == DifficultyLevel.EASY) {
            timeRemaining = 90;
        }
        else if (difficulty == DifficultyLevel.MEDIUM) {
            timeRemaining = 60;
        }
        else {
            timeRemaining = 30;
        }

        startingTime = timeRemaining;
        lastFrameTime = -1L;


        // Timer background
        Rectangle timerBackground = new Rectangle(630, 5, 155, 50);

        timerBackground.setFill(Color.BLACK);
        timerBackground.setOpacity(0.8);
        timerBackground.setArcWidth(15);
        timerBackground.setArcHeight(15);
        timerBackground.setStroke(Color.BLACK);
        timerBackground.setStrokeWidth(2);


        // Timer text
        Text timerText = new Text(650, 38, formatTime(timeRemaining));

        timerText.setFill(Color.WHITE);
        timerText.setStyle(
            "-fx-font-size: 25px; -fx-font-weight: bold;"
        );


        // Background of timer progress bar
        Rectangle timerBarBackground = new Rectangle(630, 60, 155, 8);

        timerBarBackground.setFill(Color.GRAY);
        timerBarBackground.setArcWidth(10);
        timerBarBackground.setArcHeight(10);


        // Actual timer progress bar
        Rectangle timerBar = new Rectangle(630, 60, 155, 8);

        timerBar.setFill(Color.LIMEGREEN);
        timerBar.setArcWidth(10);
        timerBar.setArcHeight(10);


        // SCORE DISPLAY
        Text scoreText = new Text
        	(
        	    70, 55, "Correct Answers: 0"
        	);

        scoreText.setFill(Color.WHITE);
        scoreText.setStyle(
            "-fx-font-size: 18px; -fx-font-weight: bold;"
        );


        // Add timer and score components to window
        pane.getChildren().addAll(
            timerBackground,
            timerBarBackground,
            timerBar,
            timerText,
            scoreText
        );

        Text progressText = new Text(70, 80, "Questions answered: 0");
        progressText.setFill(Color.WHITE);
        progressText.setStroke(Color.BLACK);
        progressText.setStrokeWidth(0.35);
        progressText.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        pane.getChildren().add(progressText);
        
     // Displaying the selected difficulty(but for Time based)
        Text difficultyText = new Text(
            330, 55, "Difficulty: " + difficulty.name()
        );

        difficultyText.setFill(Color.WHITE);

        difficultyText.setStyle(
            "-fx-font-size: 16px; -fx-font-weight: bold;"
        );

        difficultyText.setStroke(Color.BLACK);
        difficultyText.setStrokeWidth(0.4);

        pane.getChildren().add(difficultyText);

        // MAIN GAME ANIMATION
        AnimationTimer gameTimer = new AnimationTimer() {

            @Override
            public void handle(long now) {
                if (triviaOpen || gameEnded) {
                    return;
                }


                // COUNTDOWN TIMER
                // Store the time of the first animation frame
                if (lastFrameTime < 0) {
                    lastFrameTime = now;
                }

                // Calculate elapsed time in nanoseconds
                long deltaNanos = now - lastFrameTime;

                // Decrease the timer once for every full second
                if (deltaNanos >= 1_000_000_000L) {

                    int secondsPassed =
                        (int) (deltaNanos / 1_000_000_000L);

                    lastFrameTime +=
                        secondsPassed * 1_000_000_000L;

                    timeRemaining = Math.max(
                        0, timeRemaining - secondsPassed
                    );
                }


                // Decrease the temporary invincibility after a collision.
                if (respawnCooldown > 0) { respawnCooldown--; }

                // PLAYER MOVEMENT
                playerHitbox.setLayoutX(
                    playerView.getLayoutX() + 13
                );

                playerHitbox.setLayoutY(
                    playerView.getLayoutY() + 13
                );

                // Check whether Tom can turn
                if (canMove(
                    playerHitbox, mazeWalls, nextPlayerX, nextPlayerY
                )) {
                    playerX = nextPlayerX;
                    playerY = nextPlayerY;
                }

                double oldX = playerView.getLayoutX();
                double oldY = playerView.getLayoutY();


                // Move horizontally
                if (playerX != 0) {

                    if (canMove(playerHitbox, mazeWalls, playerX, 0)) {
                        playerView.setLayoutX(oldX + playerX);
                    }
                    else {
                        playerX = 0;
                    }
                }

                // Update hitbox after horizontal movement
                playerHitbox.setLayoutX(
                    playerView.getLayoutX() + 13
                );

                playerHitbox.setLayoutY(
                    playerView.getLayoutY() + 13
                );


                // Move vertically
                if (playerY != 0) {

                    if (canMove(playerHitbox, mazeWalls, 0, playerY)) {
                        playerView.setLayoutY(oldY + playerY);
                    }
                    else {
                        playerY = 0;
                    }
                }

                // Update hitbox after vertical movement
                playerHitbox.setLayoutX(
                    playerView.getLayoutX() + 13
                );

                playerHitbox.setLayoutY(
                    playerView.getLayoutY() + 13
                );


                // COLLECT SUSTAINABILITY ITEMS
                // A touched coin disappears and its associated question opens once.
                for (int i = 0; i < collectibles.size(); i++) {
                    ImageView coin = collectibles.get(i);
                    if (playerHitbox.getBoundsInParent().intersects(
                            coin.getBoundsInParent())) {

                        Collectible model = collectibleModels.remove(i);
                        collectibles.remove(i);
                        pane.getChildren().remove(coin);
                        model.collect();
                        triviaOpen = true;

                        // Schedule the dialog after the animation pulse finishes.
                        Platform.runLater(() -> {
                            try {
                                boolean correct = TriviaDialog.ask(model.getQuestion(),
                                        questionsAttempted + 1, correctAnswers, difficulty, timeRemaining);
                                if (correct) {
                                    correctAnswers++;
                                    playerCharacter.setScore(correctAnswers);
                                }
                                questionsAttempted++;
                                progressText.setText("Questions answered: " + questionsAttempted);
                                scoreText.setText("Correct Answers: " + correctAnswers);
                                
                            } finally {
                                // Pause the game clock while trivia is open.
                                lastFrameTime = -1L;
                                triviaOpen = false;
                            }
                        });
                        break;
                    }
                }

                if (triviaOpen) {
                    return;
                }


                // CHECK FOR WIN -> go straight to GameResult

                // Respawn coins so trivia continues until time runs out
                if (collectibles.isEmpty() && timeRemaining > 0) {

                    for (double[] position : tokenCoords) {

                        double x = position[0];
                        double y = position[1];

                        ImageView newCoin = new ImageView(coinImage);

                        newCoin.setFitWidth(28);
                        newCoin.setFitHeight(28);
                        newCoin.setPreserveRatio(true);
                        newCoin.setSmooth(false);

                        newCoin.setLayoutX(x - 14);
                        newCoin.setLayoutY(y - 14);

                        // Prevent immediate collection at Tommie's position
                        if (newCoin.getBoundsInParent().intersects(
                                playerHitbox.getBoundsInParent())) {
                            continue;
                        }

                        Question nextQuestion = selectedQuestions.get(
                            nextQuestionIndex[0] % selectedQuestions.size()
                        );

                        nextQuestionIndex[0]++;

                        Collectible newModel = new Collectible(
                            (int) (y / 40),
                            (int) (x / 40),
                            nextQuestion
                        );

                        collectibles.add(newCoin);
                        collectibleModels.add(newModel);
                        pane.getChildren().add(newCoin);
                    }
                }

                // ENEMY MOVEMENT
                for (int i = 0; i < enemyViews.length; i++) {

                    ImageView currentCar = enemyViews[i];
                    Rectangle currentHitbox = enemyHitboxes[i];

                    double oldEnemyX = currentCar.getLayoutX();
                    double oldEnemyY = currentCar.getLayoutY();

                    // Update enemy hitbox
                    currentHitbox.setLayoutX(oldEnemyX + 15);
                    currentHitbox.setLayoutY(oldEnemyY + 15);

                    // Decrease enemy turn cooldown
                    if (enemyTurnCooldowns[i] > 0) {
                        enemyTurnCooldowns[i]--;
                    }


                    // Find available directions
                    ArrayList<Integer> openDirections = new ArrayList<>();

                    if (canMove(currentHitbox, mazeWalls, 3, 0)) {
                        openDirections.add(0);
                    }

                    if (canMove(currentHitbox, mazeWalls, -3, 0)) {
                        openDirections.add(1);
                    }

                    if (canMove(currentHitbox, mazeWalls, 0, -3)) {
                        openDirections.add(2);
                    }

                    if (canMove(currentHitbox, mazeWalls, 0, 3)) {
                        openDirections.add(3);
                    }


                    // Randomly choose a direction at intersections
                    if (enemyTurnCooldowns[i] == 0 &&
                        openDirections.size() >= 3) {

                        int oppositeDirection =
                            (enemyDirections[i] == 0) ? 1 :
                            (enemyDirections[i] == 1) ? 0 :
                            (enemyDirections[i] == 2) ? 3 : 2;

                        // Avoid immediately turning around
                        openDirections.remove(
                            Integer.valueOf(oppositeDirection)
                        );

                        if (!openDirections.isEmpty()) {

                            enemyDirections[i] =
                                openDirections.get(
                                    rand.nextInt(openDirections.size())
                                );
                        }

                        enemyTurnCooldowns[i] = 30;
                    }


                    // Change direction when the current path is blocked
                    if (!openDirections.contains(enemyDirections[i]) &&
                        !openDirections.isEmpty()) {

                        enemyDirections[i] =
                            openDirections.get(
                                rand.nextInt(openDirections.size())
                            );
                    }


                    // Move enemy in the selected direction
                    if (enemyDirections[i] == 0) {
                        currentCar.setLayoutX(oldEnemyX + 2.5);
                    }
                    else if (enemyDirections[i] == 1) {
                        currentCar.setLayoutX(oldEnemyX - 2.5);
                    }
                    else if (enemyDirections[i] == 2) {
                        currentCar.setLayoutY(oldEnemyY - 2.5);
                    }
                    else if (enemyDirections[i] == 3) {
                        currentCar.setLayoutY(oldEnemyY + 2.5);
                    }


                    // Update enemy hitbox after movement
                    currentHitbox.setLayoutX(
                        currentCar.getLayoutX() + 15
                    );

                    currentHitbox.setLayoutY(
                        currentCar.getLayoutY() + 15
                    );


                    // Prevent enemy from entering walls
                    if (checkCollision(currentHitbox, mazeWalls)) {

                        currentCar.setLayoutX(oldEnemyX);
                        currentCar.setLayoutY(oldEnemyY);

                        currentHitbox.setLayoutX(oldEnemyX + 15);
                        currentHitbox.setLayoutY(oldEnemyY + 15);

                        enemyDirections[i] = rand.nextInt(4);
                    }


                    // PLAYER AND ENEMY COLLISION
                    if (respawnCooldown == 0 &&
                            checkCollision(playerHitbox, currentHitbox)) {

                        // Remove 5 seconds when Tom gets hit
                        timeRemaining = Math.max(
                            0, timeRemaining - 5
                        );

                        // Immediately respawn Tom in the center
                        playerView.setLayoutX(370);
                        playerView.setLayoutY(270);
                        playerX = 0;
                        playerY = 0;
                        nextPlayerX = 0;
                        nextPlayerY = 0;
                        respawnCooldown = 60;

                        playerHitbox.setLayoutX(
                            playerView.getLayoutX() + 13
                        );

                        playerHitbox.setLayoutY(
                            playerView.getLayoutY() + 13
                        );
                    }
                }


                // UPDATE TIMER DISPLAY
                timerText.setText(formatTime(timeRemaining));

                // Change timer color based on remaining time
                if (timeRemaining <= 10) {

                    timerText.setFill(Color.RED);
                    timerBar.setFill(Color.RED);
                }
                else if (timeRemaining <= 30) {

                    timerText.setFill(Color.YELLOW);
                    timerBar.setFill(Color.YELLOW);
                }
                else {

                    timerText.setFill(Color.DARKGREEN);
                    timerBar.setFill(Color.DARKGREEN);
                }

                // Shrink the progress bar as time runs out
                double barWidth =
                    155.0 * Math.min(1.0, (double) timeRemaining / startingTime);

                timerBar.setWidth(Math.max(0, barWidth));


                // CHECK FOR TIME RUNNING OUT -> go straight to GameResult
                if (timeRemaining <= 0) {

                    gameEnded = true;
                    markCompleted();
                    stop();
                    ps.close();
                    return;
                }
            }
        };


        // DISPLAY GAME WINDOW
        Scene scene = new Scene(pane, 800, 600);

        ps.setTitle("Sustainability Trivia - Time Based");
        ps.setScene(scene);

        ps.setOnCloseRequest(e -> {
            gameEnded = true;
            gameTimer.stop();
        });

        ps.show();

        // Listen for arrow-key input
        scene.setOnKeyPressed(this::keyPressed);

        // Start the game timer
        gameTimer.start();
    }


    // FORMAT TIMER
    // Converts total seconds into a minutes:seconds display
    private String formatTime(int totalSeconds) {

        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;

        return String.format("%02d:%02d", minutes, seconds);
    }


    // COLLISION DETECTION
    // Checks whether one shape overlaps any given obstacles
    public boolean checkCollision(Shape player, Shape... obstacles) {

        for (Shape obstacle : obstacles) {

            if (player.getBoundsInParent().intersects(
                obstacle.getBoundsInParent()
            )) {
                return true;
            }
        }

        return false;
    }


    // MOVEMENT VALIDATION
    // Tests a movement without permanently changing the hitbox position
    public boolean canMove(
        Rectangle hitbox,
        Rectangle[] walls,
        double moveX,
        double moveY
    ) {

        double oldX = hitbox.getLayoutX();
        double oldY = hitbox.getLayoutY();

        // Temporarily test the new position
        hitbox.setLayoutX(oldX + moveX);
        hitbox.setLayoutY(oldY + moveY);

        boolean clear = !checkCollision(hitbox, walls);

        // Restore the original position
        hitbox.setLayoutX(oldX);
        hitbox.setLayoutY(oldY);

        return clear;
    }


    // KEYBOARD CONTROLS
    // Stores Tom's next movement direction based on arrow-key input
    public void keyPressed(KeyEvent event) {
        if (triviaOpen || gameEnded) {
            return;
        }
        KeyCode key = event.getCode();
        if (key == KeyCode.W || key == KeyCode.UP) {
            nextPlayerX = 0;
            nextPlayerY = -3;
        } else if (key == KeyCode.S || key == KeyCode.DOWN) {
            nextPlayerX = 0;
            nextPlayerY = 3;
        } else if (key == KeyCode.A || key == KeyCode.LEFT) {
            nextPlayerX = -3;
            nextPlayerY = 0;
        } else if (key == KeyCode.D || key == KeyCode.RIGHT) {
            nextPlayerX = 3;
            nextPlayerY = 0;
        }
    }

    // MAIN METHOD
    public static void main(String[] args) {
        launch(args);
    }
}