import delivery.*;

import java.time.Duration;
import java.time.LocalTime;
import java.util.Map;
import java.util.Random;

// java -ea DeliveryTests
public class DeliveryTests {
    private static final Product MILK = new Product(1, "Молоко");
    private static final Product BREAD = new Product(2, "Хлеб");
    private static final Product EGGS = new Product(3, "Яйца");
    private static final long EIGHT_AM = 8 * 3600;

    public static void main(String[] args) {
        supplierBringsAsMuchAsHeCan();
        deliveryTimeIsCalculatedByFormula();
        courierCannotTakeNewOrderWhileReturning();
        workerGetsSalaryAfterShift();
        missingItemsAreSkippedWhenUserAgrees();
        userCanDeclineOrderWithMissingItems();
        closedWarehouseIsSkipped();
        fasterWarehouseWins();
        noShowCourierIsFinedAndReplaced();
        orderStatusesChangeOverTime();
        System.out.println("\nВсе тесты пройдены");
    }

    // вспомогательные методы

    private static DeliveryService newService() {
        return new DeliveryService(LocalTime.of(8, 0));
    }

    private static Warehouse stockedWarehouse(DeliveryService service, String name, Location where, WorkingHours hours) {
        Warehouse warehouse = service.createWarehouse(name, where, hours);
        Supplier supplier = new Supplier("Поставщик для " + name);
        supplier.produce(MILK, 100);
        supplier.produce(BREAD, 100);
        warehouse.orderFromSupplier(supplier, MILK, 50);
        warehouse.orderFromSupplier(supplier, BREAD, 50);
        return warehouse;
    }

    private static void staff(Warehouse warehouse, Picker picker, Courier courier, int hours) {
        picker.comeToWork(warehouse, hours);
        courier.comeToWork(warehouse, hours);
    }

    // тесты

    private static void supplierBringsAsMuchAsHeCan() {
        System.out.println("\nПоставщик привозит сколько может");
        DeliveryService service = newService();
        Warehouse warehouse = service.createWarehouse("Тест", new Location(1, 1), WorkingHours.aroundTheClock());
        Supplier supplier = new Supplier("Ферма");
        supplier.produce(MILK, 5);

        int delivered = warehouse.orderFromSupplier(supplier, MILK, 10);

        assert delivered == 5;
        assert warehouse.getStock(MILK) == 5;
        assert supplier.getStock(MILK) == 0;
    }

    private static void deliveryTimeIsCalculatedByFormula() {
        System.out.println("\nРасчёт времени доставки");
        DeliveryService service = newService();
        Warehouse warehouse = stockedWarehouse(service, "Центр", new Location(1, 1), WorkingHours.aroundTheClock());
        staff(warehouse, new Picker("Иван"), new Courier("Пётр"), 8);
        User user = service.registerUser("Анна", new Location(4, 5), new AlwaysAcceptDecision()); // расстояние 5

        Order order = user.makeOrder(Map.of(MILK, 2, BREAD, 1));

        // сборка: 2 разных товара * 45 с = 90 с; дорога: 60 + 5*30 + 60 = 270 с
        assert order.getExpectedDeliveryTime() == EIGHT_AM + 90 + 270;
        assert warehouse.getStock(MILK) == 48;
        assert warehouse.getStock(BREAD) == 49;
    }

    private static void courierCannotTakeNewOrderWhileReturning() {
        System.out.println("\nКурьер занят, пока возвращается");
        DeliveryService service = newService();
        Warehouse warehouse = stockedWarehouse(service, "Центр", new Location(1, 1), WorkingHours.aroundTheClock());
        Courier courier = new Courier("Пётр");
        staff(warehouse, new Picker("Иван"), courier, 8);
        User user = service.registerUser("Анна", new Location(4, 5), new AlwaysAcceptDecision());

        Order first = user.makeOrder(Map.of(MILK, 2, BREAD, 1));
        Order second = user.makeOrder(Map.of(MILK, 1));

        // курьер вернётся: 8:00 + 90 + 270 + 150 = момент, когда он снова свободен
        long courierFree = EIGHT_AM + 90 + 270 + 150;
        assert courier.getBusyUntil() > courierFree - 1;
        // второй заказ уходит только после возвращения курьера: забор + 60 + 150 + 60
        assert second.getExpectedDeliveryTime() == courierFree + 270;
        assert second.getExpectedDeliveryTime() > first.getExpectedDeliveryTime();
    }

    private static void workerGetsSalaryAfterShift() {
        System.out.println("\nЗарплата после смены");
        DeliveryService service = newService();
        Warehouse warehouse = service.createWarehouse("Центр", new Location(1, 1), WorkingHours.aroundTheClock());
        Picker picker = new Picker("Иван");
        picker.comeToWork(warehouse, 2);

        service.advanceTime(Duration.ofHours(1));
        assert picker.isOnShift();
        assert picker.getBalance() == 0;

        service.advanceTime(Duration.ofHours(1));
        assert !picker.isOnShift();
        assert picker.getBalance() == 2 * 300;

        picker.comeToWork(warehouse, 1); // может взять новую смену
        assert picker.isOnShift();
    }

    private static void missingItemsAreSkippedWhenUserAgrees() {
        System.out.println("\nНет товара, пользователь согласен");
        DeliveryService service = newService();
        Warehouse warehouse = stockedWarehouse(service, "Центр", new Location(1, 1), WorkingHours.aroundTheClock());
        staff(warehouse, new Picker("Иван"), new Courier("Пётр"), 8);
        User user = service.registerUser("Анна", new Location(2, 2), new AlwaysAcceptDecision());

        Order order = user.makeOrder(Map.of(MILK, 1, EGGS, 3)); // яиц на складе нет

        assert order.getStatus() != OrderStatus.CANCELLED;
        assert order.getItems().equals(Map.of(MILK, 1));
        assert order.getMissingItems().equals(Map.of(EGGS, 3));
        assert warehouse.getStock(EGGS) == 0;
    }

    private static void userCanDeclineOrderWithMissingItems() {
        System.out.println("\nНет товара, пользователь отказывается");
        DeliveryService service = newService();
        Warehouse warehouse = stockedWarehouse(service, "Центр", new Location(1, 1), WorkingHours.aroundTheClock());
        staff(warehouse, new Picker("Иван"), new Courier("Пётр"), 8);
        User user = service.registerUser("Анна", new Location(2, 2), new AlwaysDeclineDecision());

        Order order = user.makeOrder(Map.of(MILK, 1, EGGS, 3));

        assert order.getStatus() == OrderStatus.CANCELLED;
        assert warehouse.getStock(MILK) == 50; // ничего не списали
    }

    private static void closedWarehouseIsSkipped() {
        System.out.println("\nЗакрытый склад не берёт заказ");
        DeliveryService service = newService(); // 08:00
        Warehouse closed = stockedWarehouse(service, "Ночной", new Location(2, 2),
                new WorkingHours(LocalTime.of(22, 0), LocalTime.of(6, 0)));
        Warehouse open = stockedWarehouse(service, "Дальний", new Location(90, 90), WorkingHours.aroundTheClock());
        staff(closed, new Picker("А"), new Courier("Б"), 8);
        staff(open, new Picker("В"), new Courier("Г"), 8);
        User user = service.registerUser("Анна", new Location(3, 3), new AlwaysAcceptDecision());

        assert !closed.isOpen();
        Order order = user.makeOrder(Map.of(MILK, 1));

        assert order.getWarehouse() == open;
        assert closed.getStock(MILK) == 50;
    }

    private static void fasterWarehouseWins() {
        System.out.println("\nВыбирается склад, который доставит быстрее");
        DeliveryService service = newService();
        Warehouse near = stockedWarehouse(service, "Ближний", new Location(10, 10), WorkingHours.aroundTheClock());
        Warehouse far = stockedWarehouse(service, "Дальний", new Location(80, 80), WorkingHours.aroundTheClock());
        staff(near, new Picker("А"), new Courier("Б"), 8);
        staff(far, new Picker("В"), new Courier("Г"), 8);
        User user = service.registerUser("Анна", new Location(12, 12), new AlwaysAcceptDecision());

        Order order = user.makeOrder(Map.of(MILK, 1));

        assert order.getWarehouse() == near;
    }

    private static void noShowCourierIsFinedAndReplaced() {
        System.out.println("\nКурьер не пришёл");
        DeliveryService service = newService();
        Warehouse warehouse = stockedWarehouse(service, "Центр", new Location(1, 1), WorkingHours.aroundTheClock());
        Courier unreliable = new Courier("Прогульщик", 1.0, new Random(1)); // не придёт никогда
        Courier reliable = new Courier("Надёжный", 0.0, new Random(1));
        Picker picker = new Picker("Иван");
        picker.comeToWork(warehouse, 8);
        unreliable.comeToWork(warehouse, 8);
        reliable.comeToWork(warehouse, 8);
        User user = service.registerUser("Анна", new Location(5, 5), new AlwaysAcceptDecision());

        Order order = user.makeOrder(Map.of(MILK, 1));

        assert order.getCourier() == reliable;
        assert unreliable.getShiftFines() == Courier.NO_SHOW_FINE;

        service.advanceTime(Duration.ofHours(8));
        assert unreliable.getBalance() == 8 * 300 - Courier.NO_SHOW_FINE;
        assert reliable.getBalance() == 8 * 300;
    }

    private static void orderStatusesChangeOverTime() {
        System.out.println("\nСтатусы заказа со временем");
        DeliveryService service = newService();
        Warehouse warehouse = stockedWarehouse(service, "Центр", new Location(1, 1), WorkingHours.aroundTheClock());
        staff(warehouse, new Picker("Иван"), new Courier("Пётр"), 8);
        User user = service.registerUser("Анна", new Location(4, 5), new AlwaysAcceptDecision());

        Order order = user.makeOrder(Map.of(MILK, 2, BREAD, 1)); // сборка 90 с, доставка 270 с
        assert order.getStatus() == OrderStatus.ASSEMBLING;

        service.advanceTime(Duration.ofSeconds(90));
        assert order.getStatus() == OrderStatus.DELIVERING;

        service.advanceTime(Duration.ofSeconds(270));
        assert order.getStatus() == OrderStatus.DELIVERED;
        assert user.getNotifications().size() >= 3;
    }
}
