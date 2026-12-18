package delivery;

import java.util.Map;

public final class AlwaysAcceptDecision implements MissingItemsDecision {
    @Override
    public boolean acceptWithout(Map<Product, Integer> missingItems) {
        return true; // всегда не добавлять товары
    }
}
