package nl.saxion.game.yourgamename;

import java.util.ArrayList;

// B17: The team's SnakeMovement, plus growing when the head eats a growth item.
// "extends" adds this without editing SnakeMovement.java.
public class GrowingSnakeMovement extends SnakeMovement {
    private final ArrayList<GrowthItem> growthItems;
    private final float worldWidth;
    private final float worldHeight;

    // Items eaten during the current update. Their segments are added after the move.
    private int eatenThisUpdate = 0;

    public GrowingSnakeMovement(float startX, float startY, float size, ArrayList<BodyPart> body,
                                ArrayList<GrowthItem> growthItems,
                                float worldWidth, float worldHeight) {
        super(startX, startY, size, body);
        if (growthItems == null) {
            throw new IllegalArgumentException("Create the growth item list before creating movement.");
        }
        this.growthItems = growthItems;
        this.worldWidth = worldWidth;
        this.worldHeight = worldHeight;
    }

    @Override
    void update(float delta, HeadSlide slide) {
        eatenThisUpdate = 0;

        // SnakeMovement reports every straight part of the head's slide.
        // Pass it on to the caller first (B14 coins), then check the growth items.
        super.update(delta, (fromX, fromY, toX, toY) -> {
            if (slide != null) {
                slide.check(fromX, fromY, toX, toY);
            }
            eatenThisUpdate += GrowthItem.eatAlong(growthItems, fromX, fromY, toX, toY,
                    size, worldWidth, worldHeight);
        });

        // Grow only after the move has finished, so the route is not changed mid-step.
        for (int i = 0; i < eatenThisUpdate; i++) {
            addSegment();
        }
    }

    // B17: Add one body segment at the end of the tail.
    void addSegment() {
        // The last saved square is the one the tail is leaving right now.
        BodyPart tailSquare = path.get(path.size() - 1);

        // Save that square once more for the new segment. On the next full step
        // B08 moves the old tail forward and the new segment stays one square behind it.
        BodyPart savedSquare = new BodyPart();
        savedSquare.x = tailSquare.x;
        savedSquare.y = tailSquare.y;
        path.add(savedSquare);

        // The new segment waits on that square until the tail has left it.
        BodyPart segment = new BodyPart();
        segment.x = tailSquare.x;
        segment.y = tailSquare.y;
        body.add(segment);
    }
}
