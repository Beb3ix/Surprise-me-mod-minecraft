package dev.beb3ix.surpriseme.event;

import dev.beb3ix.surpriseme.SurpriseMeMod;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Text;

final class SurpriseMeModBridge {
    private SurpriseMeModBridge() {}

    static void broadcast(MinecraftServer server, String message) {
        server.getPlayerManager().broadcast(Text.literal(message), false);
    }

    static void logFailure(String eventId, RuntimeException exception) {
        SurpriseMeMod.LOGGER.error("Surprise event '{}' failed", eventId, exception);
    }
}
