package dev.tigykalash.castaway.progress;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.tigykalash.castaway.fishing.FishProfile;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public record FishingProgress(
        Map<String, Integer> fishCatches,
        Map<String, Double> bestWeightsKg,
        int totalCatches,
        long totalEarnings,
        int rodLevel,
        int reelLevel,
        int lineLevel
) {
    public static final Codec<FishingProgress> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(Codec.STRING, Codec.INT)
                    .optionalFieldOf("fish_catches", Map.of())
                    .forGetter(FishingProgress::fishCatches),
            Codec.unboundedMap(Codec.STRING, Codec.DOUBLE)
                    .optionalFieldOf("best_weights_kg", Map.of())
                    .forGetter(FishingProgress::bestWeightsKg),
            Codec.INT.optionalFieldOf("total_catches", 0).forGetter(FishingProgress::totalCatches),
            Codec.LONG.optionalFieldOf("total_earnings", 0L).forGetter(FishingProgress::totalEarnings),
            Codec.INT.optionalFieldOf("rod_level", 0).forGetter(FishingProgress::rodLevel),
            Codec.INT.optionalFieldOf("reel_level", 0).forGetter(FishingProgress::reelLevel),
            Codec.INT.optionalFieldOf("line_level", 0).forGetter(FishingProgress::lineLevel)
    ).apply(instance, FishingProgress::new));

    public FishingProgress {
        fishCatches = Map.copyOf(Objects.requireNonNull(fishCatches, "fishCatches"));
        bestWeightsKg = Map.copyOf(Objects.requireNonNull(bestWeightsKg, "bestWeightsKg"));

        if (totalCatches < 0 || totalEarnings < 0) {
            throw new IllegalArgumentException("Progress totals cannot be negative.");
        }
        validateLevel(rodLevel);
        validateLevel(reelLevel);
        validateLevel(lineLevel);

        for (Map.Entry<String, Integer> entry : fishCatches.entrySet()) {
            if (entry.getKey().isBlank() || entry.getValue() == null || entry.getValue() < 0) {
                throw new IllegalArgumentException("Fish catch statistics are invalid.");
            }
        }
        for (Map.Entry<String, Double> entry : bestWeightsKg.entrySet()) {
            if (entry.getKey().isBlank() || entry.getValue() == null
                    || !Double.isFinite(entry.getValue()) || entry.getValue() <= 0.0) {
                throw new IllegalArgumentException("Best fish weight statistics are invalid.");
            }
        }
    }

    public static FishingProgress empty() {
        return new FishingProgress(Map.of(), Map.of(), 0, 0L, 0, 0, 0);
    }

    public FishingProgress recordCatch(FishProfile fish, double weightKg) {
        Objects.requireNonNull(fish, "fish");
        if (!Double.isFinite(weightKg) || weightKg < fish.minWeightKg() || weightKg > fish.maxWeightKg()) {
            throw new IllegalArgumentException("Catch weight is outside the fish profile range.");
        }

        Map<String, Integer> catches = new HashMap<>(fishCatches);
        catches.merge(fish.id(), 1, Integer::sum);

        Map<String, Double> records = new HashMap<>(bestWeightsKg);
        records.merge(fish.id(), weightKg, Math::max);

        return new FishingProgress(
                catches,
                records,
                totalCatches + 1,
                totalEarnings,
                rodLevel,
                reelLevel,
                lineLevel
        );
    }

    public FishingProgress addEarnings(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Earnings cannot be negative.");
        }

        return new FishingProgress(
                fishCatches,
                bestWeightsKg,
                totalCatches,
                totalEarnings + amount,
                rodLevel,
                reelLevel,
                lineLevel
        );
    }

    public int level(UpgradeKind kind) {
        return switch (kind) {
            case ROD -> rodLevel;
            case REEL -> reelLevel;
            case LINE -> lineLevel;
        };
    }

    public FishingProgress withUpgrade(UpgradeKind kind) {
        if (level(kind) >= UpgradeKind.MAX_LEVEL) {
            throw new IllegalStateException("This upgrade is already at maximum level.");
        }

        return switch (kind) {
            case ROD -> new FishingProgress(
                    fishCatches, bestWeightsKg, totalCatches, totalEarnings,
                    rodLevel + 1, reelLevel, lineLevel
            );
            case REEL -> new FishingProgress(
                    fishCatches, bestWeightsKg, totalCatches, totalEarnings,
                    rodLevel, reelLevel + 1, lineLevel
            );
            case LINE -> new FishingProgress(
                    fishCatches, bestWeightsKg, totalCatches, totalEarnings,
                    rodLevel, reelLevel, lineLevel + 1
            );
        };
    }

    public int discoveredSpecies() {
        return (int) fishCatches.values().stream().filter(count -> count > 0).count();
    }

    public String recordFishId() {
        return bestWeightsKg.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("");
    }

    public double heaviestCatchKg() {
        return bestWeightsKg.values().stream().mapToDouble(Double::doubleValue).max().orElse(0.0);
    }

    private static void validateLevel(int level) {
        if (level < 0 || level > UpgradeKind.MAX_LEVEL) {
            throw new IllegalArgumentException("Upgrade level must be between 0 and " + UpgradeKind.MAX_LEVEL + ".");
        }
    }
}
