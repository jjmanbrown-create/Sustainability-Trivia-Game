package triviagame;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class Player {

    private ImageView view;

    // Player information
    private String name;
    private int score;

    // Default constructor
    public Player() {
        this("Player");
    }

    // Constructor with a player name
    public Player(String name) {

        setName(name);
        score = 0;

        // Load Tommie mascot
        Image tommy = new Image(
            getClass().getResource(
                "/game1/assets/Tom Cat.png"
            ).toExternalForm()
        );

        view = new ImageView(tommy);

        view.setFitWidth(60);
        view.setFitHeight(60);
        view.setPreserveRatio(true);
        view.setSmooth(false);
    }

    // Return the player image
    public ImageView getView() {
        return view;
    }

    // Return the player's name
    public String getName() {
        return name;
    }

    // Update the player's name
    public void setName(String name) {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Player name cannot be empty."
            );
        }

        this.name = name.trim();
    }

    // Return number of correct answers
    public int getScore() {
        return score;
    }

    // Update the player's score
    public void setScore(int score) {

        if (score < 0) {
            throw new IllegalArgumentException(
                "Score cannot be negative."
            );
        }

        this.score = score;
    }
}
