package tictracktoe.state;

import tictracktoe.game.Game;
import tictracktoe.model.Player;
import tictracktoe.model.Position;

import java.util.Optional;

public interface GameState {
    GameState play(Game game, Position position);

    Optional<Player> currentPlayer();

    boolean isOver();
}
