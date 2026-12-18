package delivery;

import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class DeliveryService {
    private final Clock clock;
    private final List<Warehouse> warehouses = new ArrayList<>();
    private final List<Order> orders = new ArrayList<>();

    public DeliveryService(LocalTime startTime) {
        this.clock = new Clock(startTime);
    }

    // создает склад
    public Warehouse createWarehouse(String name, Location location, WorkingHours hours) {
        Warehouse warehouse = new Warehouse(name, location, hours, clock);
        warehouses.add(warehouse);
        return warehouse;
    }

    // создает пользователя
    public User registerUser(String name, Location address, MissingItemsDecision decision) {
        return new User(name, address, decision, this);
    }

    // выбирает склад
    void placeOrder(Order order) {
        orders.add(order);

        // ищем лучший склад
        PlanResult best = PlanResult.impossible();
        long bestDeliveryTime = Long.MAX_VALUE;

        for (Warehouse warehouse : warehouses) {
            PlanResult result = warehouse.planFor(order, Set.of()); // строим план

            if (!result.isPossible()) {
                continue;
            }

            DeliveryPlan plan = result.getPlan();

            if (plan.getDeliveryTime() < bestDeliveryTime) {
                bestDeliveryTime = plan.getDeliveryTime();
                best = PlanResult.possible(plan);
            }
        }

        if (!best.isPossible()) {
            order.cancel("нет открытого склада со свободными работниками и нужными товарами");
            return;
        }

        DeliveryPlan plan = best.getPlan();
        // вопрос про недостающие товары
        if (!plan.isComplete() && !order.getCustomer().agreeWithout(plan.getMissingItems())) {
            order.cancel("пользователь отказался от заказа без недостающих товаров");
            return;
        }

        PlanResult confirmed = plan.getWarehouse().confirm(order, plan);
        if (!confirmed.isPossible()) {
            order.cancel("не нашлось курьера");
            return;
        }
        order.assign(confirmed.getPlan());
    }

    // двигаем время
    public void advanceTime(Duration duration) {
        clock.advance(duration);
        // закончилась ли у кого то смена
        for (Warehouse warehouse : warehouses) {
            warehouse.releaseFinishedShifts();
        }
        // пересчет статуса по времени
        for (Order order : orders) {
            order.updateStatus(clock.now());
        }
    }

    public long getCurrentTime() {
        return clock.now();
    }

    public List<Warehouse> getWarehouses() {
        return List.copyOf(warehouses);
    }
}
