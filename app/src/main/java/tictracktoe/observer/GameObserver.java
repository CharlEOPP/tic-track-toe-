package tictracktoe.observer;

import tictracktoe.game.GameResult;

public interface GameObserver {
    void onGameOver(GameResult result);
}
