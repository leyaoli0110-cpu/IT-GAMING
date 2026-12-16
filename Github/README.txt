Snakeman | Team build | B02-B21, B23-B28, B33, B34, B37 | December 16th, 2026

Run the game
Open this folder (the one with build.gradle) in IntelliJ and select JDK 21.
Run src/main/java/nl/saxion/game/Main.java, or use the Gradle run task.
On Windows you can also double-click Run_Merged.bat. Gradle may need the
internet on the first run to download Gradle and SaxionGameApp 1.0.1.

Click START GAME, then steer with W (up), A (left), S (down) and D (right).
Touch a gold coin with the snake's head to collect it. The coin disappears
and the counter in the top-left corner goes up by one.
Touch a red growth item with the snake's head to eat it. The item disappears
and the snake's body gets one segment longer.
A red enemy snake moves around the map by itself and chases your head.
If its head runs into your body, the enemy disappears. If your head runs
into its body, you lose and the Game Over screen opens.
Press Esc to return to the main menu. START GAME then begins a new game.
Left-click EXIT on the main menu to close the game.

Practice mode
Practice mode adds a red X and a few keys so that Game Over, Restart and the
level targets can be checked quickly. Start it with the program argument
--demo.
  Windows     double-click Run_Demo.bat
  Terminal    gradlew.bat run --args="--demo"
              (Mac or Linux: ./gradlew run --args="--demo")
  IntelliJ    edit the run configuration of Main, program arguments: --demo

  1, 2, 3     Start a fresh attempt at that level with your current coins
  E           Simulate one defeated enemy
  L           Simulate a loss immediately
  P           Pause to view the animated portal, then press P again to resume

Let the snake hit the red X to see the Game Over screen. Press R or Enter to
try the same level again, M to return to the menu or X to exit. All three
actions have clickable buttons.
For a quick check, choose level 3, press E twice and then L. You should see
2 of 3 defeated. Press R to return to level 3 with 0 defeated. The snake,
coins and growth items are back at their starting positions.

Task map
B02  A green square appears at the centre of the window. MovingGameScreen.show
     centres the 40 x 40 head and keeps the three body squares in line.
B03  The head moves right automatically. SnakeMovement slides between equal
     40-unit steps.
B04  Movement speed uses elapsed time (160 world units per second).
B05  W, A, S and D change direction in MovingGameScreen.keyDown.
B06  SnakeMovement blocks a direct reversal and queues one turn per square.
B07  YourGameScreen starts the snake with three body squares behind the head.
B08  On each full step, each segment takes the previous position of the one
     in front. See SnakeMovement.finishSquare.
B09  Body segments follow the head around corners along the same route.
B10  The snake keeps moving when its head crosses its body.
B11  The head and each body square wrap across all four map edges in order.
B12  Coin.draw displays three gold coin markers during gameplay.
B13  Coin.spawn picks different random starting squares clear of the snake.
B14  Only the snake's head collects coins. SnakeMovement reports each straight
     part of the slide, and Coin.collectAlong removes any coin it touches before
     the next draw. A collected coin stays gone for the rest of that attempt.
B15  GrowthGameScreen.render shows "Coins: 0" in the top-left corner. B14
     removes a collected coin from the list, so the screen counts how many
     coins disappeared in each frame and adds that to the counter. A new game
     starts at 0.
B16  GrowthItem.spawn picks three different random squares, clear of the snake
     and the coins. GrowthItem.draw shows a red block with a green leaf, so an
     item differs from a round gold coin in both colour and shape.
B17  Only the snake's head eats growth items. GrowingSnakeMovement passes each
     straight part of the head's slide to GrowthItem.eatAlong, which removes any
     item the head touches. GrowingSnakeMovement.addSegment then adds one body
     segment on the square the tail is leaving, so it follows one square behind.
B18  EnemySnake.draw shows the enemy in red, so it differs from the green
     player.
B19  MovingGameScreen.show creates one enemy with a head and three body squares
     at a fixed starting place.
B20  EnemySnake moves by itself. At the start of each square,
     EnemyEntities.chooseDirection turns it towards the player's head. It never
     reverses and never leaves the screen. Its speed rises from 20 to 140 units
     per second over 30 seconds and starts again when the player goes through
     a wall.
B21  When the enemy's head touches the player's body, SnakeCollision reports
     PLAYER_WINS. The enemy disappears and MovingGameScreen.enemyDefeated()
     counts it.
B23  When the player's head touches the enemy's body, SnakeCollision reports
     ENEMY_WINS. The snake stops and LevelScreen.playerLost() opens Game Over.
B24  The game opens on the main menu. START GAME begins a new game at level 1
     and Esc in the game returns to the menu. See MovingGameScreen.keyDown.
B25  GameOverScreen shows the level, the coins and the defeated enemies.
     LevelScreen.playerLost() opens it. The enemy calls it (B23), and so do the
     red X and the L key in practice mode.
B26  Restart reloads the current level. LevelScreen.show resets movement,
     direction, snake length, pickups and the attempt's defeat count. The coin
     counter returns to the number the player had when entering the level.
     Returning to the menu and pressing START GAME starts at level 1.
B27  LevelProgress holds TARGETS. The values 1, 2 and 3 are editable defaults.
     The top-right corner shows the level and its target.
B28  Portal.draw(centerX, centerY, diameter, seconds) draws a scalable animated
     spiral. Call it between GameApp.startShapeRenderingFilled() and
     GameApp.endShapeRendering(). The icon in the top right shows the artwork.
     It is not a map exit. Opening and entering the portal are B29 and B30.
B33  Boss.draw shows the boss placeholder, a large purple square.
B34  MovingGameScreen.show creates the boss when level equals FINAL_LEVEL.
     LevelScreen.show sets level to the number of the level that is starting.
     Until B30 loads levels, level 3 starts only in practice mode (key 3).
B37  VictoryScreen shows "You win!" and Enter returns to the main menu.
     Nothing opens it yet. It is for the moment the boss is defeated (B36).

Connecting the next tasks
LevelScreen is the screen that plays. These calls connect the enemy code
and the tasks that are still open.
  playerLost()                Opens Game Over. MovingGameScreen calls it when
                              SnakeCollision reports ENEMY_WINS. A head-on
                              loss (B42) can use the same result.
  enemyDefeated()             MovingGameScreen calls it once per defeated enemy.
                              LevelScreen also counts it towards the target.
  progress().defeated()       Defeated enemies in this attempt.
  progress().targetReached()  True when the level's target is met (B29).
  startLevel(number, coins)   Loads a fresh level (B30). Pass coinsCollected
                              to carry the coins into it (B43).
  GameApp.switchScreen("VictoryScreen")
                              Opens the victory screen (B36).

Source notes
B15-B17 and B25-B28 add eight source files in the yourgamename package:
GrowthGameScreen, GrowthItem, GrowingSnakeMovement, LevelProgress, LevelScreen,
GameOverScreen, Portal and PracticeScreen. LevelScreen extends GrowthGameScreen,
which extends MovingGameScreen, and GrowingSnakeMovement extends SnakeMovement,
so the earlier classes are reused as they were. The only earlier file that
changed is the launcher Main.java. PracticeScreen supplies the red X and the
practice keys only.

B20, B21 and B23 come from Leo's enemy code (commit c0fcedd, the copy in the
folder IT-GAMING-main (1)). EnemyEntities, SnakeCollision and the moving
EnemySnake were added as he wrote them. SnakeMovement gained the CornerTurn
hook that EnemySnake uses, YourGameScreen gained isPlayerAlive(), and
MovingGameScreen moves the enemy and handles the collisions. The snake still
starts with three body squares, and keyDown still handles WASD and Esc.
Leo's unit tests are in src/test/java. Run them with the Gradle test task.

Main.java registers the menu, the playing screen, Game Over and the victory
screen. The window is 960 x 540 and its title is Snakeman.

Growth items and coins are placed once when a level starts. They do not come
back after they are collected. Restart puts them back where they started.

The team launcher uses Leo's original MainMenu, background, font and music.
ExitEnabledMenu handles the EXIT click. The menu includes no opening comic,
so B01 is outside the task range on this package.

Leo's original WorldMovementParmida and WorldBoxParmida are included.
That screen demonstrates the initial square, WASD and edge wrapping.
START opens LevelScreen, so only one screen moves the snake.
It builds on MovingGameScreen, which reuses the original B07 YourGameScreen
and BodyPart classes along with the team's SnakeMovement and Coin classes.

Both source projects had a launcher named nl.saxion.game.Main. Their original
Main.java files are in originals/Leo and originals/B07 outside the build.
The Main.java under src/main/java is the launcher for this combined project.
The original comicStrip.java and menuButtonInput.java are included as supplied.

Sources and AI
The B15-B17 code (GrowthGameScreen, GrowthItem, GrowingSnakeMovement) was
written with the AI assistant Claude (Anthropic) on 7 December 2026.
B25-B28 and the practice mode (LevelProgress, LevelScreen, GameOverScreen,
Portal, PracticeScreen) were developed with assistance from OpenAI Codex.
These files were merged into this build on 16 December 2026 with Claude
(Main.java, the level number line in LevelScreen.show and this README).
Leo's enemy code was merged on 16 December 2026 with Claude, which added the
enemyDefeated() and playerLost() calls in MovingGameScreen and LevelScreen.
The course asks for all AI use to be listed in the portfolio's list of
sources and AI statement.
