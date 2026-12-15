package library.command;

/** Command: a member's action as an object that can be reversed. */
public interface LibraryCommand {
    String execute();

    void undo();

    String label();
}
