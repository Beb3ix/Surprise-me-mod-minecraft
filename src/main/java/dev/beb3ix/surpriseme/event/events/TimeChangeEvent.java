package dev.beb3ix.surpriseme.event.events;

import dev.beb3ix.surpriseme.event.SurpriseEvent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

public final class TimeChangeEvent implements SurpriseEvent {
    @Override public String id() { return "time_change"; }
    @Override public String displayName() { return "Смена времени суток"; }
    @Override public int weight() { return 12; }

    @Override
    public void execute(MinecraftServer server, ServerPlayerEntity player) {
        var world = player.getServerWorld();
        long current = world.getTimeOfDay() % 24000L;
        long target = current < 12000L ? 18000L : 1000L;
        world.setTimeOfDay(world.getTimeOfDay() + (target - current + 24000L) % 24000L);
        player.sendMessage(net.minecraft.text.Text.literal("§6Сюрприз: §fвремя суток внезапно изменилось!"), false);
    }
}
