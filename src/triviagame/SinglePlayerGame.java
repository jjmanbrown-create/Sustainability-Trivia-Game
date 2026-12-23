package triviagame;

// JavaFX application and window components

import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;

// Images and visual elements
import javafx.scene.image.Image;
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


public class SinglePlayerGame extends TriviaGame {

    private static final int QUESTIONS_PER_GAME = 6;
    private ArrayList<Question> questionPool;
    private int correctAnswers = 0;
    private int questionsAttempted = 0;
    private boolean triviaOpen = false;

    // Eduvie can read this value when recording the final leaderboard result.
    @Override
    public int getCorrectAnswers() { return correctAnswers; }
    @Override
    public String getModeName() { return "Single Player"; }


    // PLAYER MOVEMENT VARIABLES
    private double playerX = 0;
    private double playerY = 0;

    // Stores the direction Tom wants to move next
    private double nextPlayerX = 0;
    private double nextPlayerY = 0;

    // GAME SETTINGS
    private final Random rand = new Random();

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


    private int lives;
    private int respawnCooldown = 0;
    private boolean gameEnded = false;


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
        playerX = 0;
        playerY = 0;
        nextPlayerX = 0;
        nextPlayerY = 0;
        respawnCooldown = 0;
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

        // Load the background and life icon images
        Image campus = new Image(getClass().getResource(
                "/game1/assets/Colorful University Campus Map.png").toExternalForm());
        Image lifeImage = new Image(getClass().getResource(
                "/game1/assets/HeartPixel.png").toExternalForm());
        Image coinImage = new Image(getClass().getResource(
                "/game1/assets/CoinPixel.png").toExternalForm());


        // SET UP BACKGROUND
        ImageView campusView = new ImageView(campus);

        campusView.setFitWidth(800);
        campusView.setFitHeight(600);


        // CREATE PLAYER USING PLAYER CLASS
        Player playerCharacter = new Player(getPlayerName());
        
        ImageView playerView = playerCharacter.getView();

        playerView.setFitWidth(50);
        playerView.setFitHeight(50);
        playerView.setPreserveRatio(true);


        // CREATE ENEMIES USING ENEMY CLASS
        Enemy enemy1 = new Enemy();
        Enemy enemy2 = new Enemy();
        Enemy enemy3 = new Enemy();

        ImageView enemyView = enemy1.getView();
        ImageView enemy2View = enemy2.getView();
        ImageView enemy3View = enemy3.getView();

        ImageView[] enemyViews = {
            enemyView, enemy2View, enemy3View
        };

        // Set enemy sizes
        for (ImageView enemy : enemyViews) {
            enemy.setFitWidth(60);
            enemy.setFitHeight(60);
            enemy.setPreserveRatio(true);
        }


        // SET STARTING POSITIONS
        playerView.setLayoutX(370);
        playerView.setLayoutY(270);

        enemyView.setLayoutX(200);
        enemyView.setLayoutY(200);

        enemy2View.setLayoutX(400);
        enemy2View.setLayoutY(200);

        enemy3View.setLayoutX(600);
        enemy3View.setLayoutY(200);


        // Set starting lives based on difficulty
        lives = difficulty.getLives();


        // SET UP MAZE WALLS
        Rectangle[] mazeWalls = {

            // Outer border
            new Rectangle(40, 35, 720, 25),
            new Rectangle(40, 540, 720, 25),
            new Rectangle(40, 35, 25, 530),
            new Rectangle(735, 35, 25, 530),

            // Upper-left formation
            new Rectangle(90, 120, 150, 14),
            new Rectangle(90, 120, 14, 85),
            new Rectangle(226, 120, 14, 85),

            // Upper-middle formation
            new Rectangle(325, 120, 150, 14),
            new Rectangle(325, 120, 14, 85),
            new Rectangle(461, 120, 14, 85),

            // Upper-right formation
            new Rectangle(560, 120, 150, 14),
            new Rectangle(560, 120, 14, 85),
            new Rectangle(696, 120, 14, 85),

            // Middle-left formation
            new Rectangle(90, 270, 140, 14),
            new Rectangle(90, 284, 14, 40),
            new Rectangle(216, 284, 14, 40),

            // Center formation
            new Rectangle(340, 255, 110, 14),
            new Rectangle(436, 269, 14, 51),
            new Rectangle(340, 320, 110, 14),

            // Middle-right formation
            new Rectangle(570, 270, 140, 14),
            new Rectangle(570, 284, 14, 40),
            new Rectangle(696, 284, 14, 40),

            // Lower-left formation
            new Rectangle(90, 390, 150, 14),
            new Rectangle(90, 390, 14, 85),
            new Rectangle(226, 390, 14, 85),

            // Lower-middle formation
            new Rectangle(325, 390, 150, 14),
            new Rectangle(325, 390, 14, 85),
            new Rectangle(461, 390, 14, 85),

            // Lower-right formation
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

        Rectangle[] enemyHitboxes = {
            new Rectangle(30, 30),
            new Rectangle(30, 30),
            new Rectangle(30, 30)
        };

        // Enemy directions:
        // 0 = Right, 1 = Left, 2 = Up, 3 = Down
        int[] enemyDirections = {0, 2, 1};

        // Prevents enemies from changing direction too frequently
        int[] enemyTurnCooldowns = {0, 0, 0};


        // CREATE GAME WINDOW
        Pane pane = new Pane(campusView);

        // Add walls and collectibles
        pane.getChildren().addAll(mazeWalls);
        pane.getChildren().addAll(collectibles);

        // Add the player and enemy characters
        pane.getChildren().addAll(
            playerView, enemyView, enemy2View, enemy3View
        );


        // SCORE DISPLAY
        Text scoreText = new Text(
            70, 55, "Correct Answers: 0/" + QUESTIONS_PER_GAME
        );

        scoreText.setFill(Color.WHITE);
        scoreText.setStyle(
            "-fx-font-size: 18px; -fx-font-weight: bold;"
        );

        pane.getChildren().add(scoreText);

        Text progressText = new Text(70, 80, "Questions: 0/" + QUESTIONS_PER_GAME);
        progressText.setFill(Color.WHITE);
        progressText.setStroke(Color.BLACK);
        progressText.setStrokeWidth(0.35);
        progressText.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        pane.getChildren().add(progressText);
        
     // Displaying the selected difficulty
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


        // LIVES DISPLAY
        ArrayList<ImageView> lifeIcons = new ArrayList<>();

        // Background behind the lives display
        Rectangle livesBackground = new Rectangle(630, 5, 155, 50);

        livesBackground.setFill(Color.BLACK);
        livesBackground.setOpacity(0.8);
        livesBackground.setArcWidth(15);
        livesBackground.setArcHeight(15);
        livesBackground.setStroke(Color.BLACK);
        livesBackground.setStrokeWidth(4);

        pane.getChildren().add(livesBackground);

        // Lives label
        Text livesText = new Text(640, 25, "LIVES:");

        livesText.setFill(Color.WHITE);
        livesText.setStyle(
            "-fx-font-size: 16px; -fx-font-weight: bold;"
        );

        pane.getChildren().add(livesText);

        // Display one Tom icon for every remaining life
        for (int i = 0; i < lives; i++) {

            ImageView life = new ImageView(lifeImage);

            life.setFitWidth(35);
            life.setFitHeight(35);
            life.setPreserveRatio(true);
            life.setSmooth(false);

            life.setLayoutX(640 + (i * 40));
            life.setLayoutY(25);

            lifeIcons.add(life);
            pane.getChildren().add(life);
        }


        // DISPLAY GAME WINDOW
        Scene scene = new Scene(pane, 800, 600);

        ps.setTitle("Sustainability Trivia Game");
        ps.setScene(scene);

        // Listen for keyboard input
        scene.setOnKeyPressed(this::keyPressed);


        // MAIN GAME ANIMATION
        AnimationTimer timer = new AnimationTimer() {

            @Override
            public void handle(long now) {
                if (triviaOpen || gameEnded) {
                    return;
                }

                // Update Tom's collision hitbox
                playerHitbox.setLayoutX(
                    playerView.getLayoutX() + 13
                );

                playerHitbox.setLayoutY(
                    playerView.getLayoutY() + 13
                );


                // PLAYER MOVEMENT
                // Check whether Tom can turn in the requested direction
                if (canMove(
                    playerHitbox, mazeWalls, nextPlayerX, nextPlayerY
                )) {
                    playerX = nextPlayerX;
                    playerY = nextPlayerY;
                }

                // Decrease respawn cooldown
                if (respawnCooldown > 0) {
                    respawnCooldown--;
                }


                // PLAYER AND ENEMY COLLISIONS
                if (respawnCooldown == 0) {

                    for (Rectangle carHitbox : enemyHitboxes) {

                        if (checkCollision(playerHitbox, carHitbox)) {

                            // Remove one life
                            lives--;

                            // Remove one life icon from the display
                            if (!lifeIcons.isEmpty()) {

                                ImageView lastLife =
                                    lifeIcons.get(lifeIcons.size() - 1);

                                pane.getChildren().remove(lastLife);
                                lifeIcons.remove(lifeIcons.size() - 1);
                            }

                            if (lives > 0) {

                                // Respawn Tom in the center
                                playerView.setLayoutX(375);
                                playerView.setLayoutY(275);

                                playerHitbox.setLayoutX(388);
                                playerHitbox.setLayoutY(288);

                                // Stop Tom's current movement
                                playerX = 0;
                                playerY = 0;
                                nextPlayerX = 0;
                                nextPlayerY = 0;

                                // Briefly prevent another collision
                                respawnCooldown = 60;
                            }
                            else {

                                // End the game immediately and go straight to GameResult
                                gameEnded = true;
                                markCompleted();
                                this.stop();
                                ps.close();
                                return;
                            }

                            break;
                        }
                    }
                }


                // MOVE TOM HORIZONTALLY
                double oldX = playerView.getLayoutX();
                double oldY = playerView.getLayoutY();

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


                // MOVE TOM VERTICALLY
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
                                        questionsAttempted + 1, correctAnswers, difficulty, -1);
                                if (correct) {
                                    correctAnswers++;
                                    playerCharacter.setScore(correctAnswers);
                                }
                                questionsAttempted++;
                                progressText.setText("Questions: " + questionsAttempted
                                        + "/" + QUESTIONS_PER_GAME);
                                scoreText.setText("Correct Answers: "
                                        + correctAnswers + "/" + QUESTIONS_PER_GAME);
                            } finally {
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
                if (collectibles.isEmpty()) {

                    gameEnded = true;
                    markCompleted();
                    stop();
                    ps.close();
                    return;
                }


                // ENEMY CAR MOVEMENT
                for (int i = 0; i < enemyViews.length; i++) {

                    ImageView currentCar = enemyViews[i];
                    Rectangle currentHitbox = enemyHitboxes[i];

                    double oldEnemyX = currentCar.getLayoutX();
                    double oldEnemyY = currentCar.getLayoutY();

                    // Update current enemy hitbox
                    currentHitbox.setLayoutX(oldEnemyX + 15);
                    currentHitbox.setLayoutY(oldEnemyY + 15);

                    // Decrease enemy turn cooldown
                    if (enemyTurnCooldowns[i] > 0) {
                        enemyTurnCooldowns[i]--;
                    }


                    // Find every direction the car can move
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


                    // Change direction if the current path is blocked
                    if (!openDirections.contains(enemyDirections[i])) {

                        if (!openDirections.isEmpty()) {

                            enemyDirections[i] =
                                openDirections.get(
                                    rand.nextInt(openDirections.size())
                                );
                        }
                    }


                    // Move car in its selected direction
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


                    // Prevent enemy cars from entering maze walls
                    if (checkCollision(currentHitbox, mazeWalls)) {

                        currentCar.setLayoutX(oldEnemyX);
                        currentCar.setLayoutY(oldEnemyY);

                        currentHitbox.setLayoutX(oldEnemyX + 15);
                        currentHitbox.setLayoutY(oldEnemyY + 15);

                        // Choose another direction
                        enemyDirections[i] = rand.nextInt(4);
                    }
                }
            }
        };

        ps.setOnCloseRequest(e -> {
            gameEnded = true;
            timer.stop();
        });

        ps.show();

        // Begin the game animation
        timer.start();
    }


    // COLLISION DETECTION
    // Checks whether one shape overlaps any of the given obstacles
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
    // Temporarily moves a hitbox to check whether movement is possible.
    // Restores its original position after checking.
    public boolean canMove(
        Rectangle hitbox,
        Rectangle[] walls,
        double moveX,
        double moveY
    ) {

        double oldX = hitbox.getLayoutX();
        double oldY = hitbox.getLayoutY();

        // Test the proposed position
        hitbox.setLayoutX(oldX + moveX);
        hitbox.setLayoutY(oldY + moveY);

        boolean clear = !checkCollision(hitbox, walls);

        // Restore the original position
        hitbox.setLayoutX(oldX);
        hitbox.setLayoutY(oldY);

        return clear;
    }


    // KEYBOARD CONTROLS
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