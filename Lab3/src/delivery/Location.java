package delivery;

public final class Location {
    public static final int MIN_COORDINATE = 1;
    public static final int MAX_COORDINATE = 100;

    private final int x;
    private final int y;

    public Location(int x, int y) {
        checkCoordinate(x);
        checkCoordinate(y);
        this.x = x;
        this.y = y;
    }

    private static void checkCoordinate(int value) {
        if (value < MIN_COORDINATE || value > MAX_COORDINATE) {
            throw new IllegalArgumentException(
                    "Координата должна быть от " + MIN_COORDINATE + " до " + MAX_COORDINATE + ", а не " + value);
        }
    }

    // расчет расстояния - длина вектора
    public double distanceTo(Location other) {
        int dx = x - other.x;
        int dy = y - other.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ")";
    }
}
