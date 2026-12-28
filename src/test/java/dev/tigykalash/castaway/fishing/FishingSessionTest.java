package dev.tigykalash.castaway.fishing;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FishingSessionTest {
    private FishProfile testFish(double pullStrength) {
        return new FishProfile(
                "test_fish",
                "fish.castaway_fishing.test_fish",
                FishRarity.COMMON,
                0.2,
                2.0,
                5,
                pullStrength
        );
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
}
