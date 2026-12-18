package delivery;

public final class StartResult {
    private final boolean possible;
    private final long startTime;

    private StartResult(boolean possible, long startTime) {
        this.possible = possible;
        this.startTime = startTime;
    }

    public static StartResult possible(long time) {
        return new StartResult(true, time); // возвращаем объект класса этого
    }

    public static StartResult impossible() {
        return new StartResult(false, 0);
    }

    public boolean isPossible() {
        return possible;
    }

    public long getStartTime() {
        return startTime;
    }
}
