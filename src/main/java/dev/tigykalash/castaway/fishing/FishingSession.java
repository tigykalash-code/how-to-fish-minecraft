package dev.tigykalash.castaway.fishing;

import java.util.Objects;

/**
 * Server-independent fishing state machine.
 *
 * <p>The Minecraft server will own the live session and send snapshots to
 * connected clients. Keeping this logic free of client classes makes it
 * straightforward to test and safe to reuse in multiplayer sessions.</p>
 */
public final class FishingSession {
    public enum State {
        WAITING_FOR_BITE,
        HOOKED,
        REELING,
        LANDED,
        ESCAPED
    }

    private final FishProfile fish;
    private State state = State.WAITING_FOR_BITE;
    private double lineTension;
    private double fishStamina = 100.0;

    public FishingSession(FishProfile fish) {
        this.fish = Objects.requireNonNull(fish, "fish");
    }

    public void onBite() {
        requireState(State.WAITING_FOR_BITE);
        state = State.HOOKED;
    }

    public void beginReeling() {
        requireState(State.HOOKED);
        state = State.REELING;
    }

    /**
     * Applies one server tick of reeling input.
     *
     * @param reelingPower player input in the range 0..1
     * @param fishResistance current resistance in the range 0..1
     * @return the updated session state
     */
    public State applyReelInput(double reelingPower, double fishResistance) {
        requireState(State.REELING);
        requireUnitInterval(reelingPower, "reelingPower");
        requireUnitInterval(fishResistance, "fishResistance");

        double effectiveResistance = clamp(fishResistance * fish.pullStrength(), 0.0, 1.0);
        double tensionChange = (
                reelingPower * (0.55 + effectiveResistance)
                        - (1.0 - reelingPower) * 0.25
        ) * 4.0;

        lineTension = clamp(lineTension + tensionChange, 0.0, 100.0);

        double staminaLoss = Math.max(0.0, reelingPower - effectiveResistance * 0.6) * 3.2;
        fishStamina = clamp(fishStamina - staminaLoss, 0.0, 100.0);

        if (lineTension >= 100.0) {
            state = State.ESCAPED;
        } else if (fishStamina <= 0.0) {
            state = State.LANDED;
        }

        return state;
    }

    public FishProfile fish() {
        return fish;
    }

    public State state() {
        return state;
    }

    public double lineTension() {
        return lineTension;
    }

    public double fishStamina() {
        return fishStamina;
    }

    private void requireState(State expected) {
        if (state != expected) {
            throw new IllegalStateException(
                    "Expected fishing state " + expected + " but was " + state + "."
            );
        }
    }

    private static void requireUnitInterval(double value, String name) {
        if (!Double.isFinite(value) || value < 0.0 || value > 1.0) {
            throw new IllegalArgumentException(name + " must be between 0 and 1.");
        }
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
