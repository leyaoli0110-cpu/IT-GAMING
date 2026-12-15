package nl.saxion.game.yourgamename;

import nl.saxion.gameapp.GameApp;

import java.util.ArrayList;

// Connect Leyao's movement tasks to the original B07 screen.
// "extends" lets this screen reuse B07 without editing its file.
public class MovingGameScreen extends YourGameScreen {
    SnakeMovement movement;
    private boolean firstFrame;
    private boolean playerAlive;
    static final int STARTING_COINS = 3;
    ArrayList<Coin> coins;
    EnemySnake enemy;

    @Override
    public void show() {
        // B07: Let the original screen create the head and five body parts.
        super.show();

        // B02: B07 draws squares from their bottom-left corner.
        // Shift the whole snake so the centre of its head starts at the screen centre.
        headX -= size / 2f;
        headY -= size / 2f;
        for (BodyPart part : body) {
            part.x -= size / 2f;
            part.y -= size / 2f;
        }

        firstFrame = true;
        playerAlive = true;

        // Start movement and body following from the centred positions.
        // Calling show again also starts a fresh movement route.
        movement = new SnakeMovement(headX, headY, size, body);

        // B13: The snake is in place, so we can now find empty squares for the coins.
        coins = Coin.spawn(STARTING_COINS, getWorldWidth(), getWorldHeight(), size,
                headX, headY, body);
        enemy = new EnemySnake(300, 100, size);
    }

    @Override
    public boolean keyTyped(char character) {
        switch (Character.toLowerCase(character)) {
            case 'w' -> movement.requestDirection("up");
            case 'a' -> movement.requestDirection("left");
            case 's' -> movement.requestDirection("down");
            case 'd' -> movement.requestDirection("right");
            default -> { return super.keyTyped(character); }
        }
        return true;
    }

    @Override
    public void render(float delta) {
        float width = getWorldWidth();
        float height = getWorldHeight();
        // B08/B09: Move the head and body along the same route.
        // Show the centred starting position before the first movement update.
        if (firstFrame) {
            firstFrame = false;
        } else if (playerAlive) {
            // B14: Only the head collects coins. Remove them before drawing this frame.
            movement.update(delta, (fromX, fromY, toX, toY) ->
                    Coin.collectAlong(coins, fromX, fromY, toX, toY, size, width, height));
        }
        boolean playerCrossedWall = movement.headX < 0 || movement.headX >= width
                || movement.headY < 0 || movement.headY >= height;
        if (playerCrossedWall && enemy.isAlive()) {
            enemy.resetSpeed();
        }
        // B11: Put each square back inside the map before B07 draws it.
        movement.wrapToWorld(width, height);
        headX = movement.headX;
        headY = movement.headY;

        enemy.update(delta, headX, headY, width, height);
        if (enemy.isAlive()) {
            SnakeCollision.BattleResult result = SnakeCollision.resolveBattle(
                    enemy.otherHeadTouchesBody(headX, headY, size),
                    enemy.headTouchesBody(body));
            if (result == SnakeCollision.BattleResult.PLAYER_WINS) {
                enemy.die();
            } else if (result == SnakeCollision.BattleResult.ENEMY_WINS) {
                playerAlive = false;
            }
        }

        // B07: Use the original screen to draw the updated head and body.
        super.render(delta);

        GameApp.startShapeRenderingFilled();
        boolean bodyCrossesEdge = false;
        if (playerAlive) {
            for (BodyPart part : body) {
                if (drawAcrossEdge(part.x, part.y, width, height, "green-700")) {
                    bodyCrossesEdge = true;
                }
            }
            // B10: A wrapped body part can cover the head that B07 just drew.
            if (bodyCrossesEdge) {
                GameApp.drawRect(headX, headY, size, size, "green-500");
            }
            drawAcrossEdge(headX, headY, width, height, "green-500");
        }

        // B12: Keep the coins visible above the snake.
        for (Coin coin : coins) {
            coin.draw(size);
        }
        enemy.draw(width, height);
        GameApp.endShapeRendering();
    }

    @Override
    protected boolean isPlayerAlive() {
        return playerAlive;
    }

    // B11: If part of a square is outside the map, draw that part on the other side.
    private boolean drawAcrossEdge(float x, float y, float width, float height, String color) {
        float overX = Math.max(0, x + size - width);
        float overY = Math.max(0, y + size - height);
        if (overX > 0) {
            GameApp.drawRect(0, y, overX, size - overY, color);
        }
        if (overY > 0) {
            GameApp.drawRect(x, 0, size - overX, overY, color);
        }
        if (overX > 0 && overY > 0) {
            GameApp.drawRect(0, 0, overX, overY, color);
        }
        return overX > 0 || overY > 0;
    }
}
