package dev.tigykalash.castaway.fishing;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FishingSessionTest {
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
