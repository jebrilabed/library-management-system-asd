package library.observer;

import java.util.ArrayList;
import java.util.List;

/** Shows the librarian only the events that need action at the desk. */
public class LibrarianDashboard implements LibraryObserver {
    private final List<String> tasks = new ArrayList<>();

    @Override
    public void update(LibraryEvent event) {
        if (event.type() == EventType.READY_FOR_PICKUP || event.type() == EventType.OVERDUE
                || event.type() == EventType.CORRECTION) {
            tasks.add(event.type() + ": " + event.memberId() + " - " + event.message());
        }
    }

    public List<String> tasks() {
        return List.copyOf(tasks);
    }
}
