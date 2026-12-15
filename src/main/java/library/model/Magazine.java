package library.model;

public class Magazine extends LibraryItem {
    public Magazine(String id, String title) {
        super(id, title);
    }

    @Override
    public int loanDays() {
        return 3;
    }

    @Override
    public String type() {
        return "magazine";
    }
}
