package nl.saxion.game.yourgamename;

import nl.saxion.gameapp.GameApp;
import java.util.ArrayList;
import java.util.Collections;

// B16/B17: A growth item is the food that makes the snake one segment longer.
public class GrowthItem {
    // The red block is this part of a map square wide and high.
    private static final float BLOCK_FRACTION = 0.6f;

    // Store the bottom-left corner of the item's map square, the same way Coin does.
    final float x;
    final float y;

    GrowthItem(float x, float y) {
        this.x = x;
        this.y = y;
    }

    // B16: Draw a red block with a green leaf in the middle of its square.
    // A coin is a gold circle, so the two differ in both colour and shape.
    void draw(float size) {
        float centerX = x + size / 2;
        float centerY = y + size / 2;
        float block = size * BLOCK_FRACTION;
        GameApp.drawRectCentered(centerX, centerY, block, block, "red-500");
        // A small light spot in the top-left corner of the block.
        GameApp.drawRectCentered(centerX - size * 0.12f, centerY + size * 0.12f,
                size * 0.14f, size * 0.14f, "red-300");
        // The leaf sits on top of the block.
        GameApp.drawRectCentered(centerX + size * 0.08f, centerY + block / 2 + size * 0.07f,
                size * 0.2f, size * 0.14f, "lime-400");
    }

    // B17: Check the whole strip covered by the head during one straight slide,
    // the same way B14 does for coins. This also catches an item the head passes
    // between two frames. Returns how many items the head ate.
    static int eatAlong(ArrayList<GrowthItem> items, float fromX, float fromY,
                        float toX, float toY, float size, float width, float height) {
        float left = Math.min(fromX, toX);
        float right = Math.max(fromX, toX) + size;
        float bottom = Math.min(fromY, toY);
        float top = Math.max(fromY, toY) + size;
        float halfBlock = size * BLOCK_FRACTION / 2f;
        int eaten = 0;

        for (int i = items.size() - 1; i >= 0; i--) {
            GrowthItem item = items.get(i);
            float gapX = wrappedGap(item.x + size / 2f, left, right, width);
            float gapY = wrappedGap(item.y + size / 2f, bottom, top, height);
            // The strip must touch the visible red block, not only enter the square.
            if (gapX <= halfBlock && gapY <= halfBlock) {
                items.remove(i);
                eaten++;
            }
        }
        return eaten;
    }

    // B11/B17: Find the shortest gap, including the copy across the screen edge.
    // Coin has the same helper, but it is private there and Coin.java stays unchanged.
    private static float wrappedGap(float point, float low, float high, float worldSize) {
        float offset = (point - low) % worldSize;
        if (offset < 0) offset += worldSize;
        float gapAfter = offset - (high - low);
        float gapBefore = worldSize - offset;
        return Math.max(0, Math.min(gapAfter, gapBefore));
    }

    // B16: Choose different free squares when the game starts.
    static ArrayList<GrowthItem> spawn(int count, float worldWidth, float worldHeight, float size,
                                       float headX, float headY, ArrayList<BodyPart> body,
                                       ArrayList<Coin> coins) {
        if (!Float.isFinite(size) || size <= 0) {
            throw new IllegalArgumentException("The square size must be finite and positive.");
        }
        ArrayList<GrowthItem> freeSpots = new ArrayList<>();
        int columns = (int) (worldWidth / size);
        int rows = (int) (worldHeight / size);

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < columns; col++) {
                GrowthItem spot = new GrowthItem(col * size, row * size);
                if (spot.isFree(size, headX, headY, body, coins)) {
                    freeSpots.add(spot);
                }
            }
        }

        // Each square appears once. If space is tight, use only what's free.
        Collections.shuffle(freeSpots);
        ArrayList<GrowthItem> items = new ArrayList<>();
        for (int i = 0; i < count && i < freeSpots.size(); i++) {
            items.add(freeSpots.get(i));
        }
        return items;
    }

    // A square is free when the snake does not cover it and no coin lies on it.
    private boolean isFree(float size, float headX, float headY,
                           ArrayList<BodyPart> body, ArrayList<Coin> coins) {
        if (GameApp.rectOverlap(x, y, size, size, headX, headY, size, size)) {
            return false;
        }
        for (BodyPart part : body) {
            if (GameApp.rectOverlap(x, y, size, size, part.x, part.y, size, size)) {
                return false;
            }
        }
        for (Coin coin : coins) {
            if (GameApp.rectOverlap(x, y, size, size, coin.x, coin.y, size, size)) {
                return false;
            }
        }
        return true;
    }
}
