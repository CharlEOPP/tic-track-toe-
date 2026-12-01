package tictracktoe;

import tictracktoe.command.CommandHistory;
import tictracktoe.game.Game;
import tictracktoe.model.Board;
import tictracktoe.model.HumanPlayer;
import tictracktoe.model.Mark;
import tictracktoe.model.MoveSource;
import tictracktoe.model.Player;
import tictracktoe.persistence.FileStatsRepository;
import tictracktoe.persistence.StatsTracker;
import tictracktoe.ui.ConsoleGame;
import tictracktoe.ui.ConsoleMoveSource;
import tictracktoe.ui.ConsoleView;
import tictracktoe.win.ColumnWinCondition;
import tictracktoe.win.DiagonalWinCondition;
import tictracktoe.win.RowWinCondition;
import tictracktoe.win.WinChecker;

import java.io.PrintStream;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

/** Entry point and composition root: every object is created and wired together here. */
public class App {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        PrintStream out = System.out;
        MoveSource keyboard = new ConsoleMoveSource(input, out);
        StatsTracker statsTracker = new StatsTracker(new FileStatsRepository(Path.of("data", "stats.txt")));

        out.println(statsTracker.summary());
        out.print("Name for X: ");
        Player playerX = new HumanPlayer(input.nextLine().trim(), Mark.X, keyboard);
        out.print("Name for O: ");
        Player playerO = new HumanPlayer(input.nextLine().trim(), Mark.O, keyboard);

        do {
            playOneGame(playerX, playerO, statsTracker, out);
            out.println(statsTracker.summary());
            out.print("Play again? (y/n): ");
        } while (input.nextLine().trim().equalsIgnoreCase("y"));
    }

    private static void playOneGame(Player playerX, Player playerO, StatsTracker statsTracker,PrintStream out) {
        Board board = new Board();
        ConsoleView view = new ConsoleView(out);
        board.addObserver(view);

        WinChecker winChecker = new WinChecker(List.of(
                new RowWinCondition(),
                new ColumnWinCondition(),
                new DiagonalWinCondition()));

        Game game = new Game(board, winChecker, new CommandHistory(), playerX, playerO);
        game.addObserver(view);
        game.addObserver(statsTracker);

        new ConsoleGame(game, view, out).run();
    }
}