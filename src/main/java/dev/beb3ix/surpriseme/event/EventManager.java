package dev.beb3ix.surpriseme.event;

import dev.beb3ix.surpriseme.event.events.RandomEffectEvent;
import dev.beb3ix.surpriseme.event.events.RandomItemEvent;
import dev.beb3ix.surpriseme.event.events.RandomMobEvent;
import dev.beb3ix.surpriseme.event.events.RandomTeleportEvent;
import dev.beb3ix.surpriseme.event.events.TimeChangeEvent;
import dev.beb3ix.surpriseme.event.events.UnexpectedDeathEvent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.random.RandomGenerator;

/**
 * Server-side event scheduler and weighted event registry.
 *
 * The configured weights total 96, so the picker normalises them:
 * the final probability is weight / sum(weights).
 */
public final class EventManager {
    public static final int INTERVAL_TICKS = 20 * 60;
    private final List<SurpriseEvent> events = new ArrayList<>();
    private int ticksUntilEvent = INTERVAL_TICKS;

    public EventManager() {
        register(new RandomItemEvent());       // 25 / 96
        register(new RandomMobEvent());        // 25 / 96
        register(new RandomEffectEvent());     // 25 / 96
        register(new TimeChangeEvent());       // 12 / 96
        register(new RandomTeleportEvent());   //  8 / 96
        register(new UnexpectedDeathEvent());  //  1 / 96
    }

    public void register(SurpriseEvent event) {
        if (event.weight() <= 0) {
            throw new IllegalArgumentException("Event weight must be positive: " + event.id());
        }
        events.add(event);
    }

    public void onServerTick(MinecraftServer server) {
        if (server.getTicks() < 1 || --ticksUntilEvent > 0) {
            return;
        }
        ticksUntilEvent = INTERVAL_TICKS;
        triggerRandomEvent(server);
    }

    private void triggerRandomEvent(MinecraftServer server) {
        List<ServerPlayerEntity> players = server.getPlayerManager().getPlayerList();
        if (players.isEmpty()) {
            return;
        }

        // Pick a player first. This makes the event manager naturally multiplayer-ready.
        ServerPlayerEntity target = players.get(server.getOverworld().random.nextInt(players.size()));
        SurpriseEvent event = choose(server.getOverworld().random);
        if (event == null) {
            return;
        }

        SurpriseMeModBridge.broadcast(server, "§d[Surprise Me!] §f" + event.displayName()
                + " §7— игрок: §e" + target.getName().getString());
        try {
            event.execute(server, target);
        } catch (RuntimeException exception) {
            SurpriseMeModBridge.logFailure(event.id(), exception);
        }
    }

    private SurpriseEvent choose(RandomGenerator random) {
        int totalWeight = events.stream().mapToInt(SurpriseEvent::weight).sum();
        if (totalWeight <= 0) return null;

        int roll = random.nextInt(totalWeight);
        for (SurpriseEvent event : events) {
            roll -= event.weight();
            if (roll < 0) return event;
        }
        return events.getLast();
    }
}
