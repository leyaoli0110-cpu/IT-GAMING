package nl.saxion.game;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import nl.saxion.gameapp.GameApp;

public class ExitEnabledMenu extends MainMenu {
    private final Rectangle exitArea = new Rectangle();

    @Override
    public void show() {
        super.show();
        // Match the orange button drawn by MainMenu.positionButtons().
        exitArea.set(getWorldWidth() / 2f - 100, getWorldHeight() / 2f - 100, 200, 55);
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        if (button == Input.Buttons.LEFT) {
            // Convert this click to menu coordinates, including after a window resize.
            Vector2 click = getViewport().unproject(new Vector2(screenX, screenY));
            if (exitArea.contains(click.x, click.y)) {
                GameApp.quit();
                return true;
            }
        }
        return super.touchDown(screenX, screenY, pointer, button);
    }
}
