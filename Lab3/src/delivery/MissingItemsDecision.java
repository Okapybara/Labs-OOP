package delivery;

import java.util.Map;

public interface MissingItemsDecision {
    // да - согласен получить заказ без товаров, нет - отказывается от заказа
    boolean acceptWithout(Map<Product, Integer> missingItems); // товар + количество кот не хватает
}
