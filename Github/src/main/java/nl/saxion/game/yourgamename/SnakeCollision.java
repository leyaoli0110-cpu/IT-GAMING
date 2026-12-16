package nl.saxion.game.yourgamename;

import nl.saxion.gameapp.GameApp;

import java.util.ArrayList;

final class SnakeCollision {
    enum BattleResult {
        NONE,
        PLAYER_WINS,
        ENEMY_WINS
    }

    private SnakeCollision() {
    }

    static BattleResult resolveBattle(boolean playerHeadTouchesEnemyBody,
                                      boolean enemyHeadTouchesPlayerBody) {
        if (enemyHeadTouchesPlayerBody) {
            return BattleResult.PLAYER_WINS;
        } else if (playerHeadTouchesEnemyBody) {
            return BattleResult.ENEMY_WINS;
        }
        return BattleResult.NONE;
    }

    static boolean headTouchesBody(float headX, float headY, float headSize,
                                   ArrayList<BodyPart> body) {
        for (BodyPart part : body) {
            if (GameApp.rectOverlap(headX, headY, headSize, headSize,
                    part.x, part.y, headSize, headSize)) {
                return true;
            }
        }
        return false;
    }
}