package dev.tigykalash.castaway.fishing;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.clock.WorldClocks;

import java.util.Collection;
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
        registerIfMissing(new FishProfile(
                "sunny_darter", "Sunny Darter", "fish.castaway_fishing.sunny_darter",
                FishRarity.COMMON, FishHabitat.RIVER, false, 0.2, 1.4, 2, 0.25
        ));
        registerIfMissing(new FishProfile(
                "blue_ribbon", "Blue Ribbon", "fish.castaway_fishing.blue_ribbon",
                FishRarity.COMMON, FishHabitat.ANY, false, 0.4, 2.8, 3, 0.35
        ));
        registerIfMissing(new FishProfile(
                "coral_glider", "Coral Glider", "fish.castaway_fishing.coral_glider",
                FishRarity.UNCOMMON, FishHabitat.OCEAN, false, 0.8, 4.5, 6, 0.52
        ));
        registerIfMissing(new FishProfile(
                "moonfin", "Moonfin", "fish.castaway_fishing.moonfin",
                FishRarity.RARE, FishHabitat.ANY, true, 1.5, 8.0, 12, 0.72
        ));
        registerIfMissing(new FishProfile(
                "glassfin", "Glassfin", "fish.castaway_fishing.glassfin",
                FishRarity.EPIC, FishHabitat.DEEP_OCEAN, true, 2.0, 12.0, 20, 0.9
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
     * Selects a catch from the player's current biome and local world time.
     * The logical server performs this roll; clients cannot choose a fish.
     */
    public static Optional<FishProfile> selectFor(ServerPlayer player) {
        Holder<Biome> biome = player.level().getBiome(player.blockPosition());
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

        List<FishProfile> available = PROFILES.values().stream()
                .filter(profile -> !profile.nightOnly() || night)
                .filter(profile -> switch (profile.habitat()) {
                    case ANY -> true;
                    case RIVER -> river;
                    case OCEAN -> ocean;
                    case DEEP_OCEAN -> deepOcean;
                })
                .toList();

        // If a custom biome has no registered habitat yet, retain a basic catch
        // option rather than making fishing impossible.
        if (available.isEmpty()) {
            available = PROFILES.values().stream()
                    .filter(profile -> profile.habitat() == FishHabitat.ANY)
                    .filter(profile -> !profile.nightOnly() || night)
                    .toList();
        }

        if (available.isEmpty()) {
            return Optional.empty();
        }

        int totalWeight = available.stream().mapToInt(FishCatalog::rarityWeight).sum();
        int roll = ThreadLocalRandom.current().nextInt(totalWeight);

        for (FishProfile profile : available) {
            roll -= rarityWeight(profile);
            if (roll < 0) {
                return Optional.of(profile);
            }
        }

        return Optional.of(available.getLast());
    }

    public static String formatCatchName(FishProfile profile, double weightKg) {
        return profile.displayName() + " — " + String.format(Locale.ROOT, "%.2f", weightKg) + " kg";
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
