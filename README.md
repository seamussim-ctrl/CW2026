# Snake (COMP2042 coursework)

## GitHub
https://github.com/seamussim-ctrl/CW2026

## Compilation Instructions
1. Install **JDK 21** (any vendor). Maven does not need to be installed: the Maven wrapper downloads it.
2. From the project folder, run the game:
   - Windows: `mvnw.cmd clean javafx:run`
   - macOS / Linux: `./mvnw clean javafx:run`
3. Run the unit tests: `mvnw.cmd test` (or `./mvnw test`). 194 JUnit 5 tests; a coverage report is written to `target/site/jacoco/index.html`.
4. Build a runnable jar with JavaFX bundled: `mvnw.cmd clean package`, which gives `target/snake-javafx.jar`.
5. In IntelliJ: open the folder as a Maven project and run `com.comp2042.app.Launcher` (or `Main`).
   The jar runs with `java -jar target/snake-javafx.jar`.
6. Regenerate the Javadoc into `Javadoc/`: `mvnw.cmd javadoc:javadoc`, then copy `target/reports/apidocs` to `Javadoc/`.

Dependencies (downloaded by Maven): JavaFX 21.0.13 (controls, fxml, graphics, media, base), JUnit 5.14.4 and JaCoCo 0.8.13 (tests only).
Nothing uses a hard-coded path: images, sounds and levels load from the classpath, and high scores are saved under the user's home folder.

**Controls:** arrow keys move · P pause / carry on · M sound on/off · TAB restart · ESC back to the menu · + / - fullscreen on/off.

## Implemented and Working Properly

### Bug fixes
Each bug has its own `fix/...` branch and pull request: a failing JUnit test first, then the fix.

| # | Bug | Where | Fix |
|---|---|---|---|
| B0 | The project did not compile: JavaFX 25 needs Java 23, but the pom targets Java 21 | `pom.xml` | JavaFX pinned to 21.0.13 |
| B0 | The Maven wrapper asked for Maven version "3", which does not exist (HTTP 404) | `.mvn/wrapper/maven-wrapper.properties` | points at Maven 3.9.11 |
| B0b | No test framework | `pom.xml` | JUnit 5 + Surefire |
| B1 | The rainbow coin could never spawn (`ran == 1` checked twice) | coin choice, now `CoinFactory` | each coin has its own share of the rolls |
| B2 | Pressing DOWN while moving UP reversed the snake into itself | direction check, now `Direction.canTurnTo` | only the exact opposite is refused |
| B3 | A short snake passed through its own body (checked only when body > 4) | `Snake.move` | guard removed; the cell the tail is leaving is still allowed |
| B4 | Wrapping (Easy mode / blue coin) onto an obstacle did not kill | `Snake.move` | wrap first, then check obstacles |
| B5 | Obstacles placed off the board, never in column 0, and on top of each other | `Obstacle.newObstacles` | `nextInt(width)`, skip taken cells, cap at free cells |
| B6 | After a silver coin the game could not be won, and the next coin spawn froze the game | `Game.decMaxScore` | subtract `n`, not `n - 1`; coins now pick from the free cells, so a full board cannot freeze |
| B7 | TAB reset kept the lowered winning score and the old turn sprites | `Game.resetScore`, view | score restored; turn sprites are now worked out from the snake's cells, so nothing stale is kept |
| B8 | ESC to the menu left the old game ticking; the next game started in the old direction | `GameController` | Timeline stopped on ESC; direction is per game instead of static |
| B9 | Snake sprites oversized in fullscreen (`scale * scale`) | `GameView.spriteSize` | size = `cellSize * scale` |
| B10 | The fullscreen key did nothing on most keyboards (`+` sends `EQUALS`) | `GameController.isZoomInKey` | accepts `EQUALS`, `PLUS`, `ADD` (and `SUBTRACT` for `-`) |
| B11 | An unknown difficulty gave speed 0, so the game froze | `Game` constructor | the `Difficulty` enum makes an unknown difficulty impossible to write |
| B12 | Dead code: coin sound never played, unused fields, methods, parameters and images | many | deleted, or made to work (the coin sound) |
| B13 | The score was drawn over the bottom rows, so it could hide a coin | `GameView` | the score has its own bar under the board |
| B14 | The packaged jar did not start ("JavaFX runtime components are missing") | `pom.xml`, `Launcher` | the jar's main class is `Launcher`, which is not an `Application` |
| B15 | The menu's hint said "+/- fullscreen" but the menu ignored those keys, and fullscreen was lost between the menu and a game | `ViewManager` | the menu handles +/-, scales up to fit the screen, and the choice carries into new games and back |
| B16 | The snake moved at uneven gaps and the game froze briefly on the first coin | `GameController`, `SpriteRenderer`, `ClipSounds` | fixed 24 FPS loop that moves the snake once per beat (no `setRate` on a running Timeline); coin sprites loaded up front; audio warmed up with a silent play |
| B17 | The pixel font did not load when the project's folder name had a space, so the menu used the system font | `styling.css`, `PixelFonts` | fonts loaded from the classpath in code instead of CSS `@font-face` |

### Refactoring
| Change | Where | Why (principle / pattern) |
|---|---|---|
| Packages `app`, `controller`, `view`, `model`, `model.coin`, `model.level` | all classes | each package has one concern; the model does not import the view or JavaFX |
| `Direction` and `Difficulty` enums replace `'U'/'D'/'L'/'R'`, `'E'/'N'/'H'` and the static `KeyCode` fields | `model` | type safety: invalid values cannot be written; no global mutable state (fixes B8 and B11 for good) |
| Model/view split: `Snake` and the coins no longer hold `Image`/`ImageView`/`Color` | `SpriteRenderer`, `SnakeShape` | Single Responsibility; model tests no longer need JavaFX running |
| Sprites worked out from the snake's cells instead of a `turnArray` the controller filled in | `SnakeShape` | removes duplicated state that went stale (B7); checked pixel for pixel against the old drawing |
| The game loop moved out of a Timeline lambda into `GameSession.tick()`, with a `GameState` enum (READY, RUNNING, PAUSED, OVER, WON) | `GameSession`, `GameState` | Single Responsibility; testable without JavaFX; one place decides what each key does in each state |
| `Coin.applyEffect(CoinEffects)` replaces the `getClass().equals(...)` chain | `model.coin` | polymorphism, Open/Closed, Liskov: a new coin is a new subclass |
| `CoinFactory` with a weighted spawn table | `model.coin` | Factory pattern; coins are placed on a random *free* cell (no endless retry loop) |
| `GameListener` events from the session | `GameSession`, `GameController` | Observer pattern: the model has no sound code |
| Global state removed: `Main.getViewManager()`; the `ViewManager` is passed in by the FXML controller factory | `app`, `MainMenuController` | Dependency Inversion; no hidden statics |
| `GameView` fields made private; it builds its own pane | `GameView` | encapsulation |
| Clear names (`snek` to `snake`, `gx/gy` to `width/height`, `getMultiplier` to `getCellSize`, `initalizeMainMenu` typo), named constants, Javadoc on every class and method | everywhere | readability |
| Unused images and font deleted (`SnakeLogo.png`, `green_button04.png`, `kenvector_future.ttf`) | resources | basic maintenance |

### Tests
189 JUnit 5 tests in `src/test/java`, mirroring the main packages: boundary values (every wall, last cell inside versus first cell outside, level file sizes), equivalence classes (every direction pair, every coin), decision tables (`GameState`), error cases (broken level files, damaged high-score file, unwritable file) and a recording fake for the coin effects. Model line coverage is about 98% (JaCoCo).

### Additions
- **Menu options:** difficulty (Easy / Normal / Hard), level (Classic or a campaign level to start from) and options (power-ups on/off, Flip on/off) as pixel-style toggles; the best score for the current choice is shown. All of these were hard-coded before. (`MainMenu.fxml`, `MainMenuController`, `GameSettings`)
- **Levels:** four hand-made 20x20 levels (Box, Pillars, Corridors, Fortress) read from text files in `resources/levels`; eating a level's coin target moves on to the next level and finishing the last one wins. New levels are new text files, with no code change. `LevelLoader` rejects broken files with a message naming the file and line. Classic is the original endless game. (`model.level`)
- **High scores:** one best score per difficulty, level choice and mode, saved in `~/.snake-cw2026/highscores.properties` and shown in the menu and on GAME OVER / YOU WON!. (`HighScores`)
- **Sound and pause:** the coin sound plays (it was never played before); P pauses and carries on with a PAUSED message; M mutes. (`ClipSounds`, `Sounds`)
- **Flip mode (signature feature):** every coin eaten turns the snake around, so the tail becomes the head and the snake carries on away from where its tail was. The player has to plan for the other end of their body after every coin. It has its own best scores. (`Snake.reverse`, `GameSession`)
- **Score bar:** score, level progress, Flip and sound state in a bar under the board.

## Implemented but Not Working Properly
- **Flip into a wall:** if the tail is next to a wall when a coin is eaten, the flipped snake faces the wall and has one move to turn. This is how Flip is meant to work, but it can feel harsh on Hard.
- **Top-row coin at the start:** while a level waits for the first arrow key, its name is shown over the top row and can cover a coin there until the game starts.
- **Sound:** a machine without an audio device plays no sound. The game catches this and carries on, so it is not a crash.

## Features Not Implemented
- **Adaptive difficulty** (the speed rising with the score) was left out: the Rainbow coin already changes speed, and the time went into levels and Flip mode.
- **Rebindable keys / WASD:** not added; the arrow keys and the keys listed above are fixed.

## New Java Classes
| Class | Package | Purpose |
|---|---|---|
| `Launcher` | `app` | the jar's entry point, so the packaged jar starts (B14) |
| `Direction` | `model` | the four moves: step, sprite angle, opposite, wrap-aware `between` |
| `Difficulty` | `model` | speed and walls for Easy / Normal / Hard |
| `GameSession` | `model` | one game: snake, coin, obstacles, levels, state; `tick()` plays a step |
| `GameState` | `model` | READY, RUNNING, PAUSED, OVER, WON |
| `GameSettings` | `model` | the menu's choices; builds the `Game`, picks the levels, names the high-score key |
| `GameListener` | `model` | Observer interface for coins eaten and state changes |
| `HighScores` | `model` | loads and saves best scores |
| `CoinEffects` | `model.coin` | what a coin may do to the game |
| `CoinFactory` | `model.coin` | weighted spawn table; places coins on free cells |
| `RedCoin` | `model.coin` | the ordinary coin (the old concrete `Coin`) |
| `Level`, `LevelLoader`, `LevelFormatException` | `model.level` | levels and reading them from text files |
| `SpriteRenderer` | `view` | loads sprites and draws them rotated |
| `SnakeShape` | `view` | which sprite and rotation each snake part uses, from its neighbours |
| `Sounds`, `ClipSounds` | `view` | sound interface and its JavaFX `AudioClip` implementation |
| `PixelFonts` | `view` | loads the pixel fonts from the classpath at startup (B17) |

Tests: `src/test/java/com/comp2042/**` (25 test classes) plus `FxToolkit`, which starts JavaFX once for the controller tests.

## Modified Java Classes
| Class | Now in | Changes and why |
|---|---|---|
| `Main` | `app` | passes its own Stage to `ViewManager`; static `getViewManager()` removed (global state) |
| `ViewManager` | `app` | uses the Stage JavaFX starts with; `showMainMenu`, `showGame`, `backToMenu`; supplies itself to the menu controller; fullscreen on the menu and remembered across games (B15) |
| `MainMenuController` | `controller` | reads the menu options instead of constants; builds `GameSettings` and starts a `GameSession` |
| `GameController` | `controller` | only maps keys to session calls and runs a fixed-rate Timeline that ticks the session once per beat (B16); game logic moved to `GameSession`; records high scores; plays sounds through a listener |
| `GameView` | `view` | private fields, own layout with a score bar; draws from `GameSession`; sprites from `SnakeShape`; walls, pause and ready messages |
| `Game` | `model` | `Difficulty` enum, winning-score fixes (B6, B7), per-level target, clearer names |
| `Snake` | `model` | `move(Direction)`, collision fixes (B3, B4), fatal moves undone, `reverse()` for Flip; no JavaFX |
| `Obstacle` | `model` | placement fixes (B5), level walls kept apart from silver-coin obstacles; no JavaFX |
| `Coin` (+ `GoldCoin`, `RainbowCoin`, `BlueCoin`, `SilverCoin`) | `model.coin` | abstract; each subclass applies its own effect; no images |

## Unexpected Problems
- The provided project did not build at all (B0): first the wrapper's 404, then JavaFX 25 needing a newer JDK.
- `Snake` and `Coin` created JavaFX images in their field initialisers, so even model tests needed the JavaFX toolkit running. The model/view split removed this; only controller tests still start JavaFX.
- Moving the game loop out of the Timeline showed that a won game kept moving, and that a snake dying at a wall left a duplicate body cell. Both are fixed in `GameSession` / `Snake.move`.
- Walls and silver-coin obstacles at first shared one list, so walls blocked the silver coin and counted towards the winning target. They are now kept apart in `Obstacle`.
- Fonts set in CSS with `@font-face` failed silently when the project path had a space (B17), and the game only showed it as a plainer font; loading them in code fixed it.
- Labels drawn over the board became hard to read over walls and hid coins in the bottom row, so the score moved into its own bar.
