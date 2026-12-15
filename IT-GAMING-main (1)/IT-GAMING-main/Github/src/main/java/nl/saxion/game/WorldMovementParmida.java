package nl.saxion.game;

import com.badlogic.gdx.Input;
import nl.saxion.gameapp.GameApp;
import nl.saxion.gameapp.screens.ScalableGameScreen;

public class WorldMovementParmida extends ScalableGameScreen {
    String randomBoxColor = "violet-500";
    String randomBackgroundColor = "black";
    WorldBoxParmida centeredBox = new WorldBoxParmida();
    float headX = 640;
    float headY = 360;
    String direction = "right";

    public WorldMovementParmida() {
        super(1280, 720);
    }

    public WorldMovementParmida(int i, int i1) {
        super(i, i1);
    }

    @Override
    public void show() {
        GameApp.addColor("snake-green", 0, 200, 0);
        randomBoxColor = "snake-green";
        centeredBox.width = 40;
        centeredBox.height = 40;
    }

    @Override
    public void render(float delta) {
        super.render(delta);
        float speed = 100 * delta;

        if (GameApp.isKeyJustPressed(Input.Keys.W)) {
            direction = "up";
        } else if (GameApp.isKeyJustPressed(Input.Keys.A)) {
            direction = "left";
        } else if (GameApp.isKeyJustPressed(Input.Keys.S)) {
            direction = "down";
        } else if (GameApp.isKeyJustPressed(Input.Keys.D)) {
            direction = "right";
        }

        if (direction.equals("up")) {
            headY += speed;
        } else if (direction.equals("down")) {
            headY -= speed;
        } else if (direction.equals("left")) {
            headX -= speed;
        } else if (direction.equals("right")) {
            headX += speed;
        }

        if (headX > 1280) {
            headX = 0;
        } else if (headX < 0) {
            headX = 1280;
        }

        if (headY > 720) {
            headY = 0;
        } else if (headY < 0) {
            headY = 720;
        }

        // Draw elements
        GameApp.clearScreen(randomBackgroundColor);
        GameApp.startShapeRenderingFilled();
        GameApp.drawRect(headX, headY, centeredBox.width, centeredBox.height, randomBoxColor);
        GameApp.endShapeRendering();

    }

    private String getRandomColor() {
        int randomIndex = (int) GameApp.random(0, GameApp.getAllColors().length - 1);
        return GameApp.getAllColors()[randomIndex];
    }

    @Override
    public void hide() {

    }
}