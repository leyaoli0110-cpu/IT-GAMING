package nl.saxion.game.yourgamename;

import nl.saxion.gameapp.GameApp;
import java.util.ArrayList;

// B15-B17 on top of the B02-B14 game.
// "extends" lets this screen reuse MovingGameScreen without editing its file.
public class GrowthGameScreen extends MovingGameScreen {
    static final int STARTING_GROWTH_ITEMS = 3;
    static final String COUNTER_FONT = "coin-counter";
    static final float COUNTER_FONT_SIZE = 48;
    // Distance from the left and top edges of the map to the counter text.
    static final float COUNTER_MARGIN = 20;

    ArrayList<GrowthItem> growthItems;
    int coinsCollected;

    @Override
    public void show() {
        // B02-B14: Create the snake, its movement and the coins.
        super.show();

        // B15: Every new game starts counting from zero.
        coinsCollected = 0;
        GameApp.addFont(COUNTER_FONT, "fonts/basic.ttf", COUNTER_FONT_SIZE);

        // B16: The snake and the coins are in place, so we can now find
        // free squares for the growth items.
        growthItems = GrowthItem.spawn(STARTING_GROWTH_ITEMS, getWorldWidth(), getWorldHeight(),
                size, headX, headY, body, coins);

        // B17: Use the movement that also eats growth items.
        // The snake has not moved yet, so it starts from the same positions.
        movement = new GrowingSnakeMovement(headX, headY, size, body,
                growthItems, getWorldWidth(), getWorldHeight());
    }

    @Override
    public void render(float delta) {
        // B15: B14 removes a collected coin from the list while super.render runs.
        // The number of coins that disappeared is the number collected in this frame.
        int coinsBefore = coins.size();
        super.render(delta);
        coinsCollected += coinsBefore - coins.size();

        // B16: Draw the growth items that have not been eaten yet.
        GameApp.startShapeRenderingFilled();
        for (GrowthItem item : growthItems) {
            item.draw(size);
        }
        GameApp.endShapeRendering();

        // B15: Draw the counter last so it stays readable in the top-left corner.
        // drawText places the bottom-left corner of the text, so subtract its height.
        String counterText = "Coins: " + coinsCollected;
        float textY = getWorldHeight() - COUNTER_MARGIN
                - GameApp.getTextHeight(COUNTER_FONT, counterText);
        GameApp.startSpriteRendering();
        GameApp.drawText(COUNTER_FONT, counterText, COUNTER_MARGIN, textY, "white");
        GameApp.endSpriteRendering();
    }

    @Override
    public void hide() {
        super.hide();
        GameApp.disposeFont(COUNTER_FONT);
    }
}
