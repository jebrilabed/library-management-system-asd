package library.model;

public abstract class LibraryItem implements CatalogueComponent {
    private final String id;
    private final String title;

    protected LibraryItem(String id, String title) {
        this.id = id;
        this.title = title;
    }

    public String id() {
        return id;
    }

    public String title() {
        return title;
    }

    /** Each item type has its own basic loan length. */
    public abstract int loanDays();

    public abstract String type();

    @Override
    public String describe(String indent) {
        return indent + "[" + id + "] " + title + " (" + type() + ", " + loanDays() + " days)\n";
    }
}
