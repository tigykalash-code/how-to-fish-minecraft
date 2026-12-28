package dev.tigykalash.castaway.network;

import dev.tigykalash.castaway.CastawayFishingMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client-to-server fishing input. Values are only hints; the server validates
 * the held item and calculates all fishing outcomes itself.
 */
public record FishingControlPayload(boolean reeling, boolean slack) implements CustomPacketPayload {
    public static final Type<FishingControlPayload> TYPE = new Type<>(
            CastawayFishingMod.id("fishing_control")
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, FishingControlPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.BOOL,
                    FishingControlPayload::reeling,
                    ByteBufCodecs.BOOL,
                    FishingControlPayload::slack,
                    FishingControlPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
