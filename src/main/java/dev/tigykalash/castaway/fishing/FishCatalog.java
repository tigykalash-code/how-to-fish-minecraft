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

    public static void register(FishProfile profile) {
        if (profile == null) {
            throw new IllegalArgumentException("Fish profile cannot be null.");
        }

        FishProfile previous = PROFILES.putIfAbsent(profile.id(), profile);
        if (previous != null) {
            throw new IllegalStateException("A fish profile is already registered with id: " + profile.id());
        }
    }

    public static Optional<FishProfile> find(String id) {
        return Optional.ofNullable(PROFILES.get(id));
    }

    public static Collection<FishProfile> all() {
        return List.copyOf(PROFILES.values());
    }

    public static int size() {
        return PROFILES.size();
    }
}
