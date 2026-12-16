package nl.saxion.game.yourgamename;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import nl.saxion.gameapp.GameApp;
import nl.saxion.gameapp.screens.ScalableGameScreen;

// B25. Only this screen receives input while the current attempt is over.
public class GameOverScreen extends ScalableGameScreen {
    public static final String NAME = "GameOver";
    private static final String TITLE = "over-title";
    private static final String LABEL = "over-label";
    private static final Color NIGHT = Color.valueOf("0C0D25");
    private static final Color PANEL = Color.valueOf("282A50");
    private static final Color EDGE = Color.valueOf("474776");
    private static final Color GOLD = Color.valueOf("FFDA69");
    private static final Color MINT = Color.valueOf("61F0A6");
    private static final Color LILAC = Color.valueOf("C2C5F9");
    private static final Color PINK = Color.valueOf("FA537B");

    private final LevelScreen game;
    private final Rectangle restart = new Rectangle(418, 233, 444, 80);
    private final Rectangle menu = new Rectangle(418, 142, 258, 62);
    private final Rectangle exit = new Rectangle(696, 142, 166, 62);
    private String result;

    public GameOverScreen(LevelScreen game) {
        super(1280, 720);
        this.game = game;
    }

    @Override
    public void show() {
        LevelProgress level = game.progress();
        result = "LEVEL " + level.number + "     /     COINS " + game.coinsCollected
                + "     /     DEFEATED " + level.defeated() + " OF " + level.target;
        GameApp.addFont(TITLE, "fonts/basic.ttf", 110);
        GameApp.addFont(LABEL, "fonts/basic.ttf", 32);
    }

    @Override
    public void render(float delta) {
        super.render(delta);
        GameApp.clearScreen(NIGHT);
        GameApp.startShapeRenderingFilled();
        // A small fixed star field keeps the text area clear.
        for (int i = 0; i < 95; i++) {
            int x = (97 * i + 23) % 1280;
            int y = (i * i * 7 + 37 * i + 29) % 720;
            if (x > 305 && x < 975 && y > 95 && y < 650) continue;
            int s = 2 + i % 4;
            GameApp.drawRect(x, y, s, s, i % 5 == 0 ? LILAC : EDGE);
        }
        drawSnake();
        button(restart, GOLD, MINT);
        button(menu, PANEL, EDGE);
        button(exit, PANEL, EDGE);
        GameApp.endShapeRendering();

        GameApp.startSpriteRendering();
        text(TITLE, "GAME OVER", 640, 439, EDGE);
        text(TITLE, "GAME OVER", 640, 447, Color.WHITE);
        text(LABEL, result, 640, 363, LILAC);
        label(restart, "RESTART   [R]", NIGHT);
        label(menu, "MAIN MENU   [M]", Color.WHITE);
        label(exit, "EXIT   [X]", Color.WHITE);
        GameApp.endSpriteRendering();
    }

    private void drawSnake() {
        // Pixel snake with crossed eyes and a forked tongue.
        GameApp.drawRect(570, 540, 140, 80, MINT);
        GameApp.drawRect(580, 530, 120, 100, MINT);
        GameApp.drawRect(580, 530, 120, 12, "green-600");
        for (int eye : new int[]{593, 659}) {
            for (int i = 0; i < 5; i++) {
                GameApp.drawRect(eye + i * 6, 572 + i * 6, 8, 8, NIGHT);
                GameApp.drawRect(eye + i * 6, 596 - i * 6, 8, 8, NIGHT);
            }
        }
        GameApp.drawRect(634, 518, 12, 24, PINK);
        GameApp.drawRect(628, 512, 10, 9, PINK);
        GameApp.drawRect(642, 512, 10, 9, PINK);
    }

    private void button(Rectangle r, Color normal, Color hover) {
        Color fill = r.contains(getMouseX(), getMouseY()) ? hover : normal;
        GameApp.drawRect(r.x, r.y - 6, r.width, r.height, EDGE);
        GameApp.drawRect(r.x, r.y, r.width, r.height, fill);
    }

    private void label(Rectangle r, String value, Color color) {
        text(LABEL, value, r.x + r.width / 2, r.y + r.height / 2, color);
    }

    private void text(String font, String value, float x, float y, Color color) {
        float left = x - GameApp.getTextWidth(font, value) / 2;
        float bottom = y - GameApp.getTextHeight(font, value) / 2;
        GameApp.drawText(font, value, left, bottom, color);
    }

    @Override
    public boolean touchDown(int x, int y, int pointer, int button) {
        if (button != Input.Buttons.LEFT) return false;
        Vector2 click = getViewport().unproject(new Vector2(x, y));
        if (restart.contains(click)) game.restartLevel();
        else if (menu.contains(click)) GameApp.switchScreen("MainMenu");
        else if (exit.contains(click)) GameApp.quit();
        else return false;
        return true;
    }

    @Override
    public boolean keyDown(int key) {
        switch (key) {
            case Input.Keys.R, Input.Keys.ENTER -> game.restartLevel();
            case Input.Keys.M -> GameApp.switchScreen("MainMenu");
            case Input.Keys.X -> GameApp.quit();
            default -> { return false; }
        }
        return true;
    }

    @Override
    public void hide() {
        GameApp.disposeFont(TITLE);
        GameApp.disposeFont(LABEL);
    }
}
