package dev.tigykalash.castaway.fishing;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.clock.WorldClocks;

import java.util.Objects;
import java.util.Set;

/**
 * Weather and time modifiers for the water block a player is targeting.
 * Values are deliberately modest so conditions influence a fishing session
 * without making any valid species or weather state mandatory.
 */
public record FishingConditions(Weather weather, TimePeriod timePeriod) {
    private static final Set<String> RAIN_ACTIVE_FISH =
            Set.of("silver_roach", "cloud_minnow", "tide_runner");
    private static final Set<String> STORM_ACTIVE_FISH =
            Set.of("reed_pike", "sunscale_tuna", "stone_catfish");
    private static final Set<String> NIGHT_ACTIVE_FISH =
            Set.of("moonfin", "stone_catfish", "glassfin", "abyssal_lantern", "starry_eel");
    private static final Set<String> TWILIGHT_ACTIVE_FISH =
            Set.of("golden_koi", "blue_ribbon", "silver_roach");

    public enum Weather {
        CLEAR("ясно"),
        RAIN("дождь"),
        THUNDER("гроза");

        private final String displayName;
        Weather(String displayName) { this.displayName = displayName; }
        public String displayName() { return displayName; }
    }

    public enum TimePeriod {
        DAY("день"),
        NIGHT("ночь"),
        TWILIGHT("сумерки");

        private final String displayName;
        TimePeriod(String displayName) { this.displayName = displayName; }
        public String displayName() { return displayName; }
    }

    public FishingConditions {
        Objects.requireNonNull(weather, "weather");
        Objects.requireNonNull(timePeriod, "timePeriod");
    }

    public static FishingConditions detect(ServerPlayer player, BlockPos waterPos) {
        boolean raining = player.level().isRainingAt(waterPos);
        boolean thundering = player.level().isThundering();
        long worldClockTicks = player.level().clockManager().getInstance(
                player.level().registryAccess()
                        .lookupOrThrow(Registries.WORLD_CLOCK)
                        .getOrThrow(WorldClocks.OVERWORLD)
        ).totalTicks();
        return from(raining, thundering, Math.floorMod(worldClockTicks, 24_000L));
    }

    static FishingConditions from(boolean raining, boolean thundering, long timeOfDay) {
        if (timeOfDay < 0 || timeOfDay >= 24_000L) {
            throw new IllegalArgumentException("Time of day must be within 0..23999.");
        }

        Weather weather = thundering ? Weather.THUNDER : raining ? Weather.RAIN : Weather.CLEAR;
        boolean twilight = (timeOfDay >= 12_000L && timeOfDay < 14_000L)
                || timeOfDay >= 23_000L || timeOfDay < 1_000L;
        boolean night = timeOfDay >= 13_000L && timeOfDay <= 23_000L;
        TimePeriod period = twilight ? TimePeriod.TWILIGHT : night ? TimePeriod.NIGHT : TimePeriod.DAY;
        return new FishingConditions(weather, period);
    }

    public double biteDelayMultiplier() {
        double weatherFactor = switch (weather) {
            case CLEAR -> 1.0;
            case RAIN -> 0.88;
            case THUNDER -> 0.94;
        };
        double timeFactor = switch (timePeriod) {
            case DAY -> 1.0;
            case NIGHT -> 1.04;
            case TWILIGHT -> 0.94;
        };
        return weatherFactor * timeFactor;
    }

    public int weightMultiplier(FishProfile fish) {
        int multiplier = 1;
        if (weather == Weather.RAIN && RAIN_ACTIVE_FISH.contains(fish.id())) multiplier *= 2;
        if (weather == Weather.THUNDER && STORM_ACTIVE_FISH.contains(fish.id())) multiplier *= 2;
        if (timePeriod == TimePeriod.NIGHT && NIGHT_ACTIVE_FISH.contains(fish.id())) multiplier *= 2;
        if (timePeriod == TimePeriod.TWILIGHT && TWILIGHT_ACTIVE_FISH.contains(fish.id())) multiplier *= 2;
        return multiplier;
    }

    public String description() {
        String bite = biteDelayMultiplier() < 0.99 ? "клёв быстрее обычного"
                : biteDelayMultiplier() > 1.01 ? "клёв немного медленнее обычного"
                : "обычная активность клёва";
        return "Погода: " + weather.displayName() + ", время: " + timePeriod.displayName()
                + "; " + bite + ".";
    }
}
