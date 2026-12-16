package nl.saxion.game.yourgamename;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import nl.saxion.gameapp.GameApp;

// Only used by --demo. A fixed hazard and a few keys give quick loss and
// defeat events for testing. This does not change the normal game.
public class PracticeScreen extends LevelScreen {
    private float hazardX;
    private float hazardY;
    private boolean preview;
    private float previewTime;

    @Override
    public void show() {
        super.show();
        preview = false;
        hazardY = headY;
        hazardX = headX + 10 * size;
        // Keep the example hazard clear of pickups, including after a retry.
        while (hazardX + size < getWorldWidth() && occupied()) hazardX += size;
        if (hazardX + size >= getWorldWidth()) {
            hazardX = headX - 6 * size;
            while (occupied()) hazardX -= size;
        }
    }

    private boolean occupied() {
        for (Coin coin : coins) {
            if (Math.abs(coin.x - hazardX) < size && Math.abs(coin.y - hazardY) < size) return true;
        }
        for (GrowthItem food : growthItems) {
            if (Math.abs(food.x - hazardX) < size && Math.abs(food.y - hazardY) < size) return true;
        }
        return false;
    }

    @Override
    public void render(float delta) {
        super.render(preview ? 0 : delta);
        if (preview) {
            previewTime += delta;
            GameApp.clearScreen("slate-950");
            GameApp.startShapeRenderingFilled();
            Portal.draw(640, 396, 320, previewTime);
            GameApp.endShapeRendering();
            GameApp.startSpriteRendering();
            GameApp.drawTextHorizontallyCentered(HUD,
                    "PORTAL PREVIEW    /    P to resume", 640, 155, Color.WHITE);
            GameApp.endSpriteRendering();
            return;
        }
        GameApp.startShapeRenderingFilled();
        GameApp.drawRect(hazardX, hazardY, size, size, "red-500");
        for (int i = 0; i < 5; i++) {
            GameApp.drawRect(hazardX + 7 + 5*i, hazardY + 7 + 5*i, 6, 6, Color.WHITE);
            GameApp.drawRect(hazardX + 7 + 5*i, hazardY + 27 - 5*i, 6, 6, Color.WHITE);
        }
        GameApp.endShapeRendering();
        GameApp.startSpriteRendering();
        GameApp.drawTextHorizontallyCentered(HUD,
                "DEMO    1-3 Level    E Defeats: " + progress().defeated()
                        + "    L Lose    P Portal", 570, 691, Color.LIGHT_GRAY);
        GameApp.endSpriteRendering();
        if (GameApp.rectOverlap(headX, headY, size, size, hazardX, hazardY, size, size)) {
            playerLost();
        }
    }

    @Override
    public boolean keyDown(int key) {
        if (key == Input.Keys.P) {
            preview = !preview;
            return true;
        }
        if (preview) return true;
        if (key == Input.Keys.E) {
            // Counts like a real defeat, so the B22 counter goes up as well.
            enemyDefeated();
            return true;
        }
        if (key == Input.Keys.L) {
            playerLost();
            return true;
        }
        if (key >= Input.Keys.NUM_1 && key <= Input.Keys.NUM_3) {
            startLevel(key - Input.Keys.NUM_1 + 1, coinsCollected);
            return true;
        }
        return super.keyDown(key);
    }
}
