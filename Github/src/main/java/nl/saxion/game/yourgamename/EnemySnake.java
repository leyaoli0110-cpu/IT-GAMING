package nl.saxion.game.yourgamename;

import nl.saxion.game.EnemyEntities;
import nl.saxion.gameapp.GameApp;

import java.util.ArrayList;

public class EnemySnake {
    private static final String SPEED_INTERPOLATOR = "enemySpeed";
    private final float size;
    private final ArrayList<BodyPart> body = new ArrayList<>();
    private final SnakeMovement movement;
    private final EnemyEntities ai = new EnemyEntities();
    private boolean alive = true;

    EnemySnake(float x, float y, float size) {
        this.size = size;
        for (int i = 1; i <= 3; i++) {
            BodyPart part = new BodyPart();
            part.x = x - i * size;
            part.y = y;
            body.add(part);
        }
        movement = new SnakeMovement(x, y, size, body);
        if (GameApp.hasInterpolator(SPEED_INTERPOLATOR)) {
            GameApp.resetInterpolator(SPEED_INTERPOLATOR);
        } else {
            GameApp.addInterpolator(SPEED_INTERPOLATOR, 20f, 140f, 30f, "pow2in");
        }
    }

    void update(float delta, float targetX, float targetY, float worldWidth, float worldHeight) {
        if (!alive) return;

        movement.moveSpeed = GameApp.updateInterpolator(SPEED_INTERPOLATOR);
        movement.update(delta, null, () -> {
            BodyPart gridHead = movement.path.get(0);
            String direction = ai.chooseDirection(gridHead.x, gridHead.y,
                    targetX, targetY, worldWidth, worldHeight, size, movement.direction);
            movement.requestDirection(direction);
        });
    }

    void resetSpeed() {
        if (GameApp.hasInterpolator(SPEED_INTERPOLATOR)) {
            GameApp.resetInterpolator(SPEED_INTERPOLATOR);
        }
    }

    void draw(float worldWidth, float worldHeight) {
        if (!alive) return;
        for (BodyPart part : body) {
            drawAcrossEdge(part.x, part.y, worldWidth, worldHeight, "red-500");
        }
        drawAcrossEdge(movement.headX, movement.headY, worldWidth, worldHeight, "red-700");
    }

    boolean isAlive() {
        return alive;
    }

    void die() {
        alive = false;
    }

    boolean headTouchesBody(ArrayList<BodyPart> otherBody) {
        return SnakeCollision.headTouchesBody(movement.headX, movement.headY, size, otherBody);
    }

    boolean otherHeadTouchesBody(float otherHeadX, float otherHeadY, float otherSize) {
        return SnakeCollision.headTouchesBody(otherHeadX, otherHeadY, otherSize, body);
    }

    private void drawAcrossEdge(float x, float y, float worldWidth, float worldHeight, String color) {
        float overX = Math.max(0, x + size - worldWidth);
        float overY = Math.max(0, y + size - worldHeight);
        GameApp.drawRect(x, y, size, size, color);
        if (overX > 0) {
            GameApp.drawRect(0, y, overX, size - overY, color);
        }
        if (overY > 0) {
            GameApp.drawRect(x, 0, size - overX, overY, color);
        }
        if (overX > 0 && overY > 0) {
            GameApp.drawRect(0, 0, overX, overY, color);
        }
    }
}

