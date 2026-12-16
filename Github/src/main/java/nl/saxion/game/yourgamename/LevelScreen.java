package nl.saxion.game.yourgamename;

import java.util.List;
import com.badlogic.gdx.graphics.Color;
import nl.saxion.gameapp.GameApp;

public class LevelScreen extends GrowthGameScreen {
    public static final String NAME = "WorldMovementParmida";
    static final String HUD = "level-label";
    private LevelProgress current;
    private LevelProgress next;
    private List<Coin> startingCoins;
    private List<GrowthItem> startingFood;
    private float elapsed;

    public LevelProgress progress() {
        return current;
    }

    // The level loader can supply its number and the coins carried into it.
    public void startLevel(int number, int entryCoins) {
        next = new LevelProgress(number, entryCoins);
        GameApp.switchScreen(NAME);
    }

    @Override
    public void show() {
        LevelProgress upcoming = next == null ? new LevelProgress(1, 0) : next;
        next = null;
        // B34. MovingGameScreen.show reads this number to decide about the boss,
        // so it has to be set before super.show runs.
        level = upcoming.number;
        // B26. This also rebuilds the body, route, direction and first-frame flag.
        super.show();
        current = upcoming;
        if (current.isLost()) {
            current.restart();
            // The original movement holds a reference to growthItems, so refill
            // the list in place. Both pickup types have immutable coordinates.
            coins.clear();
            coins.addAll(startingCoins);
            growthItems.clear();
            growthItems.addAll(startingFood);
        } else {
            keepPickupsBelowHud();
            startingCoins = List.copyOf(coins);
            startingFood = List.copyOf(growthItems);
        }
        coinsCollected = current.entryCoins;
        elapsed = 0;
        GameApp.addFont(HUD, "fonts/basic.ttf", 33);
    }

    // Reserve the two top rows for the coin counter, target and portal icon.
    private void keepPickupsBelowHud() {
        float height = getWorldHeight() - 2 * size;
        if (coins.stream().noneMatch(c -> c.y >= height)
                && growthItems.stream().noneMatch(f -> f.y >= height)) return;
        coins = Coin.spawn(STARTING_COINS, getWorldWidth(), height, size, headX, headY, body);
        growthItems.clear();
        growthItems.addAll(GrowthItem.spawn(STARTING_GROWTH_ITEMS, getWorldWidth(), height,
                size, headX, headY, body, coins));
    }

    // B25. Called by the collision code as soon as the player loses (B23).
    @Override
    public void playerLost() {
        if (current.isLost() || GameApp.getCurrentScreen() != this) return;
        current.lose();
        GameApp.switchScreen(GameOverScreen.NAME);
    }

    // B21. Called by the collision code once per defeated enemy. B22 shows the
    // count, and the level progress counts it towards the target.
    @Override
    void enemyDefeated() {
        super.enemyDefeated();
        current.enemyDefeated();
    }

    void restartLevel() {
        if (!current.isLost()) return;
        next = current;
        GameApp.switchScreen(NAME);
    }

    @Override
    public void render(float delta) {
        if (current.isLost()) return;
        super.render(delta);
        if (current.isLost()) return;
        elapsed += delta;
        // B27/B28. A small portal icon accompanies the target in the HUD.
        // World placement and entry belong to the separate portal-opening task.
        String label = "Level " + current.number + "    Target: " + current.target;
        float x = getWorldWidth() - COUNTER_MARGIN - GameApp.getTextWidth(HUD, label);
        float y = getWorldHeight() - 44;
        GameApp.startShapeRenderingFilled();
        Portal.draw(x - 35, y, 48, elapsed);
        GameApp.endShapeRendering();
        GameApp.startSpriteRendering();
        GameApp.drawText(HUD, label, x, y - GameApp.getTextHeight(HUD, label) / 2, Color.WHITE);
        GameApp.endSpriteRendering();
    }

    @Override
    public void hide() {
        super.hide();
        GameApp.disposeFont(HUD);
    }
}
