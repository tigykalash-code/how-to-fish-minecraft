package dev.tigykalash.castaway.progress;

import java.util.Arrays;
import java.util.Optional;

/** Server-side line profiles; custom textures wait for owner approval. */
public enum LineType {
    STARTER("starter", "Стандартная леска", 0, 1.00, 1.00, "Обычная леска для первых уловов."),
    MONO("mono", "Монофильная леска", 22, 0.94, 0.86, "Немного медленнее передаёт усилие, снижая скачки натяжения."),
    FLUORO("fluoro", "Флюорокарбоновая леска", 38, 1.00, 0.92, "Сбалансированный вариант с небольшим запасом прочности."),
    BRAIDED("braided", "Плетёная леска", 58, 1.06, 0.74, "Прочная и отзывчивая леска для силовой рыбалки.");

    private final String id;
    private final String displayName;
    private final int price;
    private final double reelPowerMultiplier;
    private final double lineTensionMultiplier;
    private final String description;

    LineType(String id, String displayName, int price, double reelPowerMultiplier,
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

    public static Optional<LineType> find(String id) {
        return Arrays.stream(values()).filter(line -> line.id.equalsIgnoreCase(id)).findFirst();
    }

    public static LineType byId(String id) { return find(id).orElse(STARTER); }
}
