package delivery;

public enum OrderStatus {
    CREATED("создан"),
    WAITING_FOR_ASSEMBLY("ждёт сборщика"),
    ASSEMBLING("собирается"),
    WAITING_FOR_COURIER("собран, ждёт курьера"),
    DELIVERING("доставляется"),
    DELIVERED("доставлен"),
    CANCELLED("отменён");

    private final String title;

    OrderStatus(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }
}
