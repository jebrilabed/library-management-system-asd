package library.observer;

import java.util.ArrayList;
import java.util.List;

public class AuditLog implements LibraryObserver {
    private final List<String> entries = new ArrayList<>();

    @Override
    public void update(LibraryEvent event) {
        entries.add((entries.size() + 1) + ". " + event.type() + " " + event.memberId() + ": " + event.message());
    }

    public List<String> entries() {
        return List.copyOf(entries);
    }
}
