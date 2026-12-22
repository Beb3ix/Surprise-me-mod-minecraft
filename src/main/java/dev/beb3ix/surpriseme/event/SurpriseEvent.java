package dev.beb3ix.surpriseme.event;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * A single weighted event available to the surprise wheel.
 * Implementations must make their changes on the logical server.
 */
public interface SurpriseEvent {
    String id();
    String displayName();
    int weight();

    void execute(MinecraftServer server, ServerPlayerEntity player);
}
