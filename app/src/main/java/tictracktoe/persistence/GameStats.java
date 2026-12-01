package tictracktoe.persistence;

import tictracktoe.model.Mark;

import java.util.Optional;

public record GameStats(int xWins, int oWins, int draws) {
    public GameStats {
        if (xWins < 0 || oWins < 0 || draws < 0) {
            throw new IllegalArgumentException("Stats counts cannot be negative");
        }
    }

    public static GameStats empty() {
        return new GameStats(0, 0, 0);
    }

    public GameStats recordResult(Optional<Mark> winner) {
        if (winner.isPresent()) {
            if (winner.get() == Mark.X) {
                return new GameStats(xWins + 1, oWins, draws);
            }
            if (winner.get() == Mark.O) {
                return new GameStats(xWins, oWins + 1, draws);
            }
        }
        return new GameStats(xWins, oWins, draws + 1);
    }

    public int xLosses() {
        return oWins;
    }

    public int oLosses() {
        return xWins;
    }

    public int totalGames() {
        return xWins + oWins + draws;
    }
}