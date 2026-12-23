package triviagame;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Stores results in a local pipe-separated file in the working directory. */
public final class Leaderboard {

    private static final Path STORAGE_FILE = Paths.get("leaderboard_results.csv");

    private Leaderboard() { }

    public static void addResult(GameResult result) {
        if (result == null) {
            throw new IllegalArgumentException("Cannot save a null game result");
        }

        // Append instead of rewriting every past score. A malformed old record
        // can no longer cause unrelated saved entries to be deleted.
        try (BufferedWriter writer = Files.newBufferedWriter(
                STORAGE_FILE, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            String safeName = result.getPlayerName()
                .replace('|', ' ').replace('\n', ' ').replace('\r', ' ');
            writer.write(safeName + "|" + result.getGameMode() + "|"
                + result.getDifficulty().name() + "|"
                + result.getCorrectAnswers() + "|" + result.getPlayedAt());
            writer.newLine();
        } catch (IOException error) {
            throw new IllegalStateException(
                "Could not save leaderboard results: " + error.getMessage(), error);
        }
    }

    public static void clearLeaderboard() {
        try {
            Files.deleteIfExists(STORAGE_FILE);
        } catch (IOException error) {
            throw new IllegalStateException(
                "Could not clear leaderboard: " + error.getMessage(), error);
        }
    }

    public static List<GameResult> getResultsByMode(String mode) {
        List<GameResult> filtered = new ArrayList<>();
        String target = (mode == null) ? "" : mode.trim();
        for (GameResult result : loadAllResults()) {
            if (target.equalsIgnoreCase(result.getGameMode().trim())) {
                filtered.add(result);
            }
        }
        filtered.sort(Comparator.comparingInt(GameResult::getCorrectAnswers).reversed());
        return filtered;
    }

    public static List<GameResult> loadAllResults() {
        List<GameResult> results = new ArrayList<>();
        if (!Files.exists(STORAGE_FILE)) {
            return results; // First game: empty leaderboard is expected.
        }

        try (BufferedReader reader = Files.newBufferedReader(
                STORAGE_FILE, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                try {
                    String[] parts = line.split("\\|", -1);
                    if (parts.length != 5 || parts[0].trim().isEmpty()) {
                        throw new IllegalArgumentException("Expected 5 fields and a player name");
                    }
                    DifficultyLevel difficulty = DifficultyLevel.valueOf(
                        parts[2].trim().toUpperCase(java.util.Locale.ROOT));
                    int score = Integer.parseInt(parts[3].trim());
                    if (score < 0) {
                        throw new IllegalArgumentException("Negative score");
                    }
                    results.add(new GameResult(
                        parts[0].trim(), parts[1].trim(), difficulty,
                        score, parts[4].trim()));
                } catch (IllegalArgumentException error) {
                    // A single malformed entry must not hide later valid scores.
                    System.err.println("Skipping leaderboard line " + lineNumber
                        + ": " + error.getMessage());
                }
            }
        } catch (IOException error) {
            System.err.println("Could not read leaderboard file: " + error.getMessage());
        }
        return results;
    }
}
