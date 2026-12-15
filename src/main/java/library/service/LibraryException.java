package library.service;

/** A lending rule was broken; the message is meant for the user. */
public class LibraryException extends RuntimeException {
    public LibraryException(String message) {
        super(message);
    }
}
