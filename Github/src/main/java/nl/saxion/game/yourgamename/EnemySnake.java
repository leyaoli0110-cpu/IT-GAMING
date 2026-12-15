package nl.saxion.game.yourgamename;

import nl.saxion.gameapp.GameApp;

public class EnemySnake {
    float x;
    float y;
    float size;


    EnemySnake(float x, float y, float size){
        this.x = x;
        this.y = y;
        this.size = size;

    }
    void draw (){
        GameApp.drawRect(x, y, size, size, "red-700");
        GameApp.drawRect(x - size, y, size, size, "red-500");
        GameApp.drawRect(x - size * 2, y, size, size, "red-500");
        GameApp.drawRect(x - size * 3, y, size, size, "red-500");
    }

}

