package dev.tigykalash.castaway.fishing;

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
    void invalidFishProfileIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new FishProfile(
                "bad_id", "Bad Fish", "fish.castaway_fishing.bad_fish",
                FishRarity.COMMON, 2.0, 1.0, 4, 0.5
        ));
    }
}
