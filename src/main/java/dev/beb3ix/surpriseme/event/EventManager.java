package dev.beb3ix.surpriseme.event;

import dev.beb3ix.surpriseme.event.events.*;
import dev.beb3ix.surpriseme.network.SurpriseMeNetwork;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class EventManager {
    public static final int INTERVAL_TICKS = 20 * 60;
    private static final int WHEEL_ANIMATION_TICKS = 80;

    private final List<SurpriseEvent> events = new ArrayList<>();
    private final List<PendingEvent> pendingEvents = new ArrayList<>();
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
        if (event.weight() <= 0) throw new IllegalArgumentException("Event weight must be positive: " + event.id());
        events.add(event);
    }

    public void onServerTick(MinecraftServer server) {
        tickPendingEvents(server);

        if (--ticksUntilEvent > 0) return;
        ticksUntilEvent = INTERVAL_TICKS;

        List<ServerPlayer> players = server.getPlayerList().getPlayers();
        if (players.isEmpty()) return;

        RandomSource random = server.overworld().getRandom();
        ServerPlayer target = players.get(random.nextInt(players.size()));
        SurpriseEvent event = choose(random);
        if (event == null) return;

        SurpriseMeNetwork.showWheel(target, event.id());
        SurpriseMeModBridge.broadcast(server, "§d[Surprise Me!] §fКолесо запущено §7— игрок: §e"
                + target.getName().getString());

        // The server has already selected the result. The event itself is
        // delayed so the targeted player can watch the wheel finish spinning.
        pendingEvents.add(new PendingEvent(target, event, WHEEL_ANIMATION_TICKS));
    }

    private void tickPendingEvents(MinecraftServer server) {
        Iterator<PendingEvent> iterator = pendingEvents.iterator();
        while (iterator.hasNext()) {
            PendingEvent pending = iterator.next();
            if (--pending.ticksRemaining > 0) continue;

            iterator.remove();
            ServerPlayer onlinePlayer = server.getPlayerList().getPlayer(pending.player.getUUID());
            if (onlinePlayer == null) continue;

            SurpriseMeModBridge.broadcast(server, "§d[Surprise Me!] §f" + pending.event.displayName()
                    + " §7— игрок: §e" + onlinePlayer.getName().getString());
            try {
                pending.event.execute(server, onlinePlayer);
            } catch (RuntimeException exception) {
                SurpriseMeModBridge.logFailure(pending.event.id(), exception);
            }
        }
    }

    private SurpriseEvent choose(RandomSource random) {
        int total = events.stream().mapToInt(SurpriseEvent::weight).sum();
        if (total <= 0) return null;
        int roll = random.nextInt(total);
        for (SurpriseEvent event : events) {
            roll -= event.weight();
            if (roll < 0) return event;
        }
        return events.get(events.size() - 1);
    }

    private static final class PendingEvent {
        private final ServerPlayer player;
        private final SurpriseEvent event;
        private int ticksRemaining;

        private PendingEvent(ServerPlayer player, SurpriseEvent event, int ticksRemaining) {
            this.player = player;
            this.event = event;
            this.ticksRemaining = ticksRemaining;
        }
    }
}
