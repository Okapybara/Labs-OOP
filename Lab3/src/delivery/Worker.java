package delivery;

public abstract class Worker {
    public static final int HOURLY_RATE = 300;
    private static final long SECONDS_IN_HOUR = 60 * 60;

    private final String name;
    private Warehouse warehouse; // склад текущей смены
    private int shiftHours; // длительность смены
    private long shiftStart; // время начала смены
    private long shiftEnd;
    private long busyUntil; // до какого момента занят текущей задачей
    private int shiftFines; // штрафы за текущую смену
    private int balance; // сколько заработал
    private int completedTasks; // кол-во сделанных задач

    protected Worker(String name) {
        this.name = name;
    }

    public abstract String getRole();

    // берет смену работает
    public void comeToWork(Warehouse warehouse, int hours) {
        if (isOnShift()) {
            throw new IllegalStateException(name + " уже на смене");
        }
        if (hours <= 0) {
            throw new IllegalArgumentException("Смена должна длиться хотя бы час");
        }
        long now = warehouse.getCurrentTime(); // текущее время
        this.warehouse = warehouse;
        this.shiftHours = hours;
        this.shiftStart = now;
        this.shiftEnd = now + hours * SECONDS_IN_HOUR;
        this.busyUntil = now; // свободен с текущего момента
        this.shiftFines = 0;
        warehouse.acceptWorker(this); // регистрация на складе
        System.out.println(getRole() + " " + name + " вышел на смену на " + hours + " ч. (" + warehouse.getName() + ")");
    }

    // когда работник может начать задачу самое раннее
    StartResult earliestStart(long from, long duration) {
        if (!isOnShift()) {
            return StartResult.impossible();
        }
        long start = Math.max(from, busyUntil);
        if (start + duration > shiftEnd) {
            return StartResult.impossible();
        }
        return StartResult.possible(start);
    }

    // занять задачей
    void occupyUntil(long until) {
        busyUntil = until;
        completedTasks++;
    }

    // штраф
    void addFine(int amount) {
        shiftFines += amount;
    }

    boolean finishShiftIfOver(long now) {
        if (!isOnShift() || now < shiftEnd) {
            return false;
        }
        int salary = shiftHours * HOURLY_RATE - shiftFines;
        balance += salary;
        System.out.println(getRole() + " " + name + " закончил смену и получил " + salary + " р." + (shiftFines > 0 ? " (штраф " + shiftFines + " р.)" : ""));
        warehouse = null;
        return true;
    }

    public boolean isOnShift() {
        return warehouse != null;
    }

    // свободен ли в какое-то время
    public boolean isFreeAt(long time) {
        return isOnShift() && busyUntil <= time;
    }

    public String getName() {
        return name;
    }

    public Warehouse getWarehouse() {
        return warehouse;
    }

    public long getShiftStart() {
        return shiftStart;
    }

    public long getShiftEnd() {
        return shiftEnd;
    }

    public long getBusyUntil() {
        return busyUntil;
    }

    public int getBalance() {
        return balance;
    }

    public int getShiftFines() {
        return shiftFines;
    }

    public int getCompletedTasks() {
        return completedTasks;
    }

    @Override
    public String toString() {
        return getRole() + " " + name;
    }
}
