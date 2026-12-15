package library.observer;

import java.util.ArrayList;
import java.util.List;

/** Subject: knows its observers only through the LibraryObserver interface. */
public class LibraryEventPublisher {
    private final List<LibraryObserver> observers = new ArrayList<>();

    public void subscribe(LibraryObserver observer) {
        observers.add(observer);
    }

    public void unsubscribe(LibraryObserver observer) {
        observers.remove(observer);
    }

    public void publish(LibraryEvent event) {
        for (LibraryObserver observer : List.copyOf(observers)) {
            observer.update(event);
        }
    }
}
