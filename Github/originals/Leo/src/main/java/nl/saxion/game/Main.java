package nl.saxion.game;

import com.badlogic.gdx.Input;
import nl.saxion.gameapp.GameApp;

public class Main {

    public static void main(String[] args) {
        GameApp.addScreen("MainMenu", new MainMenu());
        GameApp.addScreen("WorldMovementParmida", new WorldMovementParmida());
        GameApp.start("Snake Game", 500, 500, 60, false, "MainMenu");


    }
}