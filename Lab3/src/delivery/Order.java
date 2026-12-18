package delivery;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Order {
    private static int nextId = 1; // счетчик id заказов

    private final int id;
    private final User customer; // покупатель
    private final Map<Product, Integer> requestedItems; // заказанные товары
    private final List<OrderStatusListener> listeners = new ArrayList<>(); // список наблюдателей - кто получает уведы
    private OrderStatus status = OrderStatus.CREATED; // текущий статус
    private DeliveryPlan plan; // план - кто везет и тд
    private String cancelReason;

    Order(User customer, Map<Product, Integer> requestedItems) {
        this.id = nextId++;
        this.customer = customer;
        this.requestedItems = Collections.unmodifiableMap(new LinkedHashMap<>(requestedItems));
    }

    void subscribe(OrderStatusListener listener) {
        listeners.add(listener);
    }

    // склад принял заказ и назначил людей
    void assign(DeliveryPlan plan) {
        this.plan = plan;
        updateStatus(plan.getWarehouse().getCurrentTime());
    }

    void cancel(String reason) {
        this.cancelReason = reason;
        changeStatus(OrderStatus.CANCELLED);
    }

    // поменять статус по времени
    void updateStatus(long now) {
        if (plan == null || status == OrderStatus.CANCELLED) {
            return;
        }
        changeStatus(statusAt(now));
    }

    private OrderStatus statusAt(long now) {
        if (now < plan.getAssemblyStart()) {
            return OrderStatus.WAITING_FOR_ASSEMBLY;
        }
        if (now < plan.getAssemblyEnd()) {
            return OrderStatus.ASSEMBLING;
        }
        if (now < plan.getPickupTime()) {
            return OrderStatus.WAITING_FOR_COURIER;
        }
        if (now < plan.getDeliveryTime()) {
            return OrderStatus.DELIVERING;
        }
        return OrderStatus.DELIVERED;
    }

    private void changeStatus(OrderStatus newStatus) {
        if (newStatus == status) {
            return;
        }
        status = newStatus;
        for (OrderStatusListener listener : listeners) {
            listener.onStatusChanged(this);
        }
    }

    public int getId() {
        return id;
    }

    public User getCustomer() {
        return customer;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Map<Product, Integer> getRequestedItems() {
        return requestedItems;
    }

    // товары, которые поедут в итоге
    public Map<Product, Integer> getItems() {
        return plan == null ? Map.of() : plan.getAvailableItems();
    }

    public Map<Product, Integer> getMissingItems() {
        return plan == null ? Map.of() : plan.getMissingItems();
    }

    // взял ли склад заказ в работу
    public boolean isAssigned() {
        return plan != null;
    }

    public Warehouse getWarehouse() {
        return plan == null ? null : plan.getWarehouse();
    }

    public Picker getPicker() {
        return plan == null ? null : plan.getPicker();
    }

    public Courier getCourier() {
        return plan == null ? null : plan.getCourier();
    }

    // ожидаемое время доставки
    public long getExpectedDeliveryTime() {
        if (plan == null) {
            throw new IllegalStateException("Заказ №" + id + " ещё не назначен складу");
        }
        return plan.getDeliveryTime();
    }

    public String getCancelReason() {
        return cancelReason;
    }

    @Override
    public String toString() {
        return "Заказ №" + id + " [" + status.getTitle() + "]";
    }
}
