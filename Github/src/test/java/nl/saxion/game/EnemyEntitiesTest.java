package nl.saxion.game;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class EnemyEntitiesTest {
    private final EnemyEntities ai = new EnemyEntities();

    @Test
    public void choosesAxisThatMovesTowardThePlayer() {
        assertEquals("up", ai.chooseDirection(100, 100, 120, 200,
                1280, 720, 40, "right"));
    }

    @Test
    public void doesNotChaseThroughTheWorldEdge() {
        assertEquals("right", ai.chooseDirection(20, 100, 1260, 100,
                1280, 720, 40, "up"));
    }

    @Test
    public void avoidsReverseByChoosingTheOtherAvailableAxis() {
        assertEquals("up", ai.chooseDirection(100, 100, 0, 120,
                1280, 720, 40, "right"));
    }

    @Test
    public void keepsCurrentDirectionWhenOnlyRouteWouldReverse() {
        assertEquals("right", ai.chooseDirection(100, 100, 0, 100,
                1280, 720, 40, "right"));
    }

    @Test
    public void turnsAwayFromWallWhenDirectRouteIsBlocked() {
        assertEquals("up", ai.chooseDirection(1220, 100, 1260, 100,
                1280, 720, 40, "right"));
    }
}