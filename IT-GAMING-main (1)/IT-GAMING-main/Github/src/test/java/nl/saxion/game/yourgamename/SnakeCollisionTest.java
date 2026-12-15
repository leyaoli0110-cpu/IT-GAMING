package nl.saxion.game.yourgamename;

import org.junit.Test;

import java.util.ArrayList;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SnakeCollisionTest {
    @Test
    public void detectsHeadOverlappingAnyBodyPart() {
        ArrayList<BodyPart> body = new ArrayList<>();
        BodyPart tail = new BodyPart();
        tail.x = 80;
        tail.y = 40;
        body.add(tail);

        assertTrue(SnakeCollision.headTouchesBody(100, 50, 40, body));
    }

    @Test
    public void doesNotDetectHeadMerelyTouchingBodyEdge() {
        ArrayList<BodyPart> body = new ArrayList<>();
        BodyPart tail = new BodyPart();
        tail.x = 80;
        tail.y = 40;
        body.add(tail);

        assertFalse(SnakeCollision.headTouchesBody(120, 40, 40, body));
    }

    @Test
    public void headThatTouchesTheOtherBodyLoses() {
        assertEquals(SnakeCollision.BattleResult.ENEMY_WINS,
                SnakeCollision.resolveBattle(true, false));
        assertEquals(SnakeCollision.BattleResult.PLAYER_WINS,
                SnakeCollision.resolveBattle(false, true));
    }

    @Test
    public void simultaneousHitsProduceOnlyOneWinner() {
        assertEquals(SnakeCollision.BattleResult.PLAYER_WINS,
                SnakeCollision.resolveBattle(true, true));
    }

    @Test
    public void noHitLeavesBattleUnchanged() {
        assertEquals(SnakeCollision.BattleResult.NONE,
                SnakeCollision.resolveBattle(false, false));
    }
}