package tictracktoe;

import tictracktoe.command.CommandHistory;
import tictracktoe.game.Game;
import tictracktoe.model.Board;
import tictracktoe.model.HumanPlayer;
import tictracktoe.model.Mark;
import tictracktoe.model.MoveSource;
import tictracktoe.model.Player;
import tictracktoe.ui.ConsoleGame;
import tictracktoe.ui.ConsoleMoveSource;
import tictracktoe.ui.ConsoleView;
import tictracktoe.win.ColumnWinCondition;
import tictracktoe.win.DiagonalWinCondition;
import tictracktoe.win.RowWinCondition;
import tictracktoe.win.WinChecker;

import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

/** Entry point and composition root: every object is created and wired together here. */
public class App {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        PrintStream out = System.out;
        MoveSource keyboard = new ConsoleMoveSource(input, out);

        out.print("Name for X: ");
        Player playerX = new HumanPlayer(input.nextLine().trim(), Mark.X, keyboard);
        out.print("Name for O: ");
        Player playerO = new HumanPlayer(input.nextLine().trim(), Mark.O, keyboard);

        do {
            playOneGame(playerX, playerO, out);
            out.print("Play again? (y/n): ");
        } while (input.nextLine().trim().equalsIgnoreCase("y"));
    }

    private static void playOneGame(Player playerX, Player playerO, PrintStream out) {
        Board board = new Board();
        ConsoleView view = new ConsoleView(out);
        board.addObserver(view);

        WinChecker winChecker = new WinChecker(List.of(
                new RowWinCondition(),
                new ColumnWinCondition(),
                new DiagonalWinCondition()));

        Game game = new Game(board, winChecker, new CommandHistory(), playerX, playerO);
        game.addObserver(view);
        // TODO once persistence is merged: game.addObserver(statsTracker);

        new ConsoleGame(game, view, out).run();
    }
}
