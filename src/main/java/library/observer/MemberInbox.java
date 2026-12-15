package library.observer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MemberInbox implements LibraryObserver {
    private final Map<String, List<String>> messages = new HashMap<>();

    @Override
    public void update(LibraryEvent event) {
        messages.computeIfAbsent(event.memberId(), id -> new ArrayList<>()).add(event.message());
    }

    public List<String> messagesFor(String memberId) {
        return List.copyOf(messages.getOrDefault(memberId, List.of()));
    }
}
