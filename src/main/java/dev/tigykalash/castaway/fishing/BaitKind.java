package dev.tigykalash.castaway.fishing;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.Arrays;
import java.util.Optional;

public enum BaitKind {
    NONE("none", null, 1.0, "без наживки", 0, 0),
    RIVER_SEEDS("river_seeds", Items.WHEAT_SEEDS, 0.88, "речные семена", 8, 3),
    NIGHT_BERRIES("night_berries", Items.GLOW_BERRIES, 0.82, "ночные ягоды", 4, 5),
    OCEAN_KELP("ocean_kelp", Items.KELP, 0.90, "морская ламинария", 8, 3);

    private final String id;
    private final Item item;
    private final double biteDelayMultiplier;
    private final String displayName;
    private final int packSize;
    private final int packPrice;

    BaitKind(String id, Item item, double biteDelayMultiplier, String displayName,
             int packSize, int packPrice) {
        this.id = id;
        this.item = item;
        this.biteDelayMultiplier = biteDelayMultiplier;
        this.displayName = displayName;
        this.packSize = packSize;
        this.packPrice = packPrice;
    }

    public String id() { return id; }
    public Item item() { return item; }
    public double biteDelayMultiplier() { return biteDelayMultiplier; }
    public String displayName() { return displayName; }
    public int packSize() { return packSize; }
    public int packPrice() { return packPrice; }

    public boolean attracts(FishProfile fish) {
        return switch (this) {
            case NONE -> true;
            case RIVER_SEEDS -> fish.habitat() == FishHabitat.RIVER || fish.habitat() == FishHabitat.ANY;
            case NIGHT_BERRIES -> fish.nightOnly();
            case OCEAN_KELP -> fish.habitat() == FishHabitat.OCEAN || fish.habitat() == FishHabitat.DEEP_OCEAN;
        };
    }

    public static Optional<BaitKind> find(String id) {
        return Arrays.stream(values()).filter(bait -> bait.id.equalsIgnoreCase(id)).findFirst();
    }

    public static Optional<BaitKind> from(Item item) {
        for (BaitKind bait : values()) {
            if (bait.item != null && bait.item == item) return Optional.of(bait);
        }
        return Optional.empty();
    }
}
