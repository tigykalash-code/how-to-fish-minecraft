package dev.tigykalash.castaway.fishing;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FishingSessionTest {
    @BeforeAll
    static void bootstrapMinecraftRegistries() {
        Bootstrap.bootStrap();
    }

    private FishProfile testFish(double pullStrength) {
        return new FishProfile(
                "test_fish",
                "Test Fish",
                "fish.castaway_fishing.test_fish",
                FishRarity.COMMON,
                FishHabitat.ANY,
                false,
                0.2,
                2.0,
                5,
                pullStrength
        );
    }

    @BeforeEach
    void registerTestCatalog() {
        FishCatalog.registerDefaults();
    }

    @Test
    void fishCanBeLandedWithSteadyReeling() {
        FishingSession session = new FishingSession(testFish(0.5));
        session.onBite();
        session.beginReeling();

        for (int tick = 0; tick < 100 && session.state() == FishingSession.State.REELING; tick++) {
            session.applyReelInput(0.7, 0.1);
        }

        assertEquals(FishingSession.State.LANDED, session.state());
    }

    @Test
    void excessiveTensionMakesTheFishEscape() {
        FishingSession session = new FishingSession(testFish(1.0));
        session.onBite();
        session.beginReeling();

        for (int tick = 0; tick < 100 && session.state() == FishingSession.State.REELING; tick++) {
            session.applyReelInput(1.0, 1.0);
        }

        assertEquals(FishingSession.State.ESCAPED, session.state());
    }

    @Test
    void invalidTransitionIsRejected() {
        FishingSession session = new FishingSession(testFish(0.5));
        assertThrows(IllegalStateException.class, session::beginReeling);
    }

    @Test
    void biteTimerTriggersExactlyOnce() {
        FishingSession session = new FishingSession(testFish(0.4), 2);
        assertTrue(!session.tickWaitingForBite());
        assertTrue(session.tickWaitingForBite());
        assertEquals(FishingSession.State.HOOKED, session.state());
        assertTrue(!session.tickWaitingForBite());
    }

    @Test
    void slackReducesLineTension() {
        FishingSession session = new FishingSession(testFish(0.4));
        session.onBite();
        session.beginReeling();
        session.applyReelInput(0.5, 0.4);
        double beforeSlack = session.lineTension();

        session.easeLine(50.0);

        assertTrue(session.lineTension() < beforeSlack);
    }

    @Test
    void catchWeightStaysWithinFishRange() {
        FishProfile fish = testFish(0.4);
        for (int attempt = 0; attempt < 50; attempt++) {
            double weight = new FishingSession(fish).catchWeightKg();
            assertTrue(weight >= fish.minWeightKg());
            assertTrue(weight <= fish.maxWeightKg());
        }
    }

    @Test
    void baitCatalogHasStableShopIdsAndPackPrices() {
        assertEquals(BaitKind.RIVER_SEEDS, BaitKind.find("river_seeds").orElseThrow());
        assertEquals(BaitKind.NIGHT_BERRIES, BaitKind.find("night_berries").orElseThrow());
        assertEquals(BaitKind.OCEAN_KELP, BaitKind.find("ocean_kelp").orElseThrow());
        assertEquals(8, BaitKind.RIVER_SEEDS.packSize());
        assertEquals(3, BaitKind.RIVER_SEEDS.packPrice());
        assertEquals(4, BaitKind.NIGHT_BERRIES.packSize());
        assertEquals(5, BaitKind.NIGHT_BERRIES.packPrice());
        assertTrue(BaitKind.find("not_a_bait").isEmpty());
    }

    @Test
    void formattedCatchNameCanBeReadForSale() {
        FishProfile fish = testFish(0.4);
        FishCatalog.register(fish);
        String itemName = FishCatalog.formatCatchName(fish, 1.25);
        FishCatalog.CaughtFish caughtFish = FishCatalog.parseCatchName(itemName).orElseThrow();

        assertEquals("test_fish", caughtFish.profile().id());
        assertEquals(1.25, caughtFish.weightKg(), 0.0001);
        assertEquals(6, caughtFish.sellPrice());
    }

    @Test
    void malformedCatchNamesCannotBeSold() {
        assertTrue(FishCatalog.parseCatchName("Test Fish — 999 kg").isEmpty());
        assertTrue(FishCatalog.parseCatchName("Test Fish — unknown kg").isEmpty());
    }

    @Test
    void riverAndOceanHabitatsOfferSeveralSpecies() {
        assertTrue(FishCatalog.availableFor(true, false, false, false).size() >= 5);
        assertTrue(FishCatalog.availableFor(false, true, false, false).size() >= 5);
        assertTrue(FishCatalog.availableFor(false, true, true, true).size() >= 10);
    }

    @Test
    void hotspotDetectionUsesBiomeAndWaterDepth() {
        assertEquals(FishingSpot.RIVER_SHALLOWS, FishingSpot.detect(true, false, false, 2));
        assertEquals(FishingSpot.RIVER_POOL, FishingSpot.detect(true, false, false, 6));
        assertEquals(FishingSpot.CORAL_SHELF, FishingSpot.detect(false, true, false, 4));
        assertEquals(FishingSpot.OPEN_OCEAN, FishingSpot.detect(false, true, false, 6));
        assertEquals(FishingSpot.DEEP_TRENCH, FishingSpot.detect(false, true, true, 3));
        assertEquals(FishingSpot.LAKE_EDGE, FishingSpot.detect(false, false, false, 1));
        assertEquals(FishingSpot.QUIET_POOL, FishingSpot.detect(false, false, false, 5));
    }

    @Test
    void hotspotFavorsItsSignatureSpeciesWithoutExcludingOtherFish() {
        FishProfile darter = FishCatalog.find("sunny_darter").orElseThrow();
        FishProfile pike = FishCatalog.find("reed_pike").orElseThrow();
        assertEquals(3, FishingSpot.RIVER_SHALLOWS.weightMultiplier(darter));
        assertEquals(1, FishingSpot.RIVER_SHALLOWS.weightMultiplier(pike));
    }

    @Test
    void invalidWaterDepthIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> FishingSpot.detect(false, true, false, -1));
    }

    @Test
    void rainAndThunderProduceDistinctFishingConditions() {
        FishingConditions clear = FishingConditions.from(false, false, 6_000);
        FishingConditions rain = FishingConditions.from(true, false, 6_000);
        FishingConditions thunder = FishingConditions.from(true, true, 6_000);

        assertEquals(FishingConditions.Weather.CLEAR, clear.weather());
        assertEquals(FishingConditions.Weather.RAIN, rain.weather());
        assertEquals(FishingConditions.Weather.THUNDER, thunder.weather());
        assertTrue(rain.biteDelayMultiplier() < clear.biteDelayMultiplier());
    }

    @Test
    void nightAndTwilightAreDetectedAtExpectedTimes() {
        assertEquals(FishingConditions.TimePeriod.DAY, FishingConditions.from(false, false, 6_000).timePeriod());
        assertEquals(FishingConditions.TimePeriod.TWILIGHT, FishingConditions.from(false, false, 12_500).timePeriod());
        assertEquals(FishingConditions.TimePeriod.NIGHT, FishingConditions.from(false, false, 20_000).timePeriod());
        assertEquals(FishingConditions.TimePeriod.TWILIGHT, FishingConditions.from(false, false, 23_500).timePeriod());
    }

    @Test
    void weatherAndTimeFavorSignatureFishWithoutRemovingOtherSpecies() {
        FishProfile roach = FishCatalog.find("silver_roach").orElseThrow();
        FishProfile tuna = FishCatalog.find("sunscale_tuna").orElseThrow();
        FishProfile moonfin = FishCatalog.find("moonfin").orElseThrow();
        FishingConditions rain = FishingConditions.from(true, false, 6_000);
        FishingConditions storm = FishingConditions.from(true, true, 6_000);
        FishingConditions night = FishingConditions.from(false, false, 20_000);

        assertEquals(2, rain.weightMultiplier(roach));
        assertEquals(1, rain.weightMultiplier(tuna));
        assertEquals(2, storm.weightMultiplier(tuna));
        assertEquals(2, night.weightMultiplier(moonfin));
    }

    @Test
    void invalidTimeOfDayIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> FishingConditions.from(false, false, 24_000));
    }

    @Test
    void nightOnlyFishAreNotAvailableDuringTheDay() {
        var daytime = FishCatalog.availableFor(false, true, true, false);
        assertTrue(daytime.stream().noneMatch(FishProfile::nightOnly));
    }

    @Test
    void fishSpeciesUseDifferentTemporaryVisualVariants() {
        assertEquals(
                FishCatalog.CatchVisual.COD,
                FishCatalog.catchVisualFor(FishCatalog.find("sunny_darter").orElseThrow())
        );
        assertEquals(
                FishCatalog.CatchVisual.SALMON,
                FishCatalog.catchVisualFor(FishCatalog.find("reed_pike").orElseThrow())
        );
        assertEquals(
                FishCatalog.CatchVisual.TROPICAL_FISH,
                FishCatalog.catchVisualFor(FishCatalog.find("coral_glider").orElseThrow())
        );
    }

    @Test
    void invalidFishProfileIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new FishProfile(
                "bad_id", "Bad Fish", "fish.castaway_fishing.bad_fish",
                FishRarity.COMMON, FishHabitat.ANY, false, 2.0, 1.0, 4, 0.5
        ));
    }
}
