package tictracktoe.state;

import tictracktoe.game.Game;
import tictracktoe.game.GameResult;
import tictracktoe.model.Player;
import tictracktoe.model.Position;

import java.util.Optional;

public class GameOverState implements GameState {
    private final GameResult result;

    public GameOverState(GameResult result) {
        this.result = result;
    }

    @Override
    public GameState play(Game game, Position position) {
        throw new IllegalStateException("The game is over");
    }

    @Override
    public Optional<Player> currentPlayer() {
        return Optional.empty();
    }

    @Override
    public boolean isOver() {
        return true;
    }

    public GameResult getResult() {
        return result;
    }
}
