package dev.beb3ix.surpriseme.event;

import dev.beb3ix.surpriseme.event.events.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.List;

public final class EventManager {
    public static final int INTERVAL_TICKS = 20 * 60;
    private final List<SurpriseEvent> events = new ArrayList<>();
    private int ticksUntilEvent = INTERVAL_TICKS;

    public EventManager() {
        register(new RandomItemEvent());
        register(new RandomMobEvent());
        register(new RandomEffectEvent());
        register(new TimeChangeEvent());
        register(new RandomTeleportEvent());
        register(new UnexpectedDeathEvent());
    }

    public void register(SurpriseEvent event) {
        if (event.weight() <= 0) {
            throw new IllegalArgumentException("Event weight must be positive: " + event.id());
        }
        events.add(event);
    }

    public void onServerTick(MinecraftServer server) {
        if (--ticksUntilEvent > 0) return;
        ticksUntilEvent = INTERVAL_TICKS;
        triggerRandomEvent(server);
    }

    private void triggerRandomEvent(MinecraftServer server) {
        List<ServerPlayer> players = server.getPlayerList().getPlayers();
        if (players.isEmpty()) return;

        ServerPlayer target = players.get(server.overworld().random.nextInt(players.size()));
        SurpriseEvent event = choose(server.overworld().random);
        if (event == null) return;

        SurpriseMeModBridge.broadcast(server, "§d[Surprise Me!] §f" + event.displayName()
                + " §7— игрок: §e" + target.getName().getString());
        try {
            event.execute(server, target);
        } catch (RuntimeException exception) {
            SurpriseMeModBridge.logFailure(event.id(), exception);
        }
    }

    private SurpriseEvent choose(RandomSource random) {
        int totalWeight = events.stream().mapToInt(SurpriseEvent::weight).sum();
        if (totalWeight <= 0) return null;
        int roll = random.nextInt(totalWeight);
        for (SurpriseEvent event : events) {
            roll -= event.weight();
            if (roll < 0) return event;
        }
        return events.get(events.size() - 1);
    }
}
