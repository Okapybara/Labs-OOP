package delivery;

import java.util.Map;
import java.util.Scanner;

public final class ConsoleMissingItemsDecision implements MissingItemsDecision {
    private final Scanner scanner;

    public ConsoleMissingItemsDecision(Scanner scanner) {
        this.scanner = scanner;
    }

    @Override
    public boolean acceptWithout(Map<Product, Integer> missingItems) {
        System.out.println("На складе не хватает: " + missingItems);
        System.out.print("Оформить заказ без них? (да/нет): ");
        String answer = scanner.nextLine().trim().toLowerCase();
        return answer.equals("да") || answer.equals("д") || answer.equals("yes") || answer.equals("y");
    }
}
