package dev.tigykalash.castaway.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.tigykalash.castaway.CastawayFishingMod;
import dev.tigykalash.castaway.network.FishingControlPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public final class CastawayFishingClient implements ClientModInitializer {
    private static final KeyMapping REEL_KEY = KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                    "key.castaway.reel",
                    InputConstants.Type.KEYSYM,
                    GLFW.GLFW_KEY_R,
                    KeyMapping.Category.MISC
            )
    );

    private static final KeyMapping SLACK_KEY = KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                    "key.castaway.slack",
                    InputConstants.Type.KEYSYM,
                    GLFW.GLFW_KEY_F,
                    KeyMapping.Category.MISC
            )
    );

    private static boolean lastReeling;
    private static boolean lastSlack;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean connected = client.player != null && client.getConnection() != null;
            boolean reeling = connected && REEL_KEY.isDown();
            boolean slack = connected && SLACK_KEY.isDown();

            if (connected && (reeling != lastReeling || slack != lastSlack)) {
                ClientPlayNetworking.send(new FishingControlPayload(reeling, slack));
            }

            lastReeling = reeling;
            lastSlack = slack;
        });

        CastawayFishingMod.LOGGER.info("Castaway Fishing client controls registered (R reel, F slack).");
    }
}
