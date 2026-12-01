# Tic-Track-Toe

Two-player tic-tac-toe in Java that tracks wins, losses, and draws across sessions.

**Team:** Charlie Copp, Abdirahman Ebiso

## Build & Run

Requires JDK 17 or newer.

```bash
./gradlew run     # play
./gradlew test    # run tests
```

## Gameplay & Controls

* **Session Setup:** At launch, the app loads the all-time `X`/`O` record and prompts for Player X and Player O names.
* **Taking Turns & Undo:** Follow the console prompt to enter board coordinates, or type `undo` to roll back the most recent move and restore the previous player's turn (available until a round ends).
* **Persistence:** When each round ends in a win or draw, updated totals are automatically saved to `data/stats.txt` and reloaded the next time the application starts.

## Project Layout

| Package | Purpose |
|---|---|
| `tictracktoe.game` | Core game orchestration (`Game`, `GameResult`) |
| `tictracktoe.model` | `Board`, `Position`, `Mark`, `Player`, `HumanPlayer`, `MoveSource` |
| `tictracktoe.command` | Command pattern: move execution and undo (`Command`, `MoveCommand`, `CommandHistory`) |
| `tictracktoe.state` | State pattern: turn and game-over lifecycle (`GameState`, `PlayerTurnState`, `GameOverState`) |
| `tictracktoe.win` | Strategy pattern: configurable win conditions (`WinCondition`, `WinChecker`) |
| `tictracktoe.observer` | Observer pattern: board and game-over events (`BoardObserver`, `GameObserver`) |
| `tictracktoe.persistence` | Cross-session win/loss stats storage (`StatsTracker`, `StatsRepository`, `FileStatsRepository`) |
| `tictracktoe.ui` | Console view, move input, and game loop (`ConsoleGame`, `ConsoleView`, `ConsoleMoveSource`) |


## Design Patterns

* **Command (`tictracktoe.command`):** Encapsulates a player's board placement into standalone `MoveCommand` objects implementing `Command`. `CommandHistory` maintains a stack of executed commands so moves can be cleanly reverted via `undo()`.
* **Observer (`tictracktoe.observer`):** Decouples core game logic from presentation and persistence. `Board` notifies `BoardObserver` listeners (`ConsoleView`) whenever a mark is placed or cleared, and `Game` notifies `GameObserver` listeners (`ConsoleView` and `StatsTracker`) when a round finishes so the board renders and stats persist automatically.
* **State (`tictracktoe.state`):** Manages game lifecycle transitions polymorphically through `GameState`. `Game` delegates move execution and turn progression to `PlayerTurnState` (alternating between `X` and `O`) and transitions to `GameOverState` once a win or draw occurs, preventing further moves or undos.
* **Strategy (`tictracktoe.win`):** Isolates win-detection rules behind the `WinCondition` interface (`RowWinCondition`, `ColumnWinCondition`, `DiagonalWinCondition`). `WinChecker` evaluates a list of injected strategies, making it straightforward to add or swap win rules without modifying `Game` or `Board`.

## OO Principles

* **Programming to Abstractions:** Core classes depend on interfaces (`Command`, `GameState`, `WinCondition`, `BoardObserver`, `GameObserver`, `Player`, `MoveSource`, `StatsRepository`) rather than concrete implementations.
* **Polymorphism:** `CommandHistory` invokes `execute()` and `undo()` on generic `Command` references, `WinChecker` evaluates any `WinCondition`, and `Game` delegates turn behavior to the active `GameState` without conditional type checks.
* **Dependency Injection:** `App` serves as the composition root, wiring dependencies via constructors—injecting `MoveSource` into `HumanPlayer`, `WinCondition` strategies into `WinChecker`, `Board`/`WinChecker`/`CommandHistory`/`Player` instances into `Game`, and `StatsRepository` into `StatsTracker`.

## Testing & Coverage

* **Unit Tests:** JUnit 5 suites under `app/src/test/java/tictracktoe` cover core domain packages (`model`, `command`, `win`, `observer`, `game`, `persistence`, and `ui`).
* **Isolated File Testing:** `PersistenceTest` uses JUnit's `@TempDir` to verify file creation, cross-session stat persistence, and corrupted-file error handling in temporary directories without modifying live `data/stats.txt` records.
* **Coverage Verification:** Run `./gradlew test` from the terminal or **Run 'Tests in 'tictracktoe'' with Coverage** in IntelliJ IDEA to verify method coverage across core domain packages.

## Extensibility

* **AI Opponents:** `HumanPlayer` implements `Player` and delegates input to `MoveSource`, allowing an AI player to be added by implementing `Player` or `MoveSource` without changing `Game` or `ConsoleGame`.
* **Custom Board Sizes & Win Rules:** `Board` accepts custom dimensions (`new Board(size)`) and `WinChecker` evaluates any injected list of `WinCondition` implementations.
* **Alternative Storage Backends:** `StatsTracker` interacts strictly with the `StatsRepository` interface, allowing `FileStatsRepository` to be swapped for JSON or database persistence without altering game logic.