package dev.tigykalash.castaway.progress;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.tigykalash.castaway.fishing.FishProfile;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public record FishingProgress(
        Map<String, Integer> fishCatches,
        Map<String, Double> bestWeightsKg,
        int totalCatches,
        long totalEarnings,
        int rodLevel,
        int reelLevel,
        int lineLevel,
        Set<String> ownedRodIds,
        String equippedRodId,
        Set<String> ownedReelIds,
        String equippedReelId,
        Set<String> ownedLineIds,
        String equippedLineId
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
            Codec.INT.optionalFieldOf("line_level", 0).forGetter(FishingProgress::lineLevel),
            Codec.STRING.listOf().xmap(Set::copyOf, values -> values.stream().sorted().toList())
                    .optionalFieldOf("owned_rods", Set.of(RodType.STARTER.id())).forGetter(FishingProgress::ownedRodIds),
            Codec.STRING.optionalFieldOf("equipped_rod", RodType.STARTER.id()).forGetter(FishingProgress::equippedRodId),
            Codec.STRING.listOf().xmap(Set::copyOf, values -> values.stream().sorted().toList())
                    .optionalFieldOf("owned_reels", Set.of(ReelType.STARTER.id())).forGetter(FishingProgress::ownedReelIds),
            Codec.STRING.optionalFieldOf("equipped_reel", ReelType.STARTER.id()).forGetter(FishingProgress::equippedReelId),
            Codec.STRING.listOf().xmap(Set::copyOf, values -> values.stream().sorted().toList())
                    .optionalFieldOf("owned_lines", Set.of(LineType.STARTER.id())).forGetter(FishingProgress::ownedLineIds),
            Codec.STRING.optionalFieldOf("equipped_line", LineType.STARTER.id()).forGetter(FishingProgress::equippedLineId)
    ).apply(instance, FishingProgress::new));

    public FishingProgress {
        fishCatches = Map.copyOf(Objects.requireNonNull(fishCatches, "fishCatches"));
        bestWeightsKg = Map.copyOf(Objects.requireNonNull(bestWeightsKg, "bestWeightsKg"));
        ownedRodIds = Set.copyOf(Objects.requireNonNull(ownedRodIds, "ownedRodIds"));
        Objects.requireNonNull(equippedRodId, "equippedRodId");
        validateOwnership(ownedRodIds, equippedRodId, RodType.STARTER.id(),
                id -> RodType.find(id).isPresent(), "rod");
        ownedReelIds = Set.copyOf(Objects.requireNonNull(ownedReelIds, "ownedReelIds"));
        Objects.requireNonNull(equippedReelId, "equippedReelId");
        validateOwnership(ownedReelIds, equippedReelId, ReelType.STARTER.id(),
                id -> ReelType.find(id).isPresent(), "reel");
        ownedLineIds = Set.copyOf(Objects.requireNonNull(ownedLineIds, "ownedLineIds"));
        Objects.requireNonNull(equippedLineId, "equippedLineId");
        validateOwnership(ownedLineIds, equippedLineId, LineType.STARTER.id(),
                id -> LineType.find(id).isPresent(), "line");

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

    public FishingProgress(Map<String, Integer> fishCatches, Map<String, Double> bestWeightsKg,
                           int totalCatches, long totalEarnings, int rodLevel, int reelLevel, int lineLevel) {
        this(fishCatches, bestWeightsKg, totalCatches, totalEarnings, rodLevel, reelLevel, lineLevel,
                Set.of(RodType.STARTER.id()), RodType.STARTER.id(),
                Set.of(ReelType.STARTER.id()), ReelType.STARTER.id(),
                Set.of(LineType.STARTER.id()), LineType.STARTER.id());
    }

    public static FishingProgress empty() {
        return new FishingProgress(Map.of(), Map.of(), 0, 0L, 0, 0, 0,
                Set.of(RodType.STARTER.id()), RodType.STARTER.id(),
                Set.of(ReelType.STARTER.id()), ReelType.STARTER.id(),
                Set.of(LineType.STARTER.id()), LineType.STARTER.id());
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
                lineLevel,
                ownedRodIds,
                equippedRodId,
                ownedReelIds,
                equippedReelId,
                ownedLineIds,
                equippedLineId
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
                lineLevel,
                ownedRodIds,
                equippedRodId,
                ownedReelIds,
                equippedReelId,
                ownedLineIds,
                equippedLineId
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
                    rodLevel + 1, reelLevel, lineLevel, ownedRodIds, equippedRodId,
                    ownedReelIds, equippedReelId, ownedLineIds, equippedLineId
            );
            case REEL -> new FishingProgress(
                    fishCatches, bestWeightsKg, totalCatches, totalEarnings,
                    rodLevel, reelLevel + 1, lineLevel, ownedRodIds, equippedRodId,
                    ownedReelIds, equippedReelId, ownedLineIds, equippedLineId
            );
            case LINE -> new FishingProgress(
                    fishCatches, bestWeightsKg, totalCatches, totalEarnings,
                    rodLevel, reelLevel, lineLevel + 1, ownedRodIds, equippedRodId,
                    ownedReelIds, equippedReelId, ownedLineIds, equippedLineId
            );
        };
    }

    public FishingProgress unlockRod(RodType rod) {
        if (ownedRodIds.contains(rod.id())) return this;
        Set<String> owned = new java.util.HashSet<>(ownedRodIds);
        owned.add(rod.id());
        return new FishingProgress(fishCatches, bestWeightsKg, totalCatches, totalEarnings,
                rodLevel, reelLevel, lineLevel, owned, equippedRodId,
                ownedReelIds, equippedReelId, ownedLineIds, equippedLineId);
    }

    public FishingProgress equipRod(RodType rod) {
        if (!ownedRodIds.contains(rod.id())) throw new IllegalStateException("Rod is not unlocked.");
        return new FishingProgress(fishCatches, bestWeightsKg, totalCatches, totalEarnings,
                rodLevel, reelLevel, lineLevel, ownedRodIds, rod.id(),
                ownedReelIds, equippedReelId, ownedLineIds, equippedLineId);
    }

    public RodType equippedRod() { return RodType.byId(equippedRodId); }

    public FishingProgress unlockReel(ReelType reel) {
        Objects.requireNonNull(reel, "reel");
        if (ownedReelIds.contains(reel.id())) return this;
        Set<String> owned = new java.util.HashSet<>(ownedReelIds);
        owned.add(reel.id());
        return new FishingProgress(fishCatches, bestWeightsKg, totalCatches, totalEarnings,
                rodLevel, reelLevel, lineLevel, ownedRodIds, equippedRodId,
                owned, equippedReelId, ownedLineIds, equippedLineId);
    }

    public FishingProgress equipReel(ReelType reel) {
        Objects.requireNonNull(reel, "reel");
        if (!ownedReelIds.contains(reel.id())) throw new IllegalStateException("Reel is not unlocked.");
        return new FishingProgress(fishCatches, bestWeightsKg, totalCatches, totalEarnings,
                rodLevel, reelLevel, lineLevel, ownedRodIds, equippedRodId,
                ownedReelIds, reel.id(), ownedLineIds, equippedLineId);
    }

    public ReelType equippedReel() { return ReelType.byId(equippedReelId); }

    public FishingProgress unlockLine(LineType line) {
        Objects.requireNonNull(line, "line");
        if (ownedLineIds.contains(line.id())) return this;
        Set<String> owned = new java.util.HashSet<>(ownedLineIds);
        owned.add(line.id());
        return new FishingProgress(fishCatches, bestWeightsKg, totalCatches, totalEarnings,
                rodLevel, reelLevel, lineLevel, ownedRodIds, equippedRodId,
                ownedReelIds, equippedReelId, owned, equippedLineId);
    }

    public FishingProgress equipLine(LineType line) {
        Objects.requireNonNull(line, "line");
        if (!ownedLineIds.contains(line.id())) throw new IllegalStateException("Line is not unlocked.");
        return new FishingProgress(fishCatches, bestWeightsKg, totalCatches, totalEarnings,
                rodLevel, reelLevel, lineLevel, ownedRodIds, equippedRodId,
                ownedReelIds, equippedReelId, ownedLineIds, line.id());
    }

    public LineType equippedLine() { return LineType.byId(equippedLineId); }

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

    private static void validateOwnership(Set<String> owned, String equipped, String starter,
                                          java.util.function.Predicate<String> known, String label) {
        if (owned.isEmpty() || !owned.contains(starter) || !owned.contains(equipped)
                || !known.test(equipped) || owned.stream().anyMatch(id -> !known.test(id))) {
            throw new IllegalArgumentException(label + " ownership data is invalid.");
        }
    }

    private static void validateLevel(int level) {
        if (level < 0 || level > UpgradeKind.MAX_LEVEL) {
            throw new IllegalArgumentException("Upgrade level must be between 0 and " + UpgradeKind.MAX_LEVEL + ".");
        }
    }
}
