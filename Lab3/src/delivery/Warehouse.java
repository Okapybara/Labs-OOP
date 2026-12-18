package delivery;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;


public final class Warehouse {
    private final String name; // название склада
    private final Location location; // координаты склада
    private final WorkingHours workingHours; // часы работы
    private final Clock clock; // время
    private final Map<Product, Integer> stock = new HashMap<>(); // какие продукты есть на складе
    private final List<Worker> workers = new ArrayList<>(); // работники

    Warehouse(String name, Location location, WorkingHours workingHours, Clock clock) {
        this.name = name;
        this.location = location;
        this.workingHours = workingHours;
        this.clock = clock;
    }

    // поставки

    public int orderFromSupplier(Supplier supplier, Product product, int quantity) {
        int delivered = supplier.deliver(product, quantity);
        if (stock.containsKey(product)) {
            stock.put(product, stock.get(product) + delivered);
        }
        else {
            stock.put(product, delivered);
        }
        return delivered;
    }

    // работники

    void acceptWorker(Worker worker) {
        workers.add(worker);
    }

    // выплатить зарплату
    void releaseFinishedShifts() {
        List<Worker> toRemove = new ArrayList<>();
        for (Worker worker : workers) {
            if (worker.finishShiftIfOver(clock.now())) {
                toRemove.add(worker);
            }
        }
        workers.removeAll(toRemove);
    }

    // заказы

    PlanResult planFor(Order order, Set<Courier> excludedCouriers) {
        long now = clock.now(); // открыт ли склад
        if (!workingHours.isOpenAt(now)) {
            return PlanResult.impossible();
        }

        // товары есть нет
        Map<Product, Integer> available = new LinkedHashMap<>();
        Map<Product, Integer> missing = new LinkedHashMap<>();
        splitByStock(order, available, missing);
        if (available.isEmpty()) {
            return PlanResult.impossible();
        }

        // находим сборщика
        long assemblyDuration = Picker.assemblyTime(available.size()); // время сборки
        Picker picker = null;
        long assemblyStart = Long.MAX_VALUE;
        for (Worker worker : workers) {
            if (worker instanceof Picker) {
                StartResult start = worker.earliestStart(now, assemblyDuration);
                if (start.isPossible() && start.getStartTime() < assemblyStart) {
                    picker = (Picker) worker;
                    assemblyStart = start.getStartTime();
                }
            }
        }
        if (picker == null) {
            return PlanResult.impossible();
        }
        long assemblyEnd = assemblyStart + assemblyDuration;

        // находим курьера
        double distance = location.distanceTo(order.getCustomer().getAddress());
        long toCustomer = Courier.deliveryTime(distance); // до покупателя
        long roundTrip = toCustomer + Courier.returnTime(distance); // туда сюда время
        Courier courier = null;
        long pickupTime = Long.MAX_VALUE;
        for (Worker worker : workers) {
            if (worker instanceof Courier && !excludedCouriers.contains(worker)) {
                StartResult start = worker.earliestStart(assemblyEnd, roundTrip); // курьер свободен после окончания сборки должен быть
                if (start.isPossible() && start.getStartTime() < pickupTime) {
                    courier = (Courier) worker;
                    pickupTime = start.getStartTime();
                }
            }
        }
        if (courier == null) {
            return PlanResult.impossible(); // если не найден
        }

        // создаем план
        long deliveryTime = pickupTime + toCustomer;
        long returnTime = pickupTime + roundTrip;
        return PlanResult.possible(new DeliveryPlan(this, picker, courier, available, missing,
                assemblyStart, assemblyEnd, pickupTime, deliveryTime, returnTime));
    }


    // подтверждаем план
    PlanResult confirm(Order order, DeliveryPlan plan) {
        Set<Courier> noShows = new HashSet<>(); // курьеры, которые не явились
        DeliveryPlan current = plan;
        while (!current.getCourier().showsUp()) {
            current.getCourier().punishForNoShow(); // штраф
            noShows.add(current.getCourier());
            PlanResult next = planFor(order, noShows); // ищем нового курьера
            if (!next.isPossible()) {
                return PlanResult.impossible();
            }
            current = next.getPlan();
        }
        commit(current);
        return PlanResult.possible(current);
    }

    // исполняем план
    private void commit(DeliveryPlan plan) {
        for (Map.Entry<Product, Integer> item : plan.getAvailableItems().entrySet()) {
            Product product = item.getKey(); // ключ - id продукта
            int quantity = item.getValue(); // скока штук этого продукта надо

            int current = stock.getOrDefault(product, 0);
            stock.put(product, current - quantity);
        }
        plan.getPicker().occupyUntil(plan.getAssemblyEnd()); // занимаем рабочих делом
        plan.getCourier().occupyUntil(plan.getCourierReturnTime());
    }

    // разделяет продукты
    private void splitByStock(Order order, Map<Product, Integer> available, Map<Product, Integer> missing) {
        for (Map.Entry<Product, Integer> item : order.getRequestedItems().entrySet()) {
            int inStock = getStock(item.getKey()); // кол-во товара на складе
            int taken = Math.min(inStock, item.getValue());
            if (taken > 0) {
                available.put(item.getKey(), taken);
            }
            if (taken < item.getValue()) {
                missing.put(item.getKey(), item.getValue() - taken);
            }
        }
    }

    // геттеры

    public boolean isOpen() {
        return workingHours.isOpenAt(clock.now());
    }

    public int getStock(Product product) {
        return stock.getOrDefault(product, 0);
    }

    public long getCurrentTime() {
        return clock.now();
    }

    public String getName() {
        return name;
    }

    public Location getLocation() {
        return location;
    }

    public WorkingHours getWorkingHours() {
        return workingHours;
    }

    public int getWorkersCount() {
        return workers.size();
    }

    @Override
    public String toString() {
        return "Склад «" + name + "» " + location;
    }
}
