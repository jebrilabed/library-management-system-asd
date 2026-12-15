package library.model;

import java.time.LocalDate;

/** Simulated date, so overdue cases can be shown and tested without waiting. */
public class LibraryClock {
    private LocalDate today;

    public LibraryClock(LocalDate start) {
        today = start;
    }

    public LocalDate today() {
        return today;
    }

    public void advance(int days) {
        if (days < 0) {
            throw new IllegalArgumentException("Time cannot go backwards.");
        }
        today = today.plusDays(days);
    }
}
