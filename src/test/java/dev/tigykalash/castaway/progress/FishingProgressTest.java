package dev.tigykalash.castaway.progress;

import dev.tigykalash.castaway.fishing.FishHabitat;
import dev.tigykalash.castaway.fishing.FishProfile;
import dev.tigykalash.castaway.fishing.FishRarity;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FishingProgressTest {
    private FishProfile fish(String id, String name) {
        return new FishProfile(
                id, name, "fish.castaway_fishing." + id,
                FishRarity.COMMON, FishHabitat.ANY, false,
                0.2, 4.0, 5, 0.3
        );
    }

    @Test
    void recordsFishCountAndBestWeight() {
        FishingProgress progress = FishingProgress.empty()
                .recordCatch(fish("blue_ribbon", "Blue Ribbon"), 1.2)
                .recordCatch(fish("blue_ribbon", "Blue Ribbon"), 2.4)
                .recordCatch(fish("cloud_minnow", "Cloud Minnow"), 0.7);

        assertEquals(3, progress.totalCatches());
        assertEquals(2, progress.discoveredSpecies());
        assertEquals(2, progress.fishCatches().get("blue_ribbon"));
        assertEquals(2.4, progress.bestWeightsKg().get("blue_ribbon"), 0.0001);
        assertEquals("blue_ribbon", progress.recordFishId());
    }

    @Test
    void earningsAreTrackedSeparatelyFromFishCounts() {
        FishingProgress progress = FishingProgress.empty()
                .recordCatch(fish("blue_ribbon", "Blue Ribbon"), 1.2)
                .addEarnings(12);

        assertEquals(1, progress.totalCatches());
        assertEquals(12, progress.totalEarnings());
    }

    @Test
    void earningsAndCatchUpdatesKeepRodLoadout() {
        FishingProgress progress = FishingProgress.empty().unlockRod(RodType.RIVER).equipRod(RodType.RIVER)
                .addEarnings(10).recordCatch(fish("river_fish", "River Fish"), 1.0);
        assertEquals(RodType.RIVER, progress.equippedRod());
        assertEquals(Set.of(RodType.STARTER.id(), RodType.RIVER.id()), progress.ownedRodIds());
    }

    @Test
    void upgradesIncreaseOnlyTheirOwnLevel() {
        FishingProgress progress = FishingProgress.empty()
                .withUpgrade(UpgradeKind.ROD)
                .withUpgrade(UpgradeKind.REEL)
                .withUpgrade(UpgradeKind.LINE);

        assertEquals(1, progress.rodLevel());
        assertEquals(1, progress.reelLevel());
        assertEquals(1, progress.lineLevel());
    }

    @Test
    void upgradeLevelsCannotExceedMaximum() {
        FishingProgress progress = FishingProgress.empty()
                .withUpgrade(UpgradeKind.ROD)
                .withUpgrade(UpgradeKind.ROD)
                .withUpgrade(UpgradeKind.ROD);

        assertThrows(IllegalStateException.class, () -> progress.withUpgrade(UpgradeKind.ROD));
    }

    @Test
    void rodUnlockAndEquipmentChoicePersistInProgressState() {
        FishingProgress progress = FishingProgress.empty().unlockRod(RodType.RIVER).equipRod(RodType.RIVER);
        assertEquals(Set.of(RodType.STARTER.id(), RodType.RIVER.id()), progress.ownedRodIds());
        assertEquals(RodType.RIVER, progress.equippedRod());
    }

    @Test
    void lockedRodCannotBeEquipped() {
        assertThrows(IllegalStateException.class, () -> FishingProgress.empty().equipRod(RodType.OCEAN));
    }

    @Test
    void reelAndLineLoadoutsPersistAcrossJournalUpdates() {
        FishingProgress progress = FishingProgress.empty()
                .unlockReel(ReelType.QUICK).equipReel(ReelType.QUICK)
                .unlockLine(LineType.BRAIDED).equipLine(LineType.BRAIDED)
                .addEarnings(12).recordCatch(fish("gear_test", "Gear Test"), 1.5);

        assertEquals(ReelType.QUICK, progress.equippedReel());
        assertEquals(LineType.BRAIDED, progress.equippedLine());
        assertEquals(Set.of(ReelType.STARTER.id(), ReelType.QUICK.id()), progress.ownedReelIds());
        assertEquals(Set.of(LineType.STARTER.id(), LineType.BRAIDED.id()), progress.ownedLineIds());
    }

    @Test
    void lockedReelAndLineCannotBeEquipped() {
        assertThrows(IllegalStateException.class, () -> FishingProgress.empty().equipReel(ReelType.POWER));
        assertThrows(IllegalStateException.class, () -> FishingProgress.empty().equipLine(LineType.BRAIDED));
    }

    @Test
    void invalidCatchWeightIsRejected() {
        assertThrows(IllegalArgumentException.class, () ->
                FishingProgress.empty().recordCatch(fish("blue_ribbon", "Blue Ribbon"), 9.0)
        );
    }

    @Test
    void progressMapsAreImmutableCopies() {
        var mutableCounts = new java.util.HashMap<String, Integer>();
        mutableCounts.put("blue_ribbon", 2);

        FishingProgress progress = new FishingProgress(
                mutableCounts, Map.of("blue_ribbon", 1.7),
                2, 0, 0, 0, 0
        );
        mutableCounts.put("blue_ribbon", 99);

        assertEquals(2, progress.fishCatches().get("blue_ribbon"));
        assertThrows(UnsupportedOperationException.class,
                () -> progress.fishCatches().put("new_fish", 1));
    }
}
