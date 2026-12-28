package dev.tigykalash.castaway;

import dev.tigykalash.castaway.command.CastawayCommands;
import dev.tigykalash.castaway.fishing.FishCatalog;
import dev.tigykalash.castaway.fishing.FishingService;
import dev.tigykalash.castaway.network.CastawayNetworking;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.ItemEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class CastawayFishingMod implements ModInitializer {
    public static final String MOD_ID = "castaway_fishing";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        FishCatalog.registerDefaults();
        CastawayCommands.register();
        CastawayNetworking.initialize();
        ServerTickEvents.END_SERVER_TICK.register(FishingService::tick);

        // Use the vanilla fishing-rod appearance until custom visual assets are approved.
        ItemEvents.USE.register((level, player, hand) -> {
            if (!player.getItemInHand(hand).is(Items.FISHING_ROD)) {
                return null;
            }

            if (level.isClientSide()) {
                return InteractionResult.SUCCESS;
            }

            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.sendSystemMessage(
                        net.minecraft.network.chat.Component.literal(FishingService.useRod(serverPlayer))
                );
            }

            return InteractionResult.SUCCESS;
        });

        LOGGER.info("Castaway Fishing initialized: {} fish profiles loaded.", FishCatalog.size());
        LOGGER.info("Right-click vanilla fishing rod to cast; hold R to reel and F to ease the line.");
        LOGGER.info("Visual models and textures are intentionally not bundled before owner approval.");
    }

    public static net.minecraft.resources.Identifier id(String path) {
        return net.minecraft.resources.Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
