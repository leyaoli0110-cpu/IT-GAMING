package nl.saxion.game;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import nl.saxion.gameapp.GameApp;
import nl.saxion.gameapp.screens.ScalableGameScreen;

public class MainMenu extends ScalableGameScreen {

    private Texture background;
    private Music music;
    private SpriteBatch batch;
    private ShapeRenderer shapes;
    private final Rectangle startButton = new Rectangle();
    private final Rectangle exitButton = new Rectangle();
    private String message = "";

    public MainMenu() {
        super(800, 600);
    }

    @Override
    public void show() {
        loadAssets();
        loadFonts();
        createRenderers();
        positionButtons();
    }

    // THIS WILL NEED TO CHANGE - I USED AI FOR THIS I COULDNT GET THE audio/textures RIGHT (1/3)!!!!!
    private void loadAssets() {
        background = new Texture(Gdx.files.internal("textures/SnakeGameMenuBackround.jpg"));
        music = Gdx.audio.newMusic(Gdx.files.internal("audio/MenuTheme.mp3"));
        music.setLooping(true);
        music.play();
    }

    private void loadFonts() {
        GameApp.addFont("menu-title", "fonts/basic.ttf", 36);
        GameApp.addFont("menu-label", "fonts/basic.ttf", 20);
    }

    private void createRenderers() {
        batch = new SpriteBatch();
        shapes = new ShapeRenderer();
    }

    private void positionButtons() {
        float centerX = getWorldWidth() / 2f, centerY = getWorldHeight() / 2f;
        startButton.set(centerX - 100, centerY - 20, 200, 55);
        exitButton.set(centerX - 100, centerY - 100, 200, 55);
    }

    @Override
    public void render(float delta) {
        super.render(delta);
        handleInput();
        clearScreen();
        drawBackground();
        drawInterface();
    }

    // THIS WILL NEED TO CHANGE - I USED AI FOR THIS I COULDNT GET THE COLLISION RIGHT (2/3)
    public void handleInput() {
        float mX = getMouseX();
        float mY = getMouseY();
        if (GameApp.isButtonPressed(Input.Buttons.LEFT)) {
            if(startButton.contains(mX,mY)){
                GameApp.switchScreen("WorldMovementParmida");
            }

        }
    }
    

    // THIS WILL NEED TO CHANGE - I USED AI FOR THIS I COULDNT GET THE COLLISION RIGHT (3/3)
    private void clearScreen() {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
    }

    private void drawBackground() {
        batch.setProjectionMatrix(getWorldCamera().combined);
        batch.begin();
        batch.draw(background, 0, 0, getWorldWidth(), getWorldHeight());
        batch.end();
    }

    private void drawInterface() {
        drawButton(startButton, Color.WHITE);
        drawButton(exitButton, Color.ORANGE);
        drawLabels();
    }

    private void drawButton(Rectangle button, Color color) {
        shapes.setProjectionMatrix(getWorldCamera().combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(color);
        shapes.rect(button.x, button.y, button.width, button.height);
        shapes.end();
    }

    private void drawLabels() {
        GameApp.startSpriteRendering();
        drawTitle();
        drawButtonLabels();
        drawMessage();
        GameApp.endSpriteRendering();
    }

    private void drawTitle() {
        drawText("menu-title", "SNAKEMAN", getWorldWidth() / 2f, getWorldHeight() * 0.66f,Color.YELLOW);
    }

    private void drawButtonLabels() {
        drawText("menu-label", "START GAME", startButton.x + startButton.width / 2f, startButton.y + 20,Color.ORANGE);
        drawText("menu-label", "EXIT (please dont)", exitButton.x + exitButton.width / 2f, exitButton.y + 20, Color.WHITE);
    }

    private void drawMessage() {
        if (!message.isEmpty()) drawText("menu-label", message, getWorldWidth() / 2f, exitButton.y - 30, Color.BLACK);
    }

    private void drawText(String font, String text, float x, float y, Color color) {
        GameApp.drawTextHorizontallyCentered(font, text, x, y, color);
    }

    @Override
    public void hide() {
        music.stop();
        GameApp.disposeFont("menu-title");
        GameApp.disposeFont("menu-label");
    }

    @Override
    public void dispose() {
        background.dispose();
        music.dispose();
        batch.dispose();
        shapes.dispose();
    }
}


