package delivery;

import java.util.Objects;

public final class Product {
    private final int id;
    private final String name;

    public Product(int id, String name) {
        if (id <= 0) {
            throw new IllegalArgumentException("id товара должен быть положительным");
        }
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Product)) {
            return false;
        }
        return id == ((Product) other).id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return name;
    }
}
