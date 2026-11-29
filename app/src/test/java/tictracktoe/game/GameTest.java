package tictracktoe.game;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tictracktoe.command.CommandHistory;
import tictracktoe.model.Board;
import tictracktoe.model.HumanPlayer;
import tictracktoe.model.InvalidMoveException;
import tictracktoe.model.Mark;
import tictracktoe.model.MoveSource;
import tictracktoe.model.Player;
import tictracktoe.model.Position;
import tictracktoe.win.WinChecker;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GameTest {
    private Game game;
    private Player charlie;
    private final List<GameResult> results = new ArrayList<>();

    @BeforeEach
    public void setUp() {
        MoveSource unused = (player, board) -> {
            throw new UnsupportedOperationException("Tests call game.play directly");
        };
        charlie = new HumanPlayer("Charlie", Mark.X, unused);
        Player abdirahman = new HumanPlayer("Abdirahman", Mark.O, unused);

        game = new Game(new Board(), new WinChecker(), new CommandHistory(), charlie, abdirahman);
        game.addObserver(results::add);
    }

    private void play(int row, int col) {
        game.play(new Position(row, col));
    }

    @Test
    public void xMovesFirst() {
        assertEquals(Mark.X, game.currentPlayer().orElseThrow().getMark());
    }

    @Test
    public void turnPassesToOAfterXMoves() {
        play(0, 0);
        assertEquals(Mark.O, game.currentPlayer().orElseThrow().getMark());
    }

    @Test
    public void invalidMoveKeepsTheSameTurn() {
        play(0, 0);
        assertThrows(InvalidMoveException.class, () -> play(0, 0));
        assertEquals(Mark.O, game.currentPlayer().orElseThrow().getMark());
    }

    @Test
    public void undoRestoresCellAndTurn() {
        play(1, 1);
        game.undo();

        assertTrue(game.getBoard().isEmpty(new Position(1, 1)));
        assertEquals(Mark.X, game.currentPlayer().orElseThrow().getMark());
    }

    @Test
    public void winEndsGameAndNotifiesObservers() {
        play(0, 0); // X
        play(1, 0); // O
        play(0, 1); // X
        play(1, 1); // O
        play(0, 2); // X wins the top row

        assertTrue(game.isOver());
        assertEquals(1, results.size());
        assertEquals(charlie, results.get(0).winner().orElseThrow());
    }

    @Test
    public void fullBoardWithNoWinnerIsADraw() {
        // X O X
        // X O O
        // O X X
        play(0, 0); play(0, 1); play(0, 2);
        play(1, 1); play(1, 0); play(1, 2);
        play(2, 1); play(2, 0); play(2, 2);

        assertTrue(game.isOver());
        assertTrue(results.get(0).isDraw());
    }

    @Test
    public void movesAfterGameOverAreRejected() {
        play(0, 0); play(1, 0); play(0, 1); play(1, 1); play(0, 2);
        assertThrows(IllegalStateException.class, () -> play(2, 2));
    }

    @Test
    public void undoAfterGameOverIsRejected() {
        play(0, 0); play(1, 0); play(0, 1); play(1, 1); play(0, 2);
        assertThrows(IllegalStateException.class, () -> game.undo());
    }
}