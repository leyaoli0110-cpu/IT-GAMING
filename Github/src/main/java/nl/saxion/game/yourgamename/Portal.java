package nl.saxion.game.yourgamename;

import com.badlogic.gdx.graphics.Color;
import nl.saxion.gameapp.GameApp;

// B28. Draw inside a filled-shape pass. All coordinates are in world units.
public final class Portal {
    private static final Color SHADOW = Color.valueOf("20133F");
    private static final Color CORE = Color.valueOf("0B1028");
    private static final Color[] RING = {
        Color.valueOf("5143BE"), Color.valueOf("9366FC"), Color.valueOf("CEA5FF"),
        Color.valueOf("F1FFFF"), Color.valueOf("68F9ED"), Color.valueOf("179ED3")
    };

    private Portal() { }

    public static void draw(float x, float y, float diameter, float seconds) {
        float unit = diameter / 24;
        GameApp.drawCircle(x, y, 11 * unit, 32, SHADOW);
        GameApp.drawCircle(x, y, 8 * unit, 32, CORE);

        // Three trails curve into the centre. Stepped coordinates give the
        // portal the same square edges as the snake at any display size.
        for (int arm = 0; arm < 3; arm++) {
            double angle = seconds * 1.6 + arm * (2 * Math.PI / 3);
            for (int step = 0; step < 16; step++) {
                double a = angle + step * 0.16;
                double radius = 4 + step * 0.39;
                float px = x + Math.round(Math.cos(a) * radius) * unit;
                float py = y + Math.round(Math.sin(a) * radius) * unit;
                float side = unit * (step < 5 ? 2 : 3);
                GameApp.drawRectCentered(px, py, side, side, RING[step / 3]);
            }
        }
        float pulse = (float) Math.sin(seconds * 4);
        GameApp.drawRectCentered(x, y, unit, (3 + pulse) * unit, RING[4]);
        GameApp.drawRectCentered(x, y, (3 + pulse) * unit, unit, RING[3]);
    }
}
