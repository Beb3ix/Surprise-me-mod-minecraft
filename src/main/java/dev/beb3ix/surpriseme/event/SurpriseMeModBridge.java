package dev.beb3ix.surpriseme.event;

import dev.beb3ix.surpriseme.SurpriseMeMod;
import net.minecraft.server.MinecraftServer;
import net.minecraft.network.chat.Component;

final class SurpriseMeModBridge {
    private SurpriseMeModBridge() {}

    static void broadcast(MinecraftServer server, String message) {
        server.getPlayerList().broadcastSystemMessage(Component.literal(message), false);
    }

    static void logFailure(String eventId, RuntimeException exception) {
        SurpriseMeMod.LOGGER.error("Surprise event '{}' failed", eventId, exception);
    }
}
