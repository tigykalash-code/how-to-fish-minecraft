package dev.tigykalash.castaway.fishing;

import java.util.Objects;

public record FishProfile(
        String id,
        String displayName,
        String translationKey,
        FishRarity rarity,
        FishHabitat habitat,
        boolean nightOnly,
        double minWeightKg,
        double maxWeightKg,
        int baseSellPrice,
        double pullStrength
) {
    public FishProfile {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(displayName, "displayName");
        Objects.requireNonNull(translationKey, "translationKey");
        Objects.requireNonNull(rarity, "rarity");
        Objects.requireNonNull(habitat, "habitat");

        if (!id.matches("[a-z0-9_]+")) {
            throw new IllegalArgumentException("Fish id must contain only lowercase letters, digits, and underscores.");
        }
        if (displayName.isBlank() || translationKey.isBlank()) {
            throw new IllegalArgumentException("Fish name and translation key cannot be blank.");
        }
        if (!Double.isFinite(minWeightKg) || !Double.isFinite(maxWeightKg)
                || minWeightKg <= 0.0 || maxWeightKg < minWeightKg) {
            throw new IllegalArgumentException("Fish weight range is invalid.");
        }
        if (baseSellPrice < 0) {
            throw new IllegalArgumentException("Fish sell price cannot be negative.");
        }
        if (!Double.isFinite(pullStrength) || pullStrength < 0.0 || pullStrength > 1.0) {
            throw new IllegalArgumentException("Pull strength must be between 0 and 1.");
        }
    }

    public int sellPriceForWeight(double weightKg) {
        if (!Double.isFinite(weightKg) || weightKg < minWeightKg || weightKg > maxWeightKg) {
            throw new IllegalArgumentException("Weight is outside this fish's valid range.");
        }

        return Math.max(1, baseSellPrice + (int) Math.floor(weightKg));
    }
}
