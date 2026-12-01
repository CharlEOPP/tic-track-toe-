package tictracktoe.persistence;

import tictracktoe.game.GameResult;
import tictracktoe.model.Player;
import tictracktoe.observer.GameObserver;

import java.util.Objects;

public class StatsTracker implements GameObserver {
    private final StatsRepository repository;
    private GameStats currentStats;

    public StatsTracker(StatsRepository repository) {
        this.repository = Objects.requireNonNull(repository, "repository must not be null");
        this.currentStats = repository.load();
    }

    @Override
    public void onGameOver(GameResult result) {
        Objects.requireNonNull(result, "result must not be null");
        currentStats = currentStats.recordResult(result.winner().map(Player::getMark));
        repository.save(currentStats);
    }

    public GameStats getStats() {
        return currentStats;
    }

    public String summary() {
        return String.format(
                "All-Time Record -> X: %dW-%dL | O: %dW-%dL | Draws: %d (Total: %d)",
                currentStats.xWins(), currentStats.xLosses(),
                currentStats.oWins(), currentStats.oLosses(),
                currentStats.draws(), currentStats.totalGames()
        );
    }
}