package dev.tigykalash.castaway;

import dev.tigykalash.castaway.command.CastawayCommands;
import dev.tigykalash.castaway.fishing.FishCatalog;
import dev.tigykalash.castaway.fishing.FishingService;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class CastawayFishingMod implements ModInitializer {
    public static final String MOD_ID = "castaway_fishing";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        FishCatalog.registerDefaults();
        CastawayCommands.register();
        ServerTickEvents.END_SERVER_TICK.register(FishingService::tick);

        LOGGER.info("Castaway Fishing initialized: {} fish profiles loaded.", FishCatalog.size());
        LOGGER.info("Server-authoritative fishing gameplay is enabled.");
        LOGGER.info("Visual models and textures are intentionally not bundled yet.");
    }
}
