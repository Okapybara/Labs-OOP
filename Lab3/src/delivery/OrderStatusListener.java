package delivery;

public interface OrderStatusListener {
    void onStatusChanged(Order order);
}