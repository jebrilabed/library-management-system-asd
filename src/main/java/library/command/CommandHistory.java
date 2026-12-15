package library.command;

import java.util.ArrayDeque;
import java.util.Deque;

/** Invoker: runs commands and remembers the ones that succeeded. */
public class CommandHistory {
    private final Deque<LibraryCommand> done = new ArrayDeque<>();

    public String run(LibraryCommand command) {
        String result = command.execute();
        done.push(command);
        return result;
    }

    public String undoLast() {
        LibraryCommand command = done.peek();
        if (command == null) {
            return "Nothing to undo.";
        }
        // A command that can no longer be undone is dropped so it does not block older ones.
        done.pop();
        command.undo();
        return "Undone: " + command.label();
    }

    public void clear() {
        done.clear();
    }
}
