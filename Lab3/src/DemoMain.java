import delivery.*;

import java.time.Duration;
import java.time.LocalTime;
import java.util.Map;
import java.util.Scanner;

public class DemoMain {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        DeliveryService service = new DeliveryService(LocalTime.of(8, 0));
        Warehouse center = service.createWarehouse("Центр", new Location(10, 10), WorkingHours.aroundTheClock());
        Warehouse north = service.createWarehouse("Север", new Location(70, 80),
                new WorkingHours(LocalTime.of(9, 0), LocalTime.of(21, 0)));

        Product milk = new Product(1, "Молоко");
        Product bread = new Product(2, "Хлеб");
        Product eggs = new Product(3, "Яйца");

        Supplier supplier = new Supplier("Ферма");
        supplier.produce(milk, 30);
        supplier.produce(bread, 10);

        System.out.println("Поставки:");
        center.orderFromSupplier(supplier, milk, 20);
        center.orderFromSupplier(supplier, bread, 20); // привезёт только 10
        north.orderFromSupplier(supplier, milk, 10);

        System.out.println("\nРаботники приходят на склад:");
        new Picker("Иван").comeToWork(center, 4);
        new Courier("Пётр", 0.2).comeToWork(center, 4);
        new Courier("Ольга").comeToWork(center, 2);
        new Picker("Мария").comeToWork(north, 8);
        new Courier("Сергей").comeToWork(north, 8);

        System.out.println("\nЗаказы:");
        User anna = service.registerUser("Анна", new Location(15, 20), new AlwaysAcceptDecision());
        User boris = service.registerUser("Борис", new Location(60, 75), new AlwaysDeclineDecision());
        User viktor = service.registerUser("Витя", new Location(34, 35), new ConsoleMissingItemsDecision(scanner));

        Order first = anna.makeOrder(Map.of(milk, 2, bread, 1, eggs, 6)); // яиц нет, Анна согласна
        Order second = boris.makeOrder(Map.of(milk, 1, eggs, 2)); // яиц нет, Борис отказывается
        Order third = viktor.makeOrder(Map.of(milk, 1, bread, 1, eggs, 5));
        System.out.println("Ожидаемая доставка заказа №" + first.getId() + ": " + delivery.Clock.format(first.getExpectedDeliveryTime()));

        System.out.println("\nИдёт время:");
        service.advanceTime(Duration.ofMinutes(10));
        service.advanceTime(Duration.ofHours(4));
        System.out.println(second);
        System.out.println(third);
    }
}
