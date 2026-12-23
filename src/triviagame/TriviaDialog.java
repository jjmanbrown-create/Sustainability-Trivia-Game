package triviagame;

import java.util.Optional;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;

/**
 * Displays a sustainability question, requires an answer selection,
 * checks the result, and explains the correct sustainability information.
 * Must be called from the JavaFX application thread.
 */
public final class TriviaDialog {
    private TriviaDialog() { }

    // Compatibility overload for standalone dialog tests.
    public static boolean ask(Question question) {
        return ask(question, 0, 0, null, -1);
    }

    /** Display question number, current score, difficulty and (if timed) time left. */
    public static boolean ask(Question question, int questionNumber,
            int correctAnswers, DifficultyLevel difficulty, int timeRemaining) {
        String[] choices = question.getChoices();

        // The enum controls how many answer options this question must have.
        int expectedChoices;
        String prompt;
        switch (question.getType()) {
            case MULTIPLE_CHOICE:
                expectedChoices = 4;
                prompt = "Choose one answer:";
                break;
            case TRUE_FALSE:
                expectedChoices = 2;
                prompt = "Select True or False:";
                break;
            default:
                throw new IllegalArgumentException("Unsupported question type");
        }
        if (choices == null || choices.length != expectedChoices) {
            throw new IllegalArgumentException("Question has an invalid number of choices");
        }

        Dialog<Integer> dialog = new Dialog<>();
        dialog.setTitle("Sustainability Trivia - " + question.getTopic());
        ButtonType submitType = new ButtonType("Submit Answer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().add(submitType);
        // A coin must lead to an actual answer; window X/Escape cannot skip it.
        // JavaFX fires this handler for external close requests, not Submit.

        VBox content = new VBox(12);
        content.setPadding(new Insets(14));

        Label questionLabel = new Label(question.getQuestionText());
        questionLabel.setWrapText(true);
        questionLabel.setPrefWidth(520);
        questionLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        Label promptLabel = new Label(prompt);
        ToggleGroup group = new ToggleGroup();

        // Keep the rubric's question progress, score, and difficulty visible
        // even when the game is paused behind this modal question dialog.
        if (questionNumber > 0) {
            String status = "Question " + questionNumber
                + "  |  Correct: " + correctAnswers
                + "  |  Difficulty: " + difficulty.name();
            if (timeRemaining >= 0) {
                status += String.format("  |  Time: %02d:%02d",
                        timeRemaining / 60, timeRemaining % 60);
            }
            Label statusLabel = new Label(status);
            statusLabel.setWrapText(true);
            statusLabel.setStyle("-fx-text-fill: #555555; -fx-font-size: 12px;");
            content.getChildren().add(statusLabel);
        }
        content.getChildren().addAll(questionLabel, promptLabel);

        for (int i = 0; i < choices.length; i++) {
            RadioButton option = new RadioButton(choices[i]);
            option.setUserData(i);
            option.setToggleGroup(group);
            option.setWrapText(true);
            option.setPrefWidth(520);
            content.getChildren().add(option);
        }

        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().setPrefWidth(630);
        Node submit = dialog.getDialogPane().lookupButton(submitType);
        // Clicking Submit with no choice must be impossible.
        submit.disableProperty().bind(group.selectedToggleProperty().isNull());
        dialog.setResultConverter(button ->
            button == submitType && group.getSelectedToggle() != null
                ? (Integer) group.getSelectedToggle().getUserData()
                : null
        );

        Optional<Integer> selected = dialog.showAndWait();
        if (selected.isEmpty()) {
            // Closing the window without a submission never awards a point.
            return false;
        }
        boolean correct = Answer.isCorrect(question, selected.get());

        Alert feedback = new Alert(Alert.AlertType.INFORMATION);
        feedback.setTitle("Trivia Result");
        feedback.setHeaderText(correct ? "Correct!" : "Incorrect");
        Label explanation = new Label(question.getExplanation());
        explanation.setWrapText(true);
        explanation.setPrefWidth(490);
        feedback.getDialogPane().setContent(explanation);
        feedback.getDialogPane().setPrefWidth(560);
        feedback.showAndWait();
        return correct;
    }
}
