package delivery;

import java.time.LocalTime;

public final class WorkingHours {
    private final LocalTime open;
    private final LocalTime close;

    public WorkingHours(LocalTime open, LocalTime close) {
        this.open = open;
        this.close = close;
    }

    // круглосуточно
    public static WorkingHours aroundTheClock() {
        return new WorkingHours(LocalTime.MIDNIGHT, LocalTime.MIDNIGHT); // 00.00
    }

    public boolean isOpenAt(long seconds) {
        if (open.equals(close)) {
            return true; // круглосуточно
        }
        LocalTime time = Clock.timeOfDay(seconds);
        if (open.isBefore(close)) {
            return !time.isBefore(open) && time.isBefore(close);
        }
        // ночная смена
        return !time.isBefore(open) || time.isBefore(close);
    }

    @Override
    public String toString() {
        return open.equals(close) ? "круглосуточно" : open + "–" + close;
    }
}
