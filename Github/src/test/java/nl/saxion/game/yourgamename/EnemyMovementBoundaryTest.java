package nl.saxion.game.yourgamename;

import nl.saxion.game.EnemyEntities;
import org.junit.Test;

import java.util.ArrayList;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class EnemyMovementBoundaryTest {
    @Test
    public void turnsBeforeWallEvenWhenOneUpdateCrossesSeveralSquares() {
        ArrayList<BodyPart> body = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            BodyPart part = new BodyPart();
            part.x = 1180 - i * 40;
            part.y = 100;
            body.add(part);
        }
        SnakeMovement movement = new SnakeMovement(1180, 100, 40, body);
        EnemyEntities ai = new EnemyEntities();
        movement.moveSpeed = 160;

        movement.update(1, null, () -> {
            BodyPart gridHead = movement.path.get(0);
            movement.requestDirection(ai.chooseDirection(gridHead.x, gridHead.y,
                    1260, 100, 1280, 720, 40, movement.direction));
        });

        assertEquals(1220, movement.path.get(0).x, 0.001f);
        assertEquals("up", movement.direction);
        assertTrue(movement.headX + movement.size <= 1280);
        assertTrue(movement.headY + movement.size <= 720);
    }
}