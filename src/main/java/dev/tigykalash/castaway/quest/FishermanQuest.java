package dev.tigykalash.castaway.quest;

import dev.tigykalash.castaway.progress.FishingProgress;

import java.util.Locale;
import java.util.Optional;

/**
 * Permanent, repeat-proof contracts built from the player's persistent fishing journal.
 */
public enum FishermanQuest {
    FIRST_CATCHES(
            "first_catches",
            "Первые шаги",
            "Поймай 5 рыб любого вида",
            Objective.TOTAL_CATCHES,
            5.0,
            8
    ),
    SPECIES_COLLECTOR(
            "species_collector",
            "Коллекционер",
            "Открой 5 разных видов рыб",
            Objective.DISCOVERED_SPECIES,
            5.0,
            14
    ),
    HEAVY_TROPHY(
            "heavy_trophy",
            "Тяжёлый трофей",
            "Поймай рыбу весом не менее 5 кг",
            Objective.HEAVIEST_CATCH_KG,
            5.0,
            20
    );

    private final String id;
    private final String title;
    private final String description;
    private final Objective objective;
    private final double target;
    private final int emeraldReward;

    FishermanQuest(
            String id,
            String title,
            String description,
            Objective objective,
            double target,
            int emeraldReward
    ) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.objective = objective;
        this.target = target;
        this.emeraldReward = emeraldReward;
    }

    public String id() {
        return id;
    }

    public String title() {
        return title;
    }

    public String description() {
        return description;
    }

    public int emeraldReward() {
        return emeraldReward;
    }

    public boolean isComplete(FishingProgress progress) {
        return currentValue(progress) >= target;
    }

    public String progressText(FishingProgress progress) {
        double value = currentValue(progress);
        if (objective == Objective.HEAVIEST_CATCH_KG) {
            return String.format(Locale.ROOT, "%.2f/%.2f кг", value, target);
        }
        return String.format(Locale.ROOT, "%d/%d", (int) value, (int) target);
    }

    private double currentValue(FishingProgress progress) {
        return switch (objective) {
            case TOTAL_CATCHES -> progress.totalCatches();
            case DISCOVERED_SPECIES -> progress.discoveredSpecies();
            case HEAVIEST_CATCH_KG -> progress.heaviestCatchKg();
        };
    }

    public static Optional<FishermanQuest> find(String id) {
        for (FishermanQuest quest : values()) {
            if (quest.id.equals(id)) {
                return Optional.of(quest);
            }
        }
        return Optional.empty();
    }

    private enum Objective {
        TOTAL_CATCHES,
        DISCOVERED_SPECIES,
        HEAVIEST_CATCH_KG
    }
}
