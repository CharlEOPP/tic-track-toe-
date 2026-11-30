package tictracktoe.ui;

import tictracktoe.game.GameResult;
import tictracktoe.model.Board;
import tictracktoe.model.Position;
import tictracktoe.observer.BoardObserver;
import tictracktoe.observer.GameObserver;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Observer pattern: redraws the board on every change and announces the result when a game ends. */
public class ConsoleView implements BoardObserver, GameObserver {
    private final PrintStream out;

    public ConsoleView(PrintStream out) {
        this.out = out;
    }

    @Override
    public void onBoardChanged(Board board, Position changed) {
        out.println(render(board));
    }

    @Override
    public void onGameOver(GameResult result) {
        out.println(result.winner()
                .map(winner -> winner.getName() + " wins!")
                .orElse("It's a draw!"));
    }

    public String render(Board board) {
        List<String> rows = new ArrayList<>();
        for (int row = 0; row < board.size(); row++) {
            List<String> cells = new ArrayList<>();
            for (int col = 0; col < board.size(); col++) {
                cells.add(" " + board.getMark(new Position(row, col)).symbol() + " ");
            }
            rows.add(String.join("|", cells));
        }
        String divider = String.join("+", Collections.nCopies(board.size(), "---"));
        return String.join("\n" + divider + "\n", rows) + "\n";
    }
}
