package tictracktoe.ui;

import org.junit.jupiter.api.Test;
import tictracktoe.command.CommandHistory;
import tictracktoe.game.Game;
import tictracktoe.model.Board;
import tictracktoe.model.HumanPlayer;
import tictracktoe.model.Mark;
import tictracktoe.model.MoveSource;
import tictracktoe.win.WinChecker;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

public class ConsoleGameTest {

    /** Plays one whole game from typed input and returns everything printed. */
    private String play(String typed) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(output);
        MoveSource keyboard = new ConsoleMoveSource(new Scanner(typed), out);

        Board board = new Board();
        ConsoleView view = new ConsoleView(out);
        board.addObserver(view);
        Game game = new Game(board, new WinChecker(), new CommandHistory(),
                new HumanPlayer("Charlie", Mark.X, keyboard),
                new HumanPlayer("Abdirahman", Mark.O, keyboard));
        game.addObserver(view);

        new ConsoleGame(game, view, out).run();
        return output.toString();
    }

    @Test
    public void playsAFullGameToAWin() {
        // X takes the top row: 1 1, 1 2, 1 3. O plays 2 1 and 2 2.
        String output = play("1 1\n2 1\n1 2\n2 2\n1 3\n");
        assertTrue(output.contains("Charlie wins!"));
    }

    @Test
    public void takenSquareAsksTheSamePlayerAgain() {
        String output = play("1 1\n1 1\n2 1\n1 2\n2 2\n1 3\n");
        assertTrue(output.contains("taken or off the board"));
        assertTrue(output.contains("Charlie wins!"));
    }

    @Test
    public void undoBeforeAnyMoveSaysNothingToUndo() {
        String output = play("u\n1 1\n2 1\n1 2\n2 2\n1 3\n");
        assertTrue(output.contains("Nothing to undo."));
        assertTrue(output.contains("Charlie wins!"));
    }

    @Test
    public void undoTakesBackTheLastMove() {
        // O plays 3 3, takes it back, and plays 2 1 instead. If undo failed, 2 2 would be O's
        // third move and X's 1 3 would come one turn too late to win.
        String output = play("1 1\n3 3\nu\n2 1\n1 2\n2 2\n1 3\n");
        assertTrue(output.contains("Charlie wins!"));
    }
}
