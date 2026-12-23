package triviagame;

import javafx.application.Application;
import javafx.stage.Stage;

public abstract class TriviaGame
        extends Application implements Scorable {
	
	private String playerName = "Player";

    private boolean completedNormally = false;

    // Shared lifecycle behavior used by both game modes and the main menu.
    public final boolean isCompletedNormally() {
        return completedNormally;
    }

    protected final void resetCompletion() {
        completedNormally = false;
    }

    protected final void markCompleted() {
        completedNormally = true;
    }

	public void setPlayerName(String name) {
	    if (name == null || name.trim().isEmpty()) {
	        throw new IllegalArgumentException(
	            "Player name cannot be empty."
	        );
	    }

	    this.playerName = name.trim();
	}

	public String getPlayerName() {
	    return playerName;
	}

    // Each game mode identifies itself
    public abstract String getModeName();

    // Launches the gameplay scene/timer inside the given Stage
    public abstract void openGame(Stage stage);

    // Shared method for displaying game results
    public String getResultSummary() {
        return getModeName() + " - "
                + getCorrectAnswers()
                + " questions correct";
    }
}