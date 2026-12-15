package library.observer;

public record LibraryEvent(EventType type, String memberId, String message) {
}
