package delivery;

import java.util.Map;

public final class AlwaysDeclineDecision implements MissingItemsDecision {
    @Override
    public boolean acceptWithout(Map<Product, Integer> missingItems) {
        return false; // отказ от заказа
    }
}
