package dev.tigykalash.castaway.fishing;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.clock.WorldClocks;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ThreadLocalRandom;

public final class FishCatalog {
    private static final ConcurrentMap<String, FishProfile> PROFILES = new ConcurrentHashMap<>();

    private FishCatalog() {
    }

    public static void registerDefaults() {
        // River species
        registerIfMissing(new FishProfile(
                "sunny_darter", "Sunny Darter", "fish.castaway_fishing.sunny_darter",
                FishRarity.COMMON, FishHabitat.RIVER, false, 0.2, 1.4, 2, 0.25
        ));
        registerIfMissing(new FishProfile(
                "silver_roach", "Silver Roach", "fish.castaway_fishing.silver_roach",
                FishRarity.COMMON, FishHabitat.RIVER, false, 0.15, 1.1, 2, 0.18
        ));
        registerIfMissing(new FishProfile(
                "reed_pike", "Reed Pike", "fish.castaway_fishing.reed_pike",
                FishRarity.UNCOMMON, FishHabitat.RIVER, false, 0.7, 6.0, 6, 0.48
        ));
        registerIfMissing(new FishProfile(
                "stone_catfish", "Stone Catfish", "fish.castaway_fishing.stone_catfish",
                FishRarity.UNCOMMON, FishHabitat.RIVER, true, 1.0, 8.5, 8, 0.58
        ));

        // Fish that can be found in most ordinary waters
        registerIfMissing(new FishProfile(
                "blue_ribbon", "Blue Ribbon", "fish.castaway_fishing.blue_ribbon",
                FishRarity.COMMON, FishHabitat.ANY, false, 0.4, 2.8, 3, 0.35
        ));
        registerIfMissing(new FishProfile(
                "cloud_minnow", "Cloud Minnow", "fish.castaway_fishing.cloud_minnow",
                FishRarity.COMMON, FishHabitat.ANY, false, 0.1, 0.9, 2, 0.15
        ));
        registerIfMissing(new FishProfile(
                "golden_koi", "Golden Koi", "fish.castaway_fishing.golden_koi",
                FishRarity.RARE, FishHabitat.ANY, false, 1.0, 5.5, 14, 0.68
        ));
        registerIfMissing(new FishProfile(
                "moonfin", "Moonfin", "fish.castaway_fishing.moonfin",
                FishRarity.RARE, FishHabitat.ANY, true, 1.5, 8.0, 12, 0.72
        ));

        // Ocean species
        registerIfMissing(new FishProfile(
                "coral_glider", "Coral Glider", "fish.castaway_fishing.coral_glider",
                FishRarity.UNCOMMON, FishHabitat.OCEAN, false, 0.8, 4.5, 6, 0.52
        ));
        registerIfMissing(new FishProfile(
                "tide_runner", "Tide Runner", "fish.castaway_fishing.tide_runner",
                FishRarity.COMMON, FishHabitat.OCEAN, false, 0.5, 3.0, 4, 0.32
        ));
        registerIfMissing(new FishProfile(
                "sunscale_tuna", "Sunscale Tuna", "fish.castaway_fishing.sunscale_tuna",
                FishRarity.RARE, FishHabitat.OCEAN, false, 3.0, 18.0, 18, 0.82
        ));

        // Deep-ocean night species
        registerIfMissing(new FishProfile(
                "glassfin", "Glassfin", "fish.castaway_fishing.glassfin",
                FishRarity.EPIC, FishHabitat.DEEP_OCEAN, true, 2.0, 12.0, 20, 0.9
        ));
        registerIfMissing(new FishProfile(
                "abyssal_lantern", "Abyssal Lantern", "fish.castaway_fishing.abyssal_lantern",
                FishRarity.EPIC, FishHabitat.DEEP_OCEAN, true, 1.5, 10.0, 22, 0.94
        ));
        registerIfMissing(new FishProfile(
                "starry_eel", "Starry Eel", "fish.castaway_fishing.starry_eel",
                FishRarity.RARE, FishHabitat.DEEP_OCEAN, true, 1.2, 7.0, 16, 0.78
        ));
    }

    public static void register(FishProfile profile) {
        if (profile == null) {
            throw new IllegalArgumentException("Fish profile cannot be null.");
        }

        FishProfile previous = PROFILES.putIfAbsent(profile.id(), profile);
        if (previous != null) {
            throw new IllegalStateException("A fish profile is already registered with id: " + profile.id());
        }
    }

    private static void registerIfMissing(FishProfile profile) {
        PROFILES.putIfAbsent(profile.id(), profile);
    }

    public static Optional<FishProfile> find(String id) {
        return Optional.ofNullable(PROFILES.get(id));
    }

    public static Optional<FishProfile> findByDisplayName(String displayName) {
        return PROFILES.values().stream()
                .filter(profile -> profile.displayName().equals(displayName))
                .findFirst();
    }

    /**
     * Returns every species available in the player's current biome and world time.
     */
    public static List<FishProfile> availableFor(ServerPlayer player) {
        return availableFor(player, player.blockPosition());
    }

    public static List<FishProfile> availableFor(ServerPlayer player, net.minecraft.core.BlockPos waterPos) {
        Holder<Biome> biome = player.level().getBiome(waterPos);
        boolean river = biome.is(BiomeTags.IS_RIVER);
        boolean ocean = biome.is(BiomeTags.IS_OCEAN);
        boolean deepOcean = biome.is(BiomeTags.IS_DEEP_OCEAN);

        long worldClockTicks = player.level().clockManager().getInstance(
                player.level().registryAccess()
                        .lookupOrThrow(Registries.WORLD_CLOCK)
                        .getOrThrow(WorldClocks.OVERWORLD)
        ).totalTicks();
        long timeOfDay = Math.floorMod(worldClockTicks, 24_000L);
        boolean night = timeOfDay >= 13_000L && timeOfDay <= 23_000L;

        return availableFor(river, ocean, deepOcean, night);
    }

    /**
     * Package-visible for deterministic catalog tests.
     */
    static List<FishProfile> availableFor(
            boolean river,
            boolean ocean,
            boolean deepOcean,
            boolean night
    ) {
        List<FishProfile> available = PROFILES.values().stream()
                .filter(profile -> !profile.nightOnly() || night)
                .filter(profile -> switch (profile.habitat()) {
                    case ANY -> true;
                    case RIVER -> river;
                    case OCEAN -> ocean || deepOcean;
                    case DEEP_OCEAN -> deepOcean;
                })
                .sorted(Comparator.comparing(FishProfile::id))
                .toList();

        // A custom biome without a recognised habitat still has the general fish pool.
        if (available.isEmpty()) {
            available = PROFILES.values().stream()
                    .filter(profile -> profile.habitat() == FishHabitat.ANY)
                    .filter(profile -> !profile.nightOnly() || night)
                    .sorted(Comparator.comparing(FishProfile::id))
                    .toList();
        }

        return available;
    }

    /**
     * Selects from the current habitat pool. The previous catch is avoided
     * when other species are available, making variety visible during testing.
     */
    public static Optional<FishProfile> selectFor(ServerPlayer player, String avoidFishId) {
        return selectFor(player, avoidFishId, BaitKind.NONE);
    }

    public static Optional<FishProfile> selectFor(ServerPlayer player, String avoidFishId, BaitKind bait) {
        return selectFor(player, avoidFishId, bait, FishingSpot.detect(player, player.blockPosition()));
    }

    public static Optional<FishProfile> selectFor(ServerPlayer player, String avoidFishId,
                                                   BaitKind bait, FishingSpot spot) {
        return selectFor(player, avoidFishId, bait, spot, player.blockPosition());
    }

    public static Optional<FishProfile> selectFor(ServerPlayer player, String avoidFishId,
                                                   BaitKind bait, FishingSpot spot,
                                                   net.minecraft.core.BlockPos waterPos) {
        return selectFor(player, avoidFishId, bait, spot,
                FishingConditions.detect(player, waterPos), waterPos);
    }

    public static Optional<FishProfile> selectFor(ServerPlayer player, String avoidFishId,
                                                   BaitKind bait, FishingSpot spot,
                                                   FishingConditions conditions,
                                                   net.minecraft.core.BlockPos waterPos) {
        List<FishProfile> available = availableFor(player, waterPos);
        if (bait != BaitKind.NONE) {
            List<FishProfile> attracted = available.stream().filter(bait::attracts).toList();
            if (!attracted.isEmpty()) available = attracted;
        }
        if (available.size() > 1 && avoidFishId != null) {
            List<FishProfile> alternatives = available.stream()
                    .filter(profile -> !profile.id().equals(avoidFishId))
                    .toList();
            if (!alternatives.isEmpty()) {
                available = alternatives;
            }
        }

        if (available.isEmpty()) {
            return Optional.empty();
        }

        int totalWeight = available.stream()
                .mapToInt(profile -> rarityWeight(profile) * spot.weightMultiplier(profile)
                        * conditions.weightMultiplier(profile))
                .sum();
        int roll = ThreadLocalRandom.current().nextInt(totalWeight);

        for (FishProfile profile : available) {
            roll -= rarityWeight(profile) * spot.weightMultiplier(profile)
                    * conditions.weightMultiplier(profile);
            if (roll < 0) {
                return Optional.of(profile);
            }
        }

        return Optional.of(available.getLast());
    }

    public static String formatCatchName(FishProfile profile, double weightKg) {
        return profile.displayName() + " — " + String.format(Locale.ROOT, "%.2f", weightKg) + " kg";
    }

    /**
     * Uses three distinct vanilla fish appearances as temporary placeholders.
     * Each catch still has a unique species name and weight.
     */
    public enum CatchVisual {
        COD,
        SALMON,
        TROPICAL_FISH
    }

    public static CatchVisual catchVisualFor(FishProfile profile) {
        return switch (profile.id()) {
            case "blue_ribbon", "reed_pike", "stone_catfish", "tide_runner" -> CatchVisual.SALMON;
            case "coral_glider", "golden_koi", "glassfin", "abyssal_lantern", "starry_eel" -> CatchVisual.TROPICAL_FISH;
            default -> CatchVisual.COD;
        };
    }

    public static ItemStack createCatchStack(FishProfile profile, double weightKg) {
        Item item = switch (catchVisualFor(profile)) {
            case COD -> Items.COD;
            case SALMON -> Items.SALMON;
            case TROPICAL_FISH -> Items.TROPICAL_FISH;
        };

        ItemStack stack = new ItemStack(item);
        stack.set(
                net.minecraft.core.component.DataComponents.CUSTOM_NAME,
                net.minecraft.network.chat.Component.literal(formatCatchName(profile, weightKg))
        );
        return stack;
    }

    public static Optional<CaughtFish> parseCatchName(String itemName) {
        for (FishProfile profile : PROFILES.values()) {
            String prefix = profile.displayName() + " — ";
            if (!itemName.startsWith(prefix) || !itemName.endsWith(" kg")) {
                continue;
            }

            String weightText = itemName.substring(prefix.length(), itemName.length() - 3);
            try {
                double weightKg = Double.parseDouble(weightText);
                if (Double.isFinite(weightKg)
                        && weightKg >= profile.minWeightKg()
                        && weightKg <= profile.maxWeightKg()) {
                    return Optional.of(new CaughtFish(profile, weightKg));
                }
            } catch (NumberFormatException ignored) {
                return Optional.empty();
            }
        }

        return Optional.empty();
    }

    private static int rarityWeight(FishProfile profile) {
        return switch (profile.rarity()) {
            case COMMON -> 55;
            case UNCOMMON -> 27;
            case RARE -> 13;
            case EPIC, LEGENDARY -> 5;
        };
    }

    public record CaughtFish(FishProfile profile, double weightKg) {
        public int sellPrice() {
            return profile.sellPriceForWeight(weightKg);
        }
    }

    public static Collection<FishProfile> all() {
        return List.copyOf(PROFILES.values());
    }

    public static int size() {
        return PROFILES.size();
    }
}
