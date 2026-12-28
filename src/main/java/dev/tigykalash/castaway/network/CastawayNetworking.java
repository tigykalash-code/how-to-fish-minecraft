package dev.tigykalash.castaway.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public final class CastawayNetworking {
    private CastawayNetworking() {
    }

    public static void initialize() {
        PayloadTypeRegistry.serverboundPlay().register(
                FishingControlPayload.TYPE,
                FishingControlPayload.CODEC
        );

        ServerPlayNetworking.registerGlobalReceiver(
                FishingControlPayload.TYPE,
                (payload, context) -> dev.tigykalash.castaway.fishing.FishingService.updateControls(
                        context.player(),
                        payload.reeling(),
                        payload.slack()
                )
        );
    }
}
