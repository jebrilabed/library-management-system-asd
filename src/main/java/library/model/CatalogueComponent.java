package library.model;

/** A node of the catalogue tree, so categories and items can be printed the same way. */
public interface CatalogueComponent {
    String describe(String indent);
}
