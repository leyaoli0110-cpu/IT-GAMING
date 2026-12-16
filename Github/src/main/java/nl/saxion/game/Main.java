package nl.saxion.game;

import java.util.Arrays;
import nl.saxion.game.yourgamename.GameOverScreen;
import nl.saxion.game.yourgamename.LevelScreen;
import nl.saxion.game.yourgamename.PracticeScreen;
import nl.saxion.game.yourgamename.VictoryScreen;
import nl.saxion.gameapp.GameApp;

public class Main {
    public static void main(String[] args) {
        // The program argument --demo starts practice mode. See README.txt.
        registerScreens(Arrays.asList(args).contains("--demo"));
        GameApp.start("Snakeman", 960, 540, 60, false, "MainMenu");
    }

    public static void registerScreens(boolean demo) {
        LevelScreen game = demo ? new PracticeScreen() : new LevelScreen();
        GameApp.addScreen("MainMenu", new ExitEnabledMenu());
        // Leo's START button opens the screen registered under this name.
        // LevelScreen is the B02-B14 screen plus B15-B17 and B25-B28.
        GameApp.addScreen(LevelScreen.NAME, game);
        GameApp.addScreen(GameOverScreen.NAME, new GameOverScreen(game));
        GameApp.addScreen("VictoryScreen", new VictoryScreen());
    }
}
