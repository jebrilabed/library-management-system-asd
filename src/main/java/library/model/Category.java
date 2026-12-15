package library.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Category implements CatalogueComponent {
    private final String name;
    private final List<CatalogueComponent> children = new ArrayList<>();

    public Category(String name) {
        this.name = name;
    }

    public Category add(CatalogueComponent child) {
        children.add(child);
        return this;
    }

    public Optional<LibraryItem> findItem(String id) {
        for (CatalogueComponent child : children) {
            if (child instanceof LibraryItem item && item.id().equalsIgnoreCase(id)) {
                return Optional.of(item);
            }
            if (child instanceof Category category) {
                Optional<LibraryItem> found = category.findItem(id);
                if (found.isPresent()) {
                    return found;
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public String describe(String indent) {
        StringBuilder text = new StringBuilder(indent + name + "\n");
        for (CatalogueComponent child : children) {
            text.append(child.describe(indent + "  "));
        }
        return text.toString();
    }
}
