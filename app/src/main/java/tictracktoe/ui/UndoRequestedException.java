package tictracktoe.ui;

/** Thrown by ConsoleMoveSource when the player types "u" instead of a move. */
public class UndoRequestedException extends RuntimeException {
    public UndoRequestedException() {
        super("Undo requested");
    }
}