package tictracktoe.game;

import tictracktoe.command.Command;
import tictracktoe.command.CommandHistory;
import tictracktoe.model.Board;
import tictracktoe.model.Player;
import tictracktoe.model.Position;
import tictracktoe.observer.GameObserver;
import tictracktoe.state.GameOverState;
import tictracktoe.state.GameState;
import tictracktoe.state.PlayerTurnState;
import tictracktoe.win.WinChecker;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Optional;

public class Game {
    private final Board board;
    private final WinChecker winChecker;
    private final CommandHistory history;
    private final Player playerX;
    private final Player playerO;
    private final Deque<GameState> previousStates = new ArrayDeque<>();
    private final List<GameObserver> observers = new ArrayList<>();
    private GameState state;

    public Game(Board board, WinChecker winChecker, CommandHistory history, Player playerX, Player playerO) {
        this.board = board;
        this.winChecker = winChecker;
        this.history = history;
        this.playerX = playerX;
        this.playerO = playerO;
        this.state = new PlayerTurnState(playerX, playerO);
    }

    public void play(Position position) {
        GameState next = state.play(this, position);
        previousStates.push(state);
        state = next;
    }

    public void undo() {
        if (isOver()) {
            throw new IllegalStateException("Can't undo after the game is over");
        }
        history.undo();
        state = previousStates.pop();
    }

    public boolean canUndo() {
        return !isOver() && history.canUndo();
    }

    public boolean isOver() {
        return state.isOver();
    }

    public Optional<Player> currentPlayer() {
        return state.currentPlayer();
    }

    public Board getBoard() {
        return board;
    }

    public void addObserver(GameObserver observer) {
        observers.add(observer);
    }

    public void execute(Command command) {
        history.execute(command);
    }

    public boolean isWinner(Player player) {
        return winChecker.isWinner(board, player.getMark());
    }

     public GameState end(Optional<Player> winner) {
        GameResult result = new GameResult(playerX, playerO, winner);
        for (GameObserver observer : observers) {
            observer.onGameOver(result);
        }
        return new GameOverState(result);
    }
}
