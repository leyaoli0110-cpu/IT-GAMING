package nl.saxion.game.yourgamename;

// B27. These are defeat targets, independent of how many enemies spawn at once.
public final class LevelProgress {
    private static final int[] TARGETS = {1, 2, 3};

    public final int number;
    public final int target;
    public final int entryCoins;
    private int defeated;
    private boolean lost;

    public LevelProgress(int number, int entryCoins) {
        if (number < 1 || number > TARGETS.length || entryCoins < 0) {
            throw new IllegalArgumentException("Invalid level or starting coins");
        }
        this.number = number;
        this.target = TARGETS[number - 1];
        this.entryCoins = entryCoins;
    }

    public int defeated() {
        return defeated;
    }

    // Call once when the enemy code removes a defeated snake.
    public void enemyDefeated() {
        if (!lost) defeated++;
    }

    public boolean targetReached() {
        return defeated >= target;
    }

    public boolean isLost() {
        return lost;
    }

    void lose() {
        lost = true;
    }

    void restart() {
        defeated = 0;
        lost = false;
    }
}
