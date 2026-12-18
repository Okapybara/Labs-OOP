package delivery;

import java.util.HashMap;
import java.util.Map;

public final class Supplier {
    private final String name;
    private final Map<Product, Integer> stock = new HashMap<>(); // пустой запас

    public Supplier(String name) {
        this.name = name;
    }

    // поставщик закупает у себя
    public void produce(Product product, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Количество должно быть положительным");
        }
        if (stock.containsKey(product)) {
            int oldQuantity = stock.get(product);
            stock.put(product, oldQuantity + quantity);
        }
        else {
            stock.put(product, quantity);
        }
    }

    // везет товар
    int deliver(Product product, int requested) {
        if (requested <= 0) {
            throw new IllegalArgumentException("Количество для поставки должно быть положительным");
        }
        int available = getStock(product);
        int delivered = Math.min(available, requested);
        stock.put(product, available - delivered);
        System.out.println("Поставщик " + name + " привёз " + product + ": " + delivered + " из " + requested);
        return delivered;
    }

    public int getStock(Product product) {
        return stock.getOrDefault(product, 0);
    }

    public String getName() {
        return name;
    }
}
