package dev.tigykalash.castaway.fishing;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public final class FishCatalog {
    private static final ConcurrentMap<String, FishProfile> PROFILES = new ConcurrentHashMap<>();

    private FishCatalog() {
    }

    public static void registerDefaults() {
        registerIfMissing(new FishProfile(
                "sunny_darter", "Sunny Darter", "fish.castaway_fishing.sunny_darter",
                FishRarity.COMMON, 0.2, 1.4, 2, 0.25
        ));
        registerIfMissing(new FishProfile(
                "blue_ribbon", "Blue Ribbon", "fish.castaway_fishing.blue_ribbon",
                FishRarity.COMMON, 0.4, 2.8, 3, 0.35
        ));
        registerIfMissing(new FishProfile(
                "coral_glider", "Coral Glider", "fish.castaway_fishing.coral_glider",
                FishRarity.UNCOMMON, 0.8, 4.5, 6, 0.52
        ));
        registerIfMissing(new FishProfile(
                "moonfin", "Moonfin", "fish.castaway_fishing.moonfin",
                FishRarity.RARE, 1.5, 8.0, 12, 0.72
        ));
        registerIfMissing(new FishProfile(
                "glassfin", "Glassfin", "fish.castaway_fishing.glassfin",
                FishRarity.EPIC, 2.0, 12.0, 20, 0.9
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

    public static Collection<FishProfile> all() {
        return List.copyOf(PROFILES.values());
    }

    public static int size() {
        return PROFILES.size();
    }
}
