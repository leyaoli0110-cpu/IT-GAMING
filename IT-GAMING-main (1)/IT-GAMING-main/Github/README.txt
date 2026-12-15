Snake Game | B02-B14 | December 1st, 2026

Run the merged game
Open this folder (the one with build.gradle) in IntelliJ and select JDK 21.
Run src/main/java/nl/saxion/game/Main.java, or use the Gradle run task.
On Windows you can also double-click Run_Merged.bat. Gradle may need the
internet on the first run to download Gradle and SaxionGameApp 1.0.1.

Click START GAME, then steer with W (up), A (left), S (down) and D (right).
Touch a gold coin with the snake's head to collect it. The coin disappears.
Left-click EXIT on the main menu to close the game.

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
     the next draw. A collected coin stays gone for the rest of that game.

Source notes
The team launcher uses Leo's original MainMenu, background, font and music.
ExitEnabledMenu handles the EXIT click. The menu includes no opening comic,
so B01 is outside the task range on this package. The coin counter is B15.

Leo's original WorldMovementParmida and WorldBoxParmida are included.
That screen demonstrates the initial square, WASD and edge wrapping.
START opens the merged MovingGameScreen, so only one screen moves the snake.
It reuses the original B07 YourGameScreen and BodyPart classes along with the
team's SnakeMovement and Coin classes.

Both source projects had a launcher named nl.saxion.game.Main. Their original
Main.java files are in originals/Leo and originals/B07 outside the build.
The Main.java under src/main/java is the launcher for this combined project.
The original comicStrip.java and menuButtonInput.java are included as supplied.
