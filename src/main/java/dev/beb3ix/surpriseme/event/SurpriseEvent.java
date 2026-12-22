package dev.beb3ix.surpriseme.event;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public interface SurpriseEvent {
    String id();
    String displayName();
    int weight();
    void execute(MinecraftServer server, ServerPlayer player);
}
