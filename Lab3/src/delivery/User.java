package delivery;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public final class User implements OrderStatusListener {
    private final String name;
    private final Location address;
    private final MissingItemsDecision decision; // что делать при нехватке
    private final DeliveryService service; // главный сервис доставки
    private final List<Order> orders = new ArrayList<>(); // история заказов
    private final List<String> notifications = new ArrayList<>(); // уведомления

    User(String name, Location address, MissingItemsDecision decision, DeliveryService service) {
        this.name = name;
        this.address = address;
        this.decision = decision;
        this.service = service;
    }

    // сделать заказ
    public Order makeOrder(Map<Product, Integer> items) {
        if (items.isEmpty()) {
            throw new IllegalArgumentException("Заказ не может быть пустым");
        }
        for (int quantity : items.values()) {
            if (quantity <= 0) {
                throw new IllegalArgumentException("Количество товара должно быть положительным");
            }
        }
        Order order = new Order(this, items);
        order.subscribe(this);
        orders.add(order);
        service.placeOrder(order);
        return order;
    }

    // согласие пользователя об отсутствие товаров
    boolean agreeWithout(Map<Product, Integer> missingItems) {
        boolean agreed = decision.acceptWithout(missingItems);
        System.out.println(name + (agreed ? " согласен(на) на заказ без: " : " отказывается от заказа, нет: ") + missingItems);
        return agreed;
    }

    @Override
    public void onStatusChanged(Order order) {
        String message = "Заказ №" + order.getId() + ": " + order.getStatus().getTitle();
        if (order.getStatus() == OrderStatus.CANCELLED) {
            message += " (" + order.getCancelReason() + ")";
        }
        notifications.add(message);
        System.out.println("[" + name + "] " + message);
    }

    public String getName() {
        return name;
    }

    public Location getAddress() {
        return address;
    }

    public List<Order> getOrders() {
        return Collections.unmodifiableList(orders);
    }

    public List<String> getNotifications() {
        return Collections.unmodifiableList(notifications);
    }
}
