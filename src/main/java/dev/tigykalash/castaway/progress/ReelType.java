package dev.tigykalash.castaway.progress;

import java.util.Arrays;
import java.util.Optional;

/** Server-side reel profiles; visual variants are intentionally not integrated yet. */
public enum ReelType {
    STARTER("starter", "Стандартная катушка", 0, 1.00, 1.00, "Надёжная базовая катушка без выраженных преимуществ."),
    QUICK("quick", "Скоростная катушка", 34, 1.12, 1.06, "Быстрее утомляет рыбу, но создаёт больше нагрузки на леску."),
    CONTROL("control", "Катушка с тормозом", 42, 0.94, 0.82, "Более медленное вываживание, зато натяжение растёт заметно мягче."),
    POWER("power", "Силовая катушка", 60, 1.20, 1.14, "Очень сильное подтягивание; лучше сочетать с прочной леской.");

    private final String id;
    private final String displayName;
    private final int price;
    private final double reelPowerMultiplier;
    private final double lineTensionMultiplier;
    private final String description;

    ReelType(String id, String displayName, int price, double reelPowerMultiplier,
             double lineTensionMultiplier, String description) {
        this.id = id;
        this.displayName = displayName;
        this.price = price;
        this.reelPowerMultiplier = reelPowerMultiplier;
        this.lineTensionMultiplier = lineTensionMultiplier;
        this.description = description;
    }

    public String id() { return id; }
    public String displayName() { return displayName; }
    public int price() { return price; }
    public double reelPowerMultiplier() { return reelPowerMultiplier; }
    public double lineTensionMultiplier() { return lineTensionMultiplier; }
    public String description() { return description; }

    public static Optional<ReelType> find(String id) {
        return Arrays.stream(values()).filter(reel -> reel.id.equalsIgnoreCase(id)).findFirst();
    }

    public static ReelType byId(String id) { return find(id).orElse(STARTER); }
}
