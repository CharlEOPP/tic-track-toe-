package tictracktoe.ui;

import tictracktoe.game.Game;
import tictracktoe.model.InvalidMoveException;
import tictracktoe.model.Player;

import java.io.PrintStream;

/** Runs one game in the console: asks the current player for a move until the game is over. */
public class ConsoleGame {
    private final Game game;
    private final ConsoleView view;
    private final PrintStream out;

    public ConsoleGame(Game game, ConsoleView view, PrintStream out) {
        this.game = game;
        this.view = view;
        this.out = out;
    }

    public void run() {
        out.println(view.render(game.getBoard()));
        while (!game.isOver()) {
            Player player = game.currentPlayer().orElseThrow();
            try {
                game.play(player.chooseMove(game.getBoard()));
            } catch (UndoRequestedException e) {
                undo();
            } catch (InvalidMoveException e) {
                out.println("That square is taken or off the board. Try again.");
            }
        }
    }

    private void undo() {
        if (game.canUndo()) {
            game.undo();
        } else {
            out.println("Nothing to undo.");
        }
    }
}
