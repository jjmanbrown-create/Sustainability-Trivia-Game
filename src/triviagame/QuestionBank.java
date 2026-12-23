package triviagame;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Loads the campus sustainability questions from the external text resource
 * game1/assets/questions.txt. There is no hardcoded question bank in Java.
 * Each question uses its own topic, type, choices, answer index and feedback.
 */
public final class QuestionBank {

    private static final String FILE_PATH = "/game1/assets/questions.txt";
    private static final int MIN_QUESTIONS = 6;

    private QuestionBank() { }

    public static ArrayList<Question> createQuestions() {
        ArrayList<Question> questions = new ArrayList<>();

        InputStream input = QuestionBank.class.getResourceAsStream(FILE_PATH);
        if (input == null) {
            throw new IllegalStateException(
                "Cannot find questions.txt. Put it in src/game1/assets/ "
                + "and refresh/clean the Eclipse project."
            );
        }

        // Scanner reads the text resource one line at a time.
        try (Scanner scanner = new Scanner(input, StandardCharsets.UTF_8)) {
            int lineNumber = 0;

            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                lineNumber++;

                if (lineNumber == 1 && line.startsWith("\uFEFF")) {
                    line = line.substring(1); // Optional UTF-8 BOM
                }

                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                questions.add(parseQuestion(line, lineNumber));
            }
        }

        if (questions.size() < MIN_QUESTIONS) {
            throw new IllegalStateException(
                "questions.txt contains " + questions.size()
                + " valid questions; at least " + MIN_QUESTIONS
                + " are needed for the six coins in each game."
            );
        }
        return questions;
    }

    private static Question parseQuestion(String line, int lineNumber) {
        String[] fields = line.split("\\|", -1);

        if (fields.length < 7) {
            throw invalid(lineNumber, "not enough columns");
        }

        QuestionType type;
        try {
            type = QuestionType.valueOf(fields[1].trim());
        } catch (IllegalArgumentException error) {
            throw invalid(lineNumber, "invalid question type: " + fields[1]);
        }

        int choiceCount = (type == QuestionType.MULTIPLE_CHOICE) ? 4 : 2;
        int expectedColumns = 5 + choiceCount;
        if (fields.length != expectedColumns) {
            throw invalid(lineNumber,
                "expected " + expectedColumns + " columns for " + type
                + " but found " + fields.length);
        }

        int correctIndex;
        try {
            correctIndex = Integer.parseInt(fields[2].trim());
        } catch (NumberFormatException error) {
            throw invalid(lineNumber, "correct answer index must be an integer");
        }

        if (correctIndex < 0 || correctIndex >= choiceCount) {
            throw invalid(lineNumber, "answer index is outside the choice range");
        }

        String topic = fields[0].trim();
        String questionText = fields[3].trim();
        String explanation = fields[fields.length - 1].trim();
        String[] choices = new String[choiceCount];
        for (int i = 0; i < choiceCount; i++) {
            choices[i] = fields[4 + i].trim();
            if (choices[i].isEmpty()) {
                throw invalid(lineNumber, "an answer choice is blank");
            }
        }

        if (topic.isEmpty() || questionText.isEmpty() || explanation.isEmpty()) {
            throw invalid(lineNumber, "topic, question, or explanation is blank");
        }
        if (type == QuestionType.TRUE_FALSE
            && (!"True".equalsIgnoreCase(choices[0])
                || !"False".equalsIgnoreCase(choices[1]))) {
            throw invalid(lineNumber, "TRUE_FALSE choices must be True then False");
        }

        return new Question(topic, questionText, choices,
                            correctIndex, type, explanation);
    }

    private static IllegalStateException invalid(int lineNumber, String detail) {
        return new IllegalStateException(
            "Invalid questions.txt at line " + lineNumber + ": " + detail);
    }
}
