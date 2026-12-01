package tictracktoe.ui;

import tictracktoe.model.Board;
import tictracktoe.model.MoveSource;
import tictracktoe.model.Player;
import tictracktoe.model.Position;

import java.io.PrintStream;
import java.util.Scanner;

/** Reads a human player's move from the console: "row col" counting from 1, or "u" to undo. */
public class ConsoleMoveSource implements MoveSource {
    private static final String UNDO = "u";

    private final Scanner input;
    private final PrintStream out;

    public ConsoleMoveSource(Scanner input, PrintStream out) {
        this.input = input;
        this.out = out;
    }

    @Override
    public Position nextMove(Player player, Board board) {
        while (true) {
            out.print(player.getName() + " (" + player.getMark().symbol()
                    + "), enter row and column 1-" + board.size() + ", or u to undo: ");
            String line = input.nextLine().trim();
            if (line.equalsIgnoreCase(UNDO)) {
                throw new UndoRequestedException();
            }
            try {
                return parse(line);
            } catch (IllegalArgumentException e) {
                out.println("Please type two numbers with a space in between, like: 2 3");
            }
        }
    }

    private Position parse(String line) {
        String[] parts = line.split("\\s+");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Expected two numbers");
        }
        return new Position(Integer.parseInt(parts[0]) - 1, Integer.parseInt(parts[1]) - 1);
    }
}
