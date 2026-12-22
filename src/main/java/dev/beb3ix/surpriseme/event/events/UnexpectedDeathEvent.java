package dev.beb3ix.surpriseme.event.events;

import dev.beb3ix.surpriseme.event.SurpriseEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public final class UnexpectedDeathEvent implements SurpriseEvent {
    @Override public String id() { return "unexpected_death"; }
    @Override public String displayName() { return "Внезапная смерть"; }
    @Override public int weight() { return 1; }

    @Override public void execute(MinecraftServer server, ServerPlayer player) {
        player.sendSystemMessage(Component.literal("§4Сюрприз: §cудача сегодня не на твоей стороне..."));
        player.kill(player.serverLevel());
    }
}
