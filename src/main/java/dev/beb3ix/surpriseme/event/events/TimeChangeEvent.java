package dev.beb3ix.surpriseme.event.events;

import dev.beb3ix.surpriseme.event.SurpriseEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public final class TimeChangeEvent implements SurpriseEvent {
    @Override public String id() { return "time_change"; }
    @Override public String displayName() { return "Смена времени суток"; }
    @Override public int weight() { return 12; }

    @Override public void execute(MinecraftServer server, ServerPlayer player) {
        ServerLevel world = player.serverLevel();
        long dayTime = world.getLevelData().getDayTime();
        long current = dayTime % 24000L;
        long target = current < 12000L ? 18000L : 1000L;
        world.setDayTime(dayTime + (target - current + 24000L) % 24000L);
        player.sendSystemMessage(Component.literal("§6Сюрприз: §fвремя суток внезапно изменилось!"));
    }
}
