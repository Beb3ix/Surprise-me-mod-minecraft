package dev.beb3ix.surpriseme.event.events;

import dev.beb3ix.surpriseme.event.SurpriseEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

public final class TimeChangeEvent implements SurpriseEvent {
    @Override public String id() { return "time_change"; }
    @Override public String displayName() { return "Смена времени суток"; }
    @Override public int weight() { return 12; }

    @Override public void execute(MinecraftServer server, ServerPlayer player) {
        Level world = player.level();
        long current = world.getDayTime() % 24000L;
        long target = current < 12000L ? 18000L : 1000L;
        world.setDayTime(world.getDayTime() + (target - current + 24000L) % 24000L);
        player.sendSystemMessage(Component.literal("§6Сюрприз: §fвремя суток внезапно изменилось!"));
    }
}
