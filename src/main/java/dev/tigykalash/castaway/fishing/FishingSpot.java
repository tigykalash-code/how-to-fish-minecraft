package dev.tigykalash.castaway.fishing;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.biome.Biome;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * Fishing hotspot inferred from the biome and depth beneath the targeted water
 * block. Hotspots influence selection weights but never make other valid
 * species impossible to catch.
 */
public enum FishingSpot {
    RIVER_SHALLOWS("Речные отмели", "Мелководье с небольшой рыбой.", 0.94, 3,
            Set.of("sunny_darter", "silver_roach", "cloud_minnow")),
    RIVER_POOL("Речная яма", "Глубокая речная вода, где встречаются крупные и ночные рыбы.", 1.02, 3,
            Set.of("reed_pike", "stone_catfish", "blue_ribbon")),
    CORAL_SHELF("Коралловая отмель", "Неглубокая океанская зона с рифовыми видами.", 0.94, 3,
            Set.of("coral_glider", "tide_runner", "golden_koi")),
    OPEN_OCEAN("Открытое море", "Просторная вода, где можно встретить быстрых и крупных рыб.", 1.00, 3,
            Set.of("sunscale_tuna", "tide_runner", "blue_ribbon")),
    DEEP_TRENCH("Глубоководная впадина", "Глубокая вода с редкими ночными видами.", 1.06, 3,
            Set.of("glassfin", "abyssal_lantern", "starry_eel")),
    LAKE_EDGE("Озёрный берег", "Прибрежная тихая вода с обычными видами.", 0.94, 3,
            Set.of("cloud_minnow", "silver_roach", "blue_ribbon")),
    QUIET_POOL("Тихий омут", "Глубокий пресный водоём с шансом на редкий улов.", 1.00, 3,
            Set.of("golden_koi", "moonfin", "blue_ribbon"));

    private final String displayName;
    private final String description;
    private final double biteDelayMultiplier;
    private final int preferredWeightMultiplier;
    private final Set<String> preferredFishIds;

    FishingSpot(String displayName, String description, double biteDelayMultiplier,
                int preferredWeightMultiplier, Set<String> preferredFishIds) {
        this.displayName = displayName;
        this.description = description;
        this.biteDelayMultiplier = biteDelayMultiplier;
        this.preferredWeightMultiplier = preferredWeightMultiplier;
        this.preferredFishIds = Set.copyOf(preferredFishIds);
    }

    public String displayName() { return displayName; }
    public String description() { return description; }
    public double biteDelayMultiplier() { return biteDelayMultiplier; }

    public int weightMultiplier(FishProfile fish) {
        return preferredFishIds.contains(fish.id()) ? preferredWeightMultiplier : 1;
    }

    public String preferredSpecies() {
        return preferredFishIds.stream()
                .map(FishCatalog::find)
                .flatMap(java.util.Optional::stream)
                .map(FishProfile::displayName)
                .sorted()
                .collect(Collectors.joining(", "));
    }

    public static FishingSpot detect(ServerPlayer player, BlockPos waterPos) {
        Holder<Biome> biome = player.level().getBiome(waterPos);
        boolean river = biome.is(BiomeTags.IS_RIVER);
        boolean ocean = biome.is(BiomeTags.IS_OCEAN);
        boolean deepOcean = biome.is(BiomeTags.IS_DEEP_OCEAN);

        int depth = 0;
        for (int offset = 0; offset < 12; offset++) {
            if (!player.level().getFluidState(waterPos.below(offset)).is(FluidTags.WATER)) break;
            depth++;
        }
        return detect(river, ocean, deepOcean, depth);
    }

    static FishingSpot detect(boolean river, boolean ocean, boolean deepOcean, int waterDepth) {
        if (waterDepth < 0) throw new IllegalArgumentException("Water depth cannot be negative.");
        if (river) return waterDepth <= 2 ? RIVER_SHALLOWS : RIVER_POOL;
        if (ocean) {
            if (deepOcean || waterDepth >= 7) return DEEP_TRENCH;
            if (waterDepth <= 5) return CORAL_SHELF;
            return OPEN_OCEAN;
        }
        return waterDepth <= 2 ? LAKE_EDGE : QUIET_POOL;
    }
}
