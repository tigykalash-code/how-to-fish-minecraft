package dev.tigykalash.castaway.fishing;

import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Server-owned fishing state machine.
 *
 * <p>Clients never decide whether a catch succeeds. The logical server owns
 * the bite timer, line tension, fish stamina and final catch result.</p>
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
    private final double catchWeightKg;
    private State state = State.WAITING_FOR_BITE;
    private double lineTension;
    private double fishStamina = 100.0;
    private final int initialBiteDelayTicks;
    private int biteTicksRemaining;

    public FishingSession(FishProfile fish) {
        this(fish, -1);
    }

    /**
     * @param biteDelayTicks number of server ticks until a bite; negative disables the timer
     */
    public FishingSession(FishProfile fish, int biteDelayTicks) {
        this.fish = Objects.requireNonNull(fish, "fish");
        if (biteDelayTicks < -1) {
            throw new IllegalArgumentException("biteDelayTicks must be -1 or greater.");
        }
        this.initialBiteDelayTicks = biteDelayTicks;
        this.biteTicksRemaining = biteDelayTicks;
        this.catchWeightKg = fish.minWeightKg() == fish.maxWeightKg()
                ? fish.minWeightKg()
                : ThreadLocalRandom.current().nextDouble(fish.minWeightKg(), fish.maxWeightKg());
    }

    public void onBite() {
        requireState(State.WAITING_FOR_BITE);
        state = State.HOOKED;
        biteTicksRemaining = 0;
    }

    public boolean tickWaitingForBite() {
        if (state != State.WAITING_FOR_BITE || biteTicksRemaining < 0) {
            return false;
        }

        if (biteTicksRemaining > 0) {
            biteTicksRemaining--;
        }

        if (biteTicksRemaining == 0) {
            onBite();
            return true;
        }

        return false;
    }

    public void beginReeling() {
        requireState(State.HOOKED);
        state = State.REELING;
    }

    public State applyReelInput(double reelingPower, double fishResistance) {
        return applyReelInput(reelingPower, fishResistance, 1.0);
    }

    /**
     * @param lineStrengthMultiplier lower values reduce tension gained from fish surges
     */
    public State applyReelInput(double reelingPower, double fishResistance, double lineStrengthMultiplier) {
        requireState(State.REELING);
        requireUnitInterval(reelingPower, "reelingPower");
        requireUnitInterval(fishResistance, "fishResistance");
        requireUnitInterval(lineStrengthMultiplier, "lineStrengthMultiplier");

        double effectiveResistance = clamp(fishResistance * fish.pullStrength(), 0.0, 1.0);
        double tensionChange = (
                reelingPower * (0.55 + effectiveResistance)
                        - (1.0 - reelingPower) * 0.25
        ) * 4.0 * lineStrengthMultiplier;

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

    public void easeLine(double amount) {
        requireState(State.REELING);
        if (!Double.isFinite(amount) || amount < 0.0) {
            throw new IllegalArgumentException("Slack amount must be a finite non-negative value.");
        }

        lineTension = clamp(lineTension - amount, 0.0, 100.0);
        fishStamina = clamp(fishStamina + 1.5, 0.0, 100.0);
    }

    public FishProfile fish() {
        return fish;
    }

    public double catchWeightKg() {
        return catchWeightKg;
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

    public int biteTicksRemaining() {
        return biteTicksRemaining;
    }

    public int initialBiteDelayTicks() {
        return initialBiteDelayTicks;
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
