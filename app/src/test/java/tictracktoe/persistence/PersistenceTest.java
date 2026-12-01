package tictracktoe.persistence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tictracktoe.game.GameResult;
import tictracktoe.model.HumanPlayer;
import tictracktoe.model.Mark;
import tictracktoe.model.Player;
import tictracktoe.model.Position;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class PersistenceTest {

    @TempDir
    Path tempDir;

    @Test
    void loadsEmptyStatsWhenFileDoesNotExist() {
        StatsRepository repo = new FileStatsRepository(tempDir.resolve("missing.txt"));
        GameStats stats = repo.load();

        assertEquals(0, stats.xWins());
        assertEquals(0, stats.oWins());
        assertEquals(0, stats.draws());
        assertEquals(0, stats.totalGames());
    }

    @Test
    void persistsWinsLossesAndDrawsAcrossSessions() {
        Path statsFile = tempDir.resolve("nested/stats.txt");
        Player x = new HumanPlayer("Abdi", Mark.X, (board, mark) -> new Position(0, 0));
        Player o = new HumanPlayer("Charlie", Mark.O, (board, mark) -> new Position(0, 1));

        StatsTracker sessionOne = new StatsTracker(new FileStatsRepository(statsFile));
        sessionOne.onGameOver(new GameResult(x, o, Optional.of(x)));
        sessionOne.onGameOver(new GameResult(x, o, Optional.of(o)));
        sessionOne.onGameOver(new GameResult(x, o, Optional.empty()));

        StatsTracker sessionTwo = new StatsTracker(new FileStatsRepository(statsFile));
        GameStats loaded = sessionTwo.getStats();

        assertEquals(1, loaded.xWins());
        assertEquals(1, loaded.xLosses());
        assertEquals(1, loaded.oWins());
        assertEquals(1, loaded.oLosses());
        assertEquals(1, loaded.draws());
        assertEquals(3, loaded.totalGames());
        assertTrue(sessionTwo.summary().contains("X: 1W-1L | O: 1W-1L | Draws: 1"));
    }

    @Test
    void throwsOnCorruptedFileOrNegativeStats() throws IOException {
        Path corruptFile = tempDir.resolve("corrupt.txt");
        Files.writeString(corruptFile, "xWins=bad\n");
        StatsRepository repo = new FileStatsRepository(corruptFile);

        assertThrows(IllegalStateException.class, repo::load);
        assertThrows(IllegalArgumentException.class, () -> new GameStats(-1, 0, 0));
    }
}