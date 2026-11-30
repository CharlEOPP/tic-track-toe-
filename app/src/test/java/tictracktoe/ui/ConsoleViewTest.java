package tictracktoe.ui;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tictracktoe.game.GameResult;
import tictracktoe.model.Board;
import tictracktoe.model.HumanPlayer;
import tictracktoe.model.Mark;
import tictracktoe.model.Player;
import tictracktoe.model.Position;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class ConsoleViewTest {
    private ByteArrayOutputStream output;
    private ConsoleView view;
    private Board board;
    private final Player charlie = new HumanPlayer("Charlie", Mark.X, (player, board) -> null);
    private final Player abdirahman = new HumanPlayer("Abdirahman", Mark.O, (player, board) -> null);

    @BeforeEach
    public void setUp() {
        output = new ByteArrayOutputStream();
        view = new ConsoleView(new PrintStream(output));
        board = new Board();
    }

    @Test
    public void rendersMarksInAGrid() {
        board.place(new Position(0, 0), Mark.X);
        board.place(new Position(1, 1), Mark.O);

        String expected =
                " X |   |   \n" +
                        "---+---+---\n" +
                        "   | O |   \n" +
                        "---+---+---\n" +
                        "   |   |   \n";
        assertEquals(expected, view.render(board));
    }

    @Test
    public void redrawsWhenTheBoardChanges() {
        board.addObserver(view);
        board.place(new Position(2, 2), Mark.X);
        assertTrue(output.toString().contains("   |   | X "));
    }

    @Test
    public void announcesTheWinner() {
        view.onGameOver(new GameResult(charlie, abdirahman, Optional.of(charlie)));
        assertTrue(output.toString().contains("Charlie wins!"));
    }

    @Test
    public void announcesADraw() {
        view.onGameOver(new GameResult(charlie, abdirahman, Optional.empty()));
        assertTrue(output.toString().contains("It's a draw!"));
    }
}