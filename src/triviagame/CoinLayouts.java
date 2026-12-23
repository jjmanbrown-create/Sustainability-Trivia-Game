package triviagame;

/**
 * Six collectible centers (x, y) for each difficulty in Jalen's 800x600 maze.
 * Easy preserves the original positions. Medium moves coins farther from
 * the start, while Hard emphasizes remote corners and narrower maze routes.
 * All locations were checked against the maze walls and player reachability.
 */
public final class CoinLayouts {

    private CoinLayouts() { }

    public static double[][] getPositions(DifficultyLevel difficulty) {
        if (difficulty == null) {
            throw new IllegalArgumentException("Difficulty cannot be null");
        }

        switch (difficulty) {
            case MEDIUM:
                return new double[][] {
                    {100, 95}, {590, 95}, {685, 235},
                    {100, 495}, {625, 505}, {640, 365}
                };
            case HARD:
                return new double[][] {
                    {85, 85}, {705, 85}, {85, 505},
                    {705, 505}, {675, 420}, {675, 185}
                };
            case EASY:
            default:
                return new double[][] {
                    {150, 90}, {390, 90}, {630, 90},
                    {150, 355}, {630, 355}, {390, 500}
                };
        }
    }
}
