package delivery;

import java.time.Duration;
import java.time.LocalTime;

public final class Clock {
    public static final long SECONDS_IN_DAY = 24 * 60 * 60;

    private long seconds;

    // часы с текущего времени
    public Clock(LocalTime start) {
        this.seconds = start.toSecondOfDay();
    }

    public long now() {
        return seconds;
    }

    // добавление секунд
    public void advance(Duration duration) {
        if (duration.isNegative()) {
            throw new IllegalArgumentException("Время нельзя двигать назад");
        }
        seconds += duration.getSeconds();
    }

    // возвращает норм время
    public static LocalTime timeOfDay(long seconds) {
        return LocalTime.ofSecondOfDay(seconds % SECONDS_IN_DAY);
    }

    public static String format(long seconds) {
        long day = seconds / SECONDS_IN_DAY + 1;
        return "день " + day + ", " + timeOfDay(seconds);
    }
}
