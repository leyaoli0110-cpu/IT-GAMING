package nl.saxion.game;

import nl.saxion.game.yourgamename.MovingGameScreen;
import nl.saxion.game.yourgamename.VictoryScreen;
import nl.saxion.gameapp.GameApp;

public class Main {
    public static void main(String[] args) {
        GameApp.addScreen("MainMenu", new ExitEnabledMenu());
        // Leo's START button opens the screen registered under this name.
        GameApp.addScreen("WorldMovementParmida", new MovingGameScreen());
        GameApp.addScreen("VictoryScreen", new VictoryScreen());
        GameApp.start("Snake Game", 800, 450, 60, false, "MainMenu");
    }
}
