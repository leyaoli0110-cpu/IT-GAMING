package nl.saxion.game.yourgamename;
import nl.saxion.gameapp.GameApp;

public class Boss {
    float x;
    float y;
    float size;

    Boss(float x, float y, float size) {
        this.x = x;
        this.y = y;
        this.size = size;
    }
    void draw() {
        GameApp.drawRect(x, y, size, size, "purple-700");
    }
}
