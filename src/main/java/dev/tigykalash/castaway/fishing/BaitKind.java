package dev.tigykalash.castaway.fishing;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.Optional;

public enum BaitKind {
    NONE(null, 1.0, "без наживки"),
    RIVER_SEEDS(Items.WHEAT_SEEDS, 0.88, "семена"),
    NIGHT_BERRIES(Items.GLOW_BERRIES, 0.82, "светящиеся ягоды"),
    OCEAN_KELP(Items.KELP, 0.90, "ламинария");

    private final Item item;
    private final double biteDelayMultiplier;
    private final String displayName;

    BaitKind(Item item, double biteDelayMultiplier, String displayName) {
        this.item = item;
        this.biteDelayMultiplier = biteDelayMultiplier;
        this.displayName = displayName;
    }

    public double biteDelayMultiplier() { return biteDelayMultiplier; }
    public String displayName() { return displayName; }

    public boolean attracts(FishProfile fish) {
        return switch (this) {
            case NONE -> true;
            case RIVER_SEEDS -> fish.habitat() == FishHabitat.RIVER || fish.habitat() == FishHabitat.ANY;
            case NIGHT_BERRIES -> fish.nightOnly();
            case OCEAN_KELP -> fish.habitat() == FishHabitat.OCEAN || fish.habitat() == FishHabitat.DEEP_OCEAN;
        };
    }

    public static Optional<BaitKind> from(Item item) {
        for (BaitKind bait : values()) {
            if (bait.item != null && bait.item == item) return Optional.of(bait);
        }
        return Optional.empty();
    }
}
