package delivery;

public final class Picker extends Worker {
    public static final long SECONDS_PER_PRODUCT = 45;

    public Picker(String name) {
        super(name);
    }

    @Override
    public String getRole() {
        return "Кладовщик";
    }

    // время сборки
    public static long assemblyTime(int productTypes) {
        return productTypes * SECONDS_PER_PRODUCT;
    }
}
