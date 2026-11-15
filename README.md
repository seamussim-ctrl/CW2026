# Snake (COMP2042 coursework)

> Draft: the bug-fix sections are filled in, and the rest is completed as the work goes on.

## GitHub
https://github.com/seamussim-ctrl/CW2026

## Compilation Instructions
1. Install **JDK 21**. Maven is not needed: the Maven wrapper downloads it.
2. From the project folder, run the game:
   - Windows: `mvnw.cmd clean javafx:run`
   - macOS / Linux: `./mvnw clean javafx:run`
3. Run the unit tests: `mvnw.cmd test` (or `./mvnw test`).
4. In IntelliJ: open the folder as a Maven project and run `com.comp2042.Main`.

Dependencies (downloaded by Maven): JavaFX 21.0.13 (controls, fxml, graphics, media, base) and JUnit 5.14.4 (tests only).

## Implemented and Working Properly

### Bug fixes
Each bug has its own branch and pull request: a failing JUnit test first, then the fix.

| # | Bug | Where | Fix |
|---|---|---|---|
| B0 | The project did not compile: JavaFX 25 needs Java 23, but the pom targets Java 21 | `pom.xml` | JavaFX pinned to 21.0.13 |
| B0 | The Maven wrapper asked for Maven version "3", which does not exist (HTTP 404) | `.mvn/wrapper/maven-wrapper.properties` | points at Maven 3.9.11 |
| B0b | No test framework | `pom.xml` | JUnit 5 + Surefire |
| B1 | The rainbow coin could never spawn (`ran == 1` checked twice) | `GameController.chooseCoinType` | the second check is `roll == 2` |
| B2 | Pressing DOWN while moving UP reversed the snake into itself | `GameController.isValidTurn` | DOWN rejected only while moving UP |
| B3 | A short snake passed through its own body (check only when body > 4) | `Snake.move` | guard removed; the leaving tail cell is still allowed |
| B4 | Wrapping (Easy mode / blue coin) onto an obstacle did not kill | `Snake.move` | wrap first, then check obstacles |
| B5 | Obstacles placed off the board, never in column 0, and on top of each other | `Obstacle.newObstacles` | `nextInt(x)`, skip taken cells, cap at free cells |
| B6 | After a silver coin the game could not be won, and the next coin spawn froze the game | `Game.decMaxScore` | subtract `num`, not `num - 1` |
| B7 | TAB reset kept the lowered winning score and the old turn sprites | `Game.resetScore`, `GameView.clearTurns` | both restored on reset |
| B8 | ESC to the menu left the old game ticking; the next game started in the old direction | `GameController` | Timeline stopped on ESC; direction reset to LEFT |
| B9 | Snake sprites oversized in fullscreen (`scale * scale`) | `GameView.spriteSize` | size = `multiplier * scale` |
| B10 | The fullscreen key did nothing on most keyboards (`+` sends `EQUALS`) | `GameController.isZoomInKey` | accepts `EQUALS`, `PLUS`, `ADD` (and `SUBTRACT` for `-`) |
| B11 | An unknown difficulty gave speed 0, so the game froze | `Game` constructor | throws `IllegalArgumentException` |

## Implemented but Not Working Properly
_To be completed._

## Features Not Implemented
_To be completed._

## New Java Classes
Tests (`src/test/java/com/comp2042`):
- `GameTest`, `SnakeTest`, `ObstacleTest`, `CoinSpawnTest`, `DirectionTest`, `GameViewTest`, `GameControllerTest`, `ScalingTest`, `ZoomKeyTest`: unit tests for the classes and bugs above.
- `FxToolkit`: starts JavaFX once for tests, because `Snake` and `Coin` load images when they are created.

## Modified Java Classes
- `GameController`: coin choice, direction check and fullscreen keys pulled into testable static methods (B1, B2, B10); ESC and reset fixes (B7, B8).
- `Snake`: `move` rewritten as one border, obstacle and self-collision check instead of four copies (B3, B4).
- `Obstacle`: takes a `Random` (seeded in tests); placement fixed (B5).
- `Game`: winning score fixes (B6, B7); difficulty validation (B11).
- `GameView`: `cellOrigin` / `spriteSize` (B9); `clearTurns` (B7).

## Unexpected Problems
- The provided project did not build at all (B0): first the wrapper 404, then JavaFX 25 needing a newer JDK.
- `Snake` and `Coin` create JavaFX images in their field initialisers, so even model tests need the JavaFX toolkit running (`FxToolkit`). Separating model from view in the refactor removes this.
