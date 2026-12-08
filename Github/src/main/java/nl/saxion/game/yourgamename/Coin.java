package nl.saxion.game.yourgamename;

import nl.saxion.gameapp.GameApp;
import java.util.ArrayList;
import java.util.Collections;

public class Coin {
    private static final float RADIUS_FRACTION = 0.32f;

    // Store the bottom-left corner of the coin's map square.
    final float x;
    final float y;

    Coin(float x, float y) {
        this.x = x;
        this.y = y;
    }

    // B12: Draw a gold coin in the middle of its square.
    void draw(float size) {
        float centerX = x + size / 2;
        float centerY = y + size / 2;
        GameApp.drawCircle(centerX, centerY, size * RADIUS_FRACTION, "amber-500");
        GameApp.drawCircle(centerX, centerY, size * 0.24f, "yellow-300");
        GameApp.drawRectCentered(centerX, centerY, size * 0.08f, size * 0.28f, "amber-500");
    }

    // B14: Check the whole strip covered by the head during one straight slide.
    // This also catches coins the head passes between two frames.
    static void collectAlong(ArrayList<Coin> coins, float fromX, float fromY,
                             float toX, float toY, float size, float width, float height) {
        float left = Math.min(fromX, toX);
        float right = Math.max(fromX, toX) + size;
        float bottom = Math.min(fromY, toY);
        float top = Math.max(fromY, toY) + size;
        float radius = size * RADIUS_FRACTION;

        for (int i = coins.size() - 1; i >= 0; i--) {
            Coin coin = coins.get(i);
            float dx = wrappedGap(coin.x + size / 2f, left, right, width);
            float dy = wrappedGap(coin.y + size / 2f, bottom, top, height);
            // The nearest point on the strip must touch the visible gold circle.
            if (dx * dx + dy * dy <= radius * radius) {
                coins.remove(i);
            }
        }
    }

    // B11/B14: Find the shortest gap, including the copy across the screen edge.
    private static float wrappedGap(float point, float low, float high, float worldSize) {
        float offset = (point - low) % worldSize;
        if (offset < 0) offset += worldSize;
        float gapAfter = offset - (high - low);
        float gapBefore = worldSize - offset;
        return Math.max(0, Math.min(gapAfter, gapBefore));
    }

    // B13: Choose different free squares when the game starts.
    static ArrayList<Coin> spawn(int count, float worldWidth, float worldHeight, float size,
                                 float headX, float headY, ArrayList<BodyPart> body) {
        if (!Float.isFinite(size) || size <= 0) {
            throw new IllegalArgumentException("The square size must be finite and positive.");
        }
        ArrayList<Coin> freeSpots = new ArrayList<>();
        int columns = (int) (worldWidth / size);
        int rows = (int) (worldHeight / size);

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < columns; col++) {
                Coin spot = new Coin(col * size, row * size);
                if (spot.isFree(size, headX, headY, body)) {
                    freeSpots.add(spot);
                }
            }
        }

        // Each square appears once. If space is tight, use only what's free.
        Collections.shuffle(freeSpots);
        ArrayList<Coin> coins = new ArrayList<>();
        for (int i = 0; i < count && i < freeSpots.size(); i++) {
            coins.add(freeSpots.get(i));
        }
        return coins;
    }

    private boolean isFree(float size, float headX, float headY, ArrayList<BodyPart> body) {
        // A sliding snake can cover parts of two squares, so check the full rectangles.
        if (GameApp.rectOverlap(x, y, size, size, headX, headY, size, size)) {
            return false;
        }
        for (BodyPart part : body) {
            if (GameApp.rectOverlap(x, y, size, size, part.x, part.y, size, size)) {
                return false;
            }
        }
        return true;
    }
}
