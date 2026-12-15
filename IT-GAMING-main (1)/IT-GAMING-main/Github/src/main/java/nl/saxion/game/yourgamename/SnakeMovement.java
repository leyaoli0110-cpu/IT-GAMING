package nl.saxion.game.yourgamename;

import java.util.ArrayList;

public class SnakeMovement {

    // B03: The snake starts by moving to the right.
    float headX;
    float headY;
    String direction = "right";

    // B04: Speed is measured in game-world pixels per second.
    float moveSpeed = 160f;

    // B06: Keep only one turn waiting for the next square.
    String nextDirection = "";

    float size;
    double progress = 0; // Distance travelled inside the current square.
    ArrayList<BodyPart> body;

    // B08/B09: Grid positions at the last full step. Index 0 is the head.
    // The following entries are the body in order, from the neck to the tail.
    ArrayList<BodyPart> path = new ArrayList<>();

    public SnakeMovement(float startX, float startY, float size,
                         ArrayList<BodyPart> body) {
        if (!Float.isFinite(size) || size <= 0) {
            throw new IllegalArgumentException("The square size must be finite and positive.");
        }
        if (body == null) {
            throw new IllegalArgumentException("Create the body list before creating movement.");
        }

        this.headX = startX;
        this.headY = startY;
        this.size = size;
        this.body = body;

        // Use the existing B07 body. It starts in a line to the left.
        addPathPoint(startX, startY);
        for (BodyPart part : body) {
            addPathPoint(part.x, part.y);
        }
    }

    private void addPathPoint(float x, float y) {
        // Copy the position so moving the body does not change the route.
        BodyPart point = new BodyPart();
        point.x = x;
        point.y = y;
        path.add(point);
    }

    // B06: Call this from the existing WASD input code.
    public void requestDirection(String requested) {
        if (!requested.equals("up") && !requested.equals("down")
                && !requested.equals("left") && !requested.equals("right")) {
            return;
        }

        // The first valid turn wins. Extra keys cannot change it.
        if (!nextDirection.isEmpty() || requested.equals(direction)) {
            return;
        }

        // Check against the direction we are actually moving in.
        if (direction.equals("right") && requested.equals("left")) {
            return;
        } else if (direction.equals("left") && requested.equals("right")) {
            return;
        } else if (direction.equals("up") && requested.equals("down")) {
            return;
        } else if (direction.equals("down") && requested.equals("up")) {
            return;
        }

        nextDirection = requested;
    }

    // B14: A slide is the straight part of the head's route between two points.
    interface HeadSlide {
        void check(float fromX, float fromY, float toX, float toY);
    }

    interface CornerTurn {
        void choose();
    }

    public void update(float delta) {
        update(delta, null, null);
    }

    void update(float delta, HeadSlide slide) {
        update(delta, slide, null);
    }

    void update(float delta, HeadSlide slide, CornerTurn cornerTurn) {
        // Avoid an invalid time or speed causing an endless movement loop.
        if (!Float.isFinite(delta) || delta < 0
                || !Float.isFinite(moveSpeed) || moveSpeed < 0) {
            throw new IllegalArgumentException("Time and speed must be finite and non-negative.");
        }

        // B04: Work out how far to move during this frame.
        double distance = moveSpeed * (double) delta;

        // The last frame may have drawn the head on the other side of a wall.
        // Use continuous coordinates here so crossing a wall is a short slide.
        updateHeadPosition();
        float fromX = headX;
        float fromY = headY;

        // A slow frame may cross several squares.
        while (distance > 0) {
            if (progress == 0 && nextDirection.isEmpty() && cornerTurn != null) {
                cornerTurn.choose();
            }

            // B06: Change direction only when starting the next square.
            // With no movement, the waiting turn must stay in the queue.
            if (progress == 0 && !nextDirection.isEmpty()) {
                BodyPart corner = path.get(0);
                if (slide != null) {
                    slide.check(fromX, fromY, corner.x, corner.y);
                }
                fromX = corner.x;
                fromY = corner.y;
                direction = nextDirection;
                nextDirection = "";
            }

            double distanceToCorner = size - progress;
            // A frame can finish just short of or just past a corner due to rounding.
            // Limit the correction to a tiny part of both a square and this frame's move.
            double cornerTolerance = Math.min(size * 0.000001, distance * 0.0001);
            if (distance < distanceToCorner - cornerTolerance) {
                progress += distance;
                distance = 0;
            } else {
                distance -= distanceToCorner;
                finishSquare();
                progress = 0;

                // End this frame at the corner. Keep any waiting turn for the next move.
                if (distance <= cornerTolerance) {
                    distance = 0;
                }
            }
        }

        updatePositions();
        if (slide != null) {
            slide.check(fromX, fromY, headX, headY);
        }
    }

    private void finishSquare() {
        // B08: Start at the tail. Each segment copies the old position ahead of it.
        // At i = 1, the neck takes the head's old square.
        for (int i = path.size() - 1; i > 0; i--) {
            BodyPart current = path.get(i);
            BodyPart inFront = path.get(i - 1);
            current.x = inFront.x;
            current.y = inFront.y;
        }

        // Move the grid head only after all segments have copied their positions.
        BodyPart gridHead = path.get(0);
        if (direction.equals("right")) {
            gridHead.x += size;
        } else if (direction.equals("left")) {
            gridHead.x -= size;
        } else if (direction.equals("up")) {
            gridHead.y += size;
        } else if (direction.equals("down")) {
            gridHead.y -= size;
        }
        // B10: Two entries can have the same coordinates when the snake crosses itself.
    }

    private void updateHeadPosition() {
        // B03/B04: Slide between squares instead of jumping to the next one.
        headX = path.get(0).x;
        headY = path.get(0).y;
        if (direction.equals("right")) {
            headX += (float) progress;
        } else if (direction.equals("left")) {
            headX -= (float) progress;
        } else if (direction.equals("up")) {
            headY += (float) progress;
        } else if (direction.equals("down")) {
            headY -= (float) progress;
        }
    }

    private void updatePositions() {
        updateHeadPosition();
        // B09: Each segment slides along the same route as the head.
        // For example, 0.5 means halfway between two saved positions.
        float fraction = (float) (progress / size);
        for (int i = 0; i < body.size(); i++) {
            BodyPart from = path.get(i + 1);
            BodyPart to = path.get(i);
            body.get(i).x = from.x + (to.x - from.x) * fraction;
            body.get(i).y = from.y + (to.y - from.y) * fraction;
        }
    }

    // B11: Use the opposite-edge rule from Parmida's WorldMovementParmida screen.
    void wrapToWorld(float width, float height) {
        BodyPart gridHead = path.get(0);
        float shiftX = gridHead.x - wrapPosition(gridHead.x, width);
        float shiftY = gridHead.y - wrapPosition(gridHead.y, height);

        // Move all saved squares together. Two neighbours across an edge must
        // stay one square apart when B09 calculates the next frame.
        if (shiftX != 0 || shiftY != 0) {
            for (BodyPart square : path) {
                square.x -= shiftX;
                square.y -= shiftY;
            }
        }

        // Wrap each displayed position after interpolation so the tail arrives later.
        headX = wrapPosition(headX, width);
        headY = wrapPosition(headY, height);
        for (BodyPart part : body) {
            part.x = wrapPosition(part.x, width);
            part.y = wrapPosition(part.y, height);
        }
    }

    private float wrapPosition(float position, float limit) {
        if (position >= 0 && position < limit) {
            return position;
        }
        // Keep the distance travelled past the edge, including during a slow frame.
        float result = position % limit;
        if (result < 0) result += limit;
        // Very small negative values can round to the upper edge when we add the limit.
        if (result == limit) {
            return 0;
        }
        return result;
    }
}
