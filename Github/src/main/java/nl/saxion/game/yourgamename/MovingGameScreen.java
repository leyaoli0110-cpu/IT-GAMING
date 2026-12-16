package nl.saxion.game.yourgamename;

import com.badlogic.gdx.Input;
import nl.saxion.gameapp.GameApp;
import java.util.ArrayList;

// Connect Leyao's movement tasks to the original B07 screen.
// "extends" lets this screen reuse B07 without editing its file.
public class MovingGameScreen extends YourGameScreen {
    SnakeMovement movement;
    private boolean firstFrame;
    // B23: Becomes false when the player's head touches the enemy's body.
    private boolean playerAlive;
    static final int STARTING_COINS = 3;
    ArrayList<Coin> coins;
    EnemySnake enemy;
    Boss boss;
    int level = 1;
    int defeatedEnemies = 0;
    static final int FINAL_LEVEL = 3;

    @Override
    public void show() {
        // B07: Let the original screen create the head and three body parts.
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
        defeatedEnemies = 0;
        GameApp.addFont("hud", "fonts/basic.ttf", 36);

        // Start movement and body following from the centred positions.
        // Calling show again also starts a fresh movement route.
        movement = new SnakeMovement(headX, headY, size, body);

        // B13: The snake is in place, so we can now find empty squares for the coins.
        coins = Coin.spawn(STARTING_COINS, getWorldWidth(), getWorldHeight(), size, headX, headY, body);
        enemy = new EnemySnake(300,100,size);
        if (level == FINAL_LEVEL) {
            boss = new Boss(700, 300, size * 3);
        }
    }

    @Override
    public boolean keyDown(int key) {
        // B05: W, A, S and D steer the snake. B06 checks whether the turn is allowed.
        switch (key) {
            case Input.Keys.W -> movement.requestDirection("up");
            case Input.Keys.A -> movement.requestDirection("left");
            case Input.Keys.S -> movement.requestDirection("down");
            case Input.Keys.D -> movement.requestDirection("right");
            case Input.Keys.ESCAPE -> GameApp.switchScreen("MainMenu");
            default -> { return super.keyDown(key); }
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
        // B20: The enemy speeds up over 30 seconds. Going through a wall
        // sets its speed back to the start.
        boolean playerCrossedWall = movement.headX < 0 || movement.headX >= width
                || movement.headY < 0 || movement.headY >= height;
        if (playerCrossedWall && enemy.isAlive()) {
            enemy.resetSpeed();
        }
        // B11: Put each square back inside the map before B07 draws it.
        movement.wrapToWorld(width, height);
        headX = movement.headX;
        headY = movement.headY;

        // B20: The enemy moves by itself towards the player's head.
        enemy.update(delta, headX, headY, width, height);
        if (enemy.isAlive() && playerAlive) {
            SnakeCollision.BattleResult result = SnakeCollision.resolveBattle(
                    enemy.otherHeadTouchesBody(headX, headY, size),
                    enemy.headTouchesBody(body));
            if (result == SnakeCollision.BattleResult.PLAYER_WINS) {
                // B21: The enemy's head touched the player's body.
                enemy.die();
                enemyDefeated();
            } else if (result == SnakeCollision.BattleResult.ENEMY_WINS) {
                // B23: The player's head touched the enemy's body.
                playerAlive = false;
                playerLost();
            }
        }

        // B07: Use the original screen to draw the updated head and body.
        super.render(delta);

        GameApp.startShapeRenderingFilled();
        // B23: After a loss the player's snake is no longer drawn.
        if (playerAlive) {
            boolean bodyCrossesEdge = false;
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
        // B18/B20: Draw the enemy snake until it is defeated.
        enemy.draw(width, height);

        // B33: Draw the boss as a big purple square.
        if (boss != null) {
            boss.draw();
        }
        GameApp.endShapeRendering();
        GameApp.startSpriteRendering();
        // B22: Start at x = 20, the left margin of the Coins counter, so the whole
        // text stays on screen. drawText uses the bottom-left corner, so subtract
        // half the text height to keep the text on the same line as before.
        String defeatedText = "Enemies defeated: " + defeatedEnemies;
        float defeatedY = getWorldHeight() - 80 - GameApp.getTextHeight("hud", defeatedText) / 2;
        GameApp.drawText("hud", defeatedText, 20, defeatedY, "white");
        GameApp.endSpriteRendering();
    }

    @Override
    public void hide() {

        GameApp.disposeFont("hud");
    }
    // B22: Call this when an enemy is defeated (B21).
    void enemyDefeated() {
        defeatedEnemies++;
    }

    // B23: Called once when the player loses. LevelScreen opens Game Over.
    void playerLost() {
    }

    // B23: Tells B07 to stop drawing the player after a loss.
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
