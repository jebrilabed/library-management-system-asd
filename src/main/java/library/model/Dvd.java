package library.model;

public class Dvd extends LibraryItem {
    public Dvd(String id, String title) {
        super(id, title);
    }

    @Override
    public int loanDays() {
        return 7;
    }

    @Override
    public String type() {
        return "DVD";
    }
}
