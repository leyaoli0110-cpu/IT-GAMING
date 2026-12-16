package nl.saxion.game.yourgamename;

import nl.saxion.gameapp.GameApp;
import nl.saxion.gameapp.screens.ScalableGameScreen;

import java.util.ArrayList;

public class YourGameScreen extends ScalableGameScreen {
    float size = 40;            // size of one square
    float headX;
    float headY;
    ArrayList<BodyPart> body;

    public YourGameScreen() {
        super(1280, 720);
    }

    @Override
    public void show() {
        // Head in the middle of the screen
        headX = getWorldWidth() / 2;
        headY = getWorldHeight() / 2;

        // B07: three body parts to the left of the head
        body = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            BodyPart part = new BodyPart();
            part.x = headX - i * size;
            part.y = headY;
            body.add(part);
        }
    }

    @Override
    public void render(float delta) {
        super.render(delta);

        GameApp.clearScreen("black");
        GameApp.startShapeRenderingFilled();
        if (isPlayerAlive()) {
            for (BodyPart part : body) {
                GameApp.drawRect(part.x, part.y, size, size, "green-700");   // body
            }
            GameApp.drawRect(headX, headY, size, size, "green-500");          // head
        }
        GameApp.endShapeRendering();
    }

    // B23: A screen with enemies returns false after the player has lost.
    protected boolean isPlayerAlive() {
        return true;
    }

    @Override
    public void hide() {
    }
}