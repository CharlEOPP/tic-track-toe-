package tictracktoe.game;

import tictracktoe.model.Player;

import java.util.Optional;

public record GameResult(Player playerX, Player playerO, Optional<Player> winner) {
    public boolean isDraw() {
        return winner.isEmpty();
    }

}
