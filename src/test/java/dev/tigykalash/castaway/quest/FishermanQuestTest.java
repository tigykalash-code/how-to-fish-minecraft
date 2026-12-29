package dev.tigykalash.castaway.quest;

import dev.tigykalash.castaway.fishing.FishHabitat;
import dev.tigykalash.castaway.fishing.FishProfile;
import dev.tigykalash.castaway.fishing.FishRarity;
import dev.tigykalash.castaway.progress.FishingProgress;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FishermanQuestTest {
    private FishProfile fish(String id, double maxWeight) {
        return new FishProfile(
                id, id, "fish.castaway_fishing." + id,
                FishRarity.COMMON, FishHabitat.ANY, false,
                0.2, maxWeight, 5, 0.3
        );
    }

    @Test
    void fiveCatchesCompleteTheBeginnerContract() {
        FishingProgress progress = FishingProgress.empty();
        FishProfile fish = fish("blue_ribbon", 6.0);
        for (int i = 0; i < 5; i++) {
            progress = progress.recordCatch(fish, 1.0);
        }

        assertTrue(FishermanQuest.FIRST_CATCHES.isComplete(progress));
        assertEquals("5/5", FishermanQuest.FIRST_CATCHES.progressText(progress));
        assertEquals(8, FishermanQuest.FIRST_CATCHES.emeraldReward());
        assertFalse(FishermanQuest.SPECIES_COLLECTOR.isComplete(progress));
    }

    @Test
    void collectingFiveDistinctSpeciesCompletesCollectorContract() {
        FishingProgress progress = FishingProgress.empty();
        for (int i = 0; i < 5; i++) {
            progress = progress.recordCatch(fish("species_" + i, 6.0), 1.0);
        }

        assertTrue(FishermanQuest.SPECIES_COLLECTOR.isComplete(progress));
        assertEquals("5/5", FishermanQuest.SPECIES_COLLECTOR.progressText(progress));
        assertEquals(14, FishermanQuest.SPECIES_COLLECTOR.emeraldReward());
    }

    @Test
    void catchHeavierThanFiveKilogramsCompletesTrophyContract() {
        FishingProgress progress = FishingProgress.empty()
                .recordCatch(fish("reed_pike", 8.0), 5.25);

        assertTrue(FishermanQuest.HEAVY_TROPHY.isComplete(progress));
        assertEquals("5.25/5.00 кг", FishermanQuest.HEAVY_TROPHY.progressText(progress));
        assertEquals(20, FishermanQuest.HEAVY_TROPHY.emeraldReward());
    }

    @Test
    void trophyContractDoesNotCompleteBelowFiveKilograms() {
        FishingProgress progress = FishingProgress.empty()
                .recordCatch(fish("blue_ribbon", 6.0), 4.99);

        assertFalse(FishermanQuest.HEAVY_TROPHY.isComplete(progress));
    }
}
