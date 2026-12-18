package delivery;

import java.util.Collections;
import java.util.Map;


public final class DeliveryPlan {
    private final Warehouse warehouse; // склад какой
    private final Picker picker; // кто собирает
    private final Courier courier; // кто везет
    private final Map<Product, Integer> availableItems;
    private final Map<Product, Integer> missingItems;
    private final long assemblyStart; // начало сборки
    private final long assemblyEnd;
    private final long pickupTime; // когда курьер забирает
    private final long deliveryTime; // время доставки
    private final long courierReturnTime; // курьер вернулся на склад

    DeliveryPlan(Warehouse warehouse, Picker picker, Courier courier,
                 Map<Product, Integer> availableItems, Map<Product, Integer> missingItems,
                 long assemblyStart, long assemblyEnd, long pickupTime,
                 long deliveryTime, long courierReturnTime) {
        this.warehouse = warehouse;
        this.picker = picker;
        this.courier = courier;
        this.availableItems = Collections.unmodifiableMap(availableItems);
        this.missingItems = Collections.unmodifiableMap(missingItems);
        this.assemblyStart = assemblyStart;
        this.assemblyEnd = assemblyEnd;
        this.pickupTime = pickupTime;
        this.deliveryTime = deliveryTime;
        this.courierReturnTime = courierReturnTime;
    }

    // полный ли заказ
    public boolean isComplete() {
        return missingItems.isEmpty();
    }

    // геттеры
    public Warehouse getWarehouse() {
        return warehouse;
    }

    public Picker getPicker() {
        return picker;
    }

    public Courier getCourier() {
        return courier;
    }

    public Map<Product, Integer> getAvailableItems() {
        return availableItems;
    }

    public Map<Product, Integer> getMissingItems() {
        return missingItems;
    }

    public long getAssemblyStart() {
        return assemblyStart;
    }

    public long getAssemblyEnd() {
        return assemblyEnd;
    }

    public long getPickupTime() {
        return pickupTime;
    }

    public long getDeliveryTime() {
        return deliveryTime;
    }

    public long getCourierReturnTime() {
        return courierReturnTime;
    }
}
