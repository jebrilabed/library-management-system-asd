package library.observer;

/** Observer: anyone who wants to hear about library events. */
public interface LibraryObserver {
    void update(LibraryEvent event);
}
