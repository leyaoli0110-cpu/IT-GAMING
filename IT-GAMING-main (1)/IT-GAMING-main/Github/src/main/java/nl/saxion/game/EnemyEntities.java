package nl.saxion.game;

public class EnemyEntities {
    public String chooseDirection(float enemyX, float enemyY, float targetX, float targetY,
                                  float worldWidth, float worldHeight, float size,
                                  String currentDirection) {
        float dx = targetX - enemyX;
        float dy = targetY - enemyY;
        String horizontal = directionForDelta(dx, "right", "left");
        String vertical = directionForDelta(dy, "up", "down");

        boolean preferHorizontal = Math.abs(dx) >= Math.abs(dy);
        String first = preferHorizontal ? horizontal : vertical;
        String second = preferHorizontal ? vertical : horizontal;

        if (canChoose(first, enemyX, enemyY, worldWidth, worldHeight, size, currentDirection)) {
            return first;
        } else if (canChoose(second, enemyX, enemyY, worldWidth, worldHeight, size,
                currentDirection)) {
            return second;
        } else if (canChoose(currentDirection, enemyX, enemyY, worldWidth, worldHeight,
                size, currentDirection)) {
            return currentDirection;
        }

        for (String direction : new String[]{"up", "right", "down", "left"}) {
            if (canChoose(direction, enemyX, enemyY, worldWidth, worldHeight,
                    size, currentDirection)) {
                return direction;
            }
        }
        return currentDirection;
    }

    private String directionForDelta(float delta, String positive, String negative) {
        if (delta > 0) {
            return positive;
        } else if (delta < 0) {
            return negative;
        }
        return null;
    }

    private boolean isReverse(String requested, String current) {
        return (current.equals("right") && requested.equals("left"))
                || (current.equals("left") && requested.equals("right"))
                || (current.equals("up") && requested.equals("down"))
                || (current.equals("down") && requested.equals("up"));
    }

    private boolean canChoose(String requested, float x, float y, float worldWidth,
                              float worldHeight, float size, String currentDirection) {
        if (requested == null || isReverse(requested, currentDirection)) {
            return false;
        }
        if (requested.equals("right")) {
            return x + size * 2 <= worldWidth;
        } else if (requested.equals("left")) {
            return x - size >= 0;
        } else if (requested.equals("up")) {
            return y + size * 2 <= worldHeight;
        } else if (requested.equals("down")) {
            return y - size >= 0;
        }
        return false;
    }
}
