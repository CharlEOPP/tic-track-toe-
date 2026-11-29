package tictracktoe.game;

import org.junit.jupiter.api.Test;
import tictracktoe.model.HumanPlayer;
import tictracktoe.model.Mark;
import tictracktoe.model.Player;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class GameResultTest {
    private final Player x = new HumanPlayer("Charlie", Mark.X, (player, board) -> null);
    private final Player o = new HumanPlayer("Abdi", Mark.O, (player, board) -> null);

    @Test
    public void resultWithNoWinnerIsADraw() {
        GameResult result = new GameResult(x, o, Optional.empty());
        assertTrue(result.isDraw());
    }

    @Test
    public void resultWithAWinnerIsNotADraw() {
        GameResult result = new GameResult(x, o, Optional.of(x));
        assertFalse(result.isDraw());
    }
}