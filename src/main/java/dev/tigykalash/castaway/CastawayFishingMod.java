package dev.tigykalash.castaway;

import dev.tigykalash.castaway.command.CastawayCommands;
import dev.tigykalash.castaway.fishing.FishCatalog;
import dev.tigykalash.castaway.fishing.FishingService;
import dev.tigykalash.castaway.network.CastawayNetworking;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.ItemEvents;
import net.minecraft.network.chat.Component;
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

        // Let vanilla create and render its real bobber and fishing line.
        // Our server-side session supplies the fish, bite timing and reel physics.
        ItemEvents.USE.register((level, player, hand) -> {
            if (!player.getItemInHand(hand).is(Items.FISHING_ROD)) {
                return null;
            }

            if (level.isClientSide()) {
                if (player.fishing != null && player.fishing.isRemoved()) {
                    player.fishing = null;
                }

                // Existing visible bobber: let vanilla retrieve it on RMB.
                if (player.fishing != null) {
                    return null;
                }

                return FishingService.isAimingAtWater(player)
                        ? null
                        : InteractionResult.FAIL;
            }

            if (player instanceof ServerPlayer serverPlayer) {
                // If the bobber is still out, a second RMB reels it in and cancels this attempt.
                if (serverPlayer.fishing != null && !serverPlayer.fishing.isRemoved()) {
                    if (FishingService.hasActiveSession(serverPlayer)) {
                        String message = FishingService.cancelByRodUse(serverPlayer);
                        serverPlayer.sendSystemMessage(Component.literal(message));
                    }
                    return null;
                }

                // A missing bobber means the old attempt is stale; clear it before recasting.
                if (FishingService.hasActiveSession(serverPlayer)) {
                    FishingService.cancelByRodUse(serverPlayer);
                }

                if (!FishingService.isAimingAtWater(serverPlayer)) {
                    serverPlayer.sendSystemMessage(Component.literal(
                            "Чтобы рыбачить, наведи прицел на воду и нажми ПКМ."
                    ));
                    return InteractionResult.FAIL;
                }

                String message = FishingService.cast(serverPlayer);
                serverPlayer.sendSystemMessage(Component.literal(message));
            }

            // Null intentionally passes the use event to FishingRodItem.use().
            // Vanilla spawns the visible bobber and draws the fishing line for us.
            return null;
        });

        LOGGER.info("Castaway Fishing initialized: {} fish profiles loaded.", FishCatalog.size());
        LOGGER.info("Aim at water and right-click to cast; hold R to reel and F to ease the line.");
        LOGGER.info("Vanilla bobber/line rendering is enabled until custom visuals are approved.");
    }

    public static net.minecraft.resources.Identifier id(String path) {
        return net.minecraft.resources.Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
