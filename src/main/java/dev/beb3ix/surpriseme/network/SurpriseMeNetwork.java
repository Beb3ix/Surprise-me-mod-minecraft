package dev.beb3ix.surpriseme.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

public final class SurpriseMeNetwork {
    private SurpriseMeNetwork() {}

    public static void register() {
        PayloadTypeRegistry.clientboundPlay().register(WheelPayload.TYPE, WheelPayload.STREAM_CODEC);
    }

    public static void showWheel(ServerPlayer player, String eventId, int ticksUntilNextSpin) {
        if (ServerPlayNetworking.canSend(player, WheelPayload.TYPE)) {
            ServerPlayNetworking.send(player, new WheelPayload(eventId, ticksUntilNextSpin));
        }
    }
}
