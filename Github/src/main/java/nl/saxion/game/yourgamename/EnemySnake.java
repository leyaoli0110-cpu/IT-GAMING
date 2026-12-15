package nl.saxion.game.yourgamename;

import nl.saxion.gameapp.GameApp;

public class EnemySnake {
    float x;
    float y;

    EnemySnake(float x, float y){
        this.x = x;
        this.y = y;
    }
    void draw (){
        GameApp.drawRect(x, y, 50, 50, "red-500");
    }

}

