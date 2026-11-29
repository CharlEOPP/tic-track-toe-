package tictracktoe.state;

import tictracktoe.command.MoveCommand;
import tictracktoe.game.Game;
import tictracktoe.model.Player;
import tictracktoe.model.Position;

import java.util.Optional;

public class PlayerTurnState implements GameState {
    private final Player current;
    private final Player waiting;

    public PlayerTurnState(Player current, Player waiting) {
        this.current = current;
        this.waiting = waiting;
    }

    @Override
    public GameState play(Game game, Position position) {
        game.execute(new MoveCommand(game.getBoard(), position, current.getMark()));

        if (game.isWinner(current)) {
            return game.end(Optional.of(current));
        }
        if (game.getBoard().isFull()) {
            return game.end(Optional.empty());
        }
        return new PlayerTurnState(waiting, current);
    }

    @Override
    public Optional<Player> currentPlayer() {
        return Optional.of(current);
    }

    @Override
    public boolean isOver() {
        return false;
    }
}
