package dev.tigykalash.castaway;

import dev.tigykalash.castaway.fishing.FishCatalog;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class CastawayFishingMod implements ModInitializer {
    public static final String MOD_ID = "castaway_fishing";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Initializing Castaway Fishing for Minecraft 26.3.");
        LOGGER.info("Fishing core ready. Registered fish profiles: {}", FishCatalog.size());
        LOGGER.info("No custom models or textures are bundled in this prototype.");
    }
}
