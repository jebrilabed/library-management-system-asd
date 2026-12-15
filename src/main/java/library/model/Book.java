package library.model;

public class Book extends LibraryItem {
    public Book(String id, String title) {
        super(id, title);
    }

    @Override
    public int loanDays() {
        return 14;
    }

    @Override
    public String type() {
        return "book";
    }
}
