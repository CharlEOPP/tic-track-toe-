package tictracktoe.observer;

import tictracktoe.game.GameResult;

public interface GameObsserver {
    void onGameOver(GameResult result);
}
