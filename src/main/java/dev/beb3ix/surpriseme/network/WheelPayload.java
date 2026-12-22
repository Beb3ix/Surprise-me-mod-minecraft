package dev.beb3ix.surpriseme.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record WheelPayload(String eventId, int ticksUntilNextSpin) implements CustomPacketPayload {
    public static final Type<WheelPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath("surprise_me", "event_wheel"));

    public static final StreamCodec<RegistryFriendlyByteBuf, WheelPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8,
                    WheelPayload::eventId,
                    ByteBufCodecs.VAR_INT,
                    WheelPayload::ticksUntilNextSpin,
                    WheelPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
