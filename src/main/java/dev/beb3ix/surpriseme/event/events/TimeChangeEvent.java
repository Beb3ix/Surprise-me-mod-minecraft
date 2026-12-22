package dev.beb3ix.surpriseme.event.events;

import dev.beb3ix.surpriseme.event.SurpriseEvent;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.clock.WorldClock;

public final class TimeChangeEvent implements SurpriseEvent {
    @Override public String id() { return "time_change"; }
    @Override public String displayName() { return "Смена времени суток"; }
    @Override public int weight() { return 12; }

    @Override public void execute(MinecraftServer server, ServerPlayer player) {
        ServerLevel world = player.level();
        world.dimensionType().defaultClock().ifPresent(clock -> {
            long time = server.clockManager().getTotalTicks(clock);
            long current = time % 24000L;
            long target = current < 12000L ? 18000L : 1000L;
            server.clockManager().setTotalTicks(clock, time + (target - current + 24000L) % 24000L);
        });
        player.sendSystemMessage(Component.literal("§6Сюрприз: §fвремя суток внезапно изменилось!"));
    }
}
