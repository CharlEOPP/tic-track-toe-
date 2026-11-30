package tictracktoe.ui;

import org.junit.jupiter.api.Test;
import tictracktoe.model.Board;
import tictracktoe.model.HumanPlayer;
import tictracktoe.model.Mark;
import tictracktoe.model.MoveSource;
import tictracktoe.model.Player;
import tictracktoe.model.Position;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

public class ConsoleMoveSourceTest {
    private ByteArrayOutputStream output;

    private Player playerWhoTypes(String typed) {
        output = new ByteArrayOutputStream();
        MoveSource keyboard = new ConsoleMoveSource(new Scanner(typed), new PrintStream(output));
        return new HumanPlayer("Charlie", Mark.X, keyboard);
    }

    @Test
    public void readsRowAndColumnCountingFromOne() {
        Player player = playerWhoTypes("2 3\n");
        assertEquals(new Position(1, 2), player.chooseMove(new Board()));
    }

    @Test
    public void asksAgainUntilTheInputIsValid() {
        Player player = playerWhoTypes("abc\n0 0\n1 1\n");
        assertEquals(new Position(0, 0), player.chooseMove(new Board()));
        assertTrue(output.toString().contains("Please type two numbers"));
    }

    @Test
    public void typingURequestsAnUndo() {
        Player player = playerWhoTypes("u\n");
        assertThrows(UndoRequestedException.class, () -> player.chooseMove(new Board()));
    }
}
