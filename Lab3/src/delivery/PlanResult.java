package delivery;

public final class PlanResult {
    private final boolean possible;
    private final DeliveryPlan plan;

    private PlanResult(boolean possible, DeliveryPlan plan) {
        this.possible = possible;
        this.plan = plan;
    }

    // план есть
    public static PlanResult possible(DeliveryPlan plan) {
        return new PlanResult(true, plan);
    }

    // плана нет
    public static PlanResult impossible() {
        return new PlanResult(false, null);
    }

    public boolean isPossible() {
        return possible;
    }

    public DeliveryPlan getPlan() {
        return plan;
    }
}
