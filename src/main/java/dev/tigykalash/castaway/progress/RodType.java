package dev.tigykalash.castaway.progress;

import java.util.Arrays;
import java.util.Optional;

/** Server-side rod profiles; custom item visuals remain unintegrated pending approval. */
public enum RodType {
    STARTER("starter", "Стартовая удочка", 0, 1.00, 1.00, 1.00, "Сбалансированная базовая снасть."),
    RIVER("river", "Речная удочка", 28, 0.84, 0.94, 0.92, "Быстрые поклёвки и более мягкая работа лески."),
    OCEAN("ocean", "Морская удочка", 46, 1.10, 1.12, 1.14, "Медленнее поклёвки, но лучше подходит для сильного сопротивления."),
    PRECISION("precision", "Точная удочка", 54, 0.94, 1.16, 0.82, "Сильное вываживание, но требует аккуратного контроля натяжения.");

    private final String id;
    private final String displayName;
    private final int price;
    private final double biteDelayMultiplier;
    private final double reelPowerMultiplier;
    private final double lineTensionMultiplier;
    private final String description;

    RodType(String id, String displayName, int price, double biteDelayMultiplier,
            double reelPowerMultiplier, double lineTensionMultiplier, String description) {
        this.id = id; this.displayName = displayName; this.price = price;
        this.biteDelayMultiplier = biteDelayMultiplier; this.reelPowerMultiplier = reelPowerMultiplier;
        this.lineTensionMultiplier = lineTensionMultiplier; this.description = description;
    }
    public String id() { return id; }
    public String displayName() { return displayName; }
    public int price() { return price; }
    public double biteDelayMultiplier() { return biteDelayMultiplier; }
    public double reelPowerMultiplier() { return reelPowerMultiplier; }
    public double lineTensionMultiplier() { return lineTensionMultiplier; }
    public String description() { return description; }
    public static Optional<RodType> find(String id) {
        return Arrays.stream(values()).filter(rod -> rod.id.equalsIgnoreCase(id)).findFirst();
    }
    public static RodType byId(String id) { return find(id).orElse(STARTER); }
}
