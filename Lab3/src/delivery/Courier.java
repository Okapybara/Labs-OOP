package delivery;

import java.util.Random;

public final class Courier extends Worker {
    public static final long EXIT_TIME = 60; // выезд со склада
    public static final long HANDOVER_TIME = 60; // выдача заказа
    public static final long SECONDS_PER_DISTANCE_UNIT = 30; // пока едет за 1 усл ед
    public static final int NO_SHOW_FINE = 500; // штраф за неявку

    private final double noShowProbability; // вероятность неявки
    private final Random random; // генератор случайных чисел

    public Courier(String name) {
        super(name);
        this.noShowProbability = 0.0;
        this.random = new Random();
    }

    public Courier(String name, double noShowProbability) {
        super(name);
        if (noShowProbability < 0 || noShowProbability > 1) {
            throw new IllegalArgumentException("Вероятность должна быть от 0 до 1");
        }
        this.noShowProbability = noShowProbability;
        this.random = new Random();
    }

    public Courier(String name, double noShowProbability, Random random) {
        super(name);
        if (noShowProbability < 0 || noShowProbability > 1) {
            throw new IllegalArgumentException("Вероятность должна быть от 0 до 1");
        }
        this.noShowProbability = noShowProbability;
        this.random = random;
    }

    @Override
    public String getRole() {
        return "Курьер";
    }

    // время на дорогу в 1 сторону
    public static long travelTime(double distance) {
        return Math.round(distance * SECONDS_PER_DISTANCE_UNIT);
    }

    // время забрал - вручил
    public static long deliveryTime(double distance) {
        return EXIT_TIME + travelTime(distance) + HANDOVER_TIME;
    }

    // время возврата на склад
    public static long returnTime(double distance) {
        return travelTime(distance);
    }

    // придет ли курьер
    boolean showsUp() {
        return random.nextDouble() >= noShowProbability;
    }

    // за неявку
    void punishForNoShow() {
        addFine(NO_SHOW_FINE);
        System.out.println("Курьер " + getName() + " не пришёл за заказом. Штраф " + NO_SHOW_FINE + " р.");
    }

    public double getNoShowProbability() {
        return noShowProbability;
    }
}
