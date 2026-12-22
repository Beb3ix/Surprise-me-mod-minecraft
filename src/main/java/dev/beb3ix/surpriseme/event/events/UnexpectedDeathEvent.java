package dev.beb3ix.surpriseme.event.events;

import dev.beb3ix.surpriseme.event.SurpriseEvent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

public final class UnexpectedDeathEvent implements SurpriseEvent {
    @Override public String id() { return "unexpected_death"; }
    @Override public String displayName() { return "Внезапная смерть"; }
    @Override public int weight() { return 1; }

    @Override
    public void execute(MinecraftServer server, ServerPlayerEntity player) {
        player.damage(player.getDamageSources().generic(), Float.MAX_VALUE);
        player.sendMessage(net.minecraft.text.Text.literal("§4Сюрприз: §cудача сегодня не на твоей стороне..."), false);
    }
}
