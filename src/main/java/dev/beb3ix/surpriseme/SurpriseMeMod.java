package dev.beb3ix.surpriseme;

import dev.beb3ix.surpriseme.event.EventManager;
import dev.beb3ix.surpriseme.network.SurpriseMeNetwork;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class SurpriseMeMod implements ModInitializer {
    public static final String MOD_ID = "surprise_me";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private final EventManager eventManager = new EventManager();

    @Override
    public void onInitialize() {
        SurpriseMeNetwork.register();
        ServerTickEvents.END_SERVER_TICK.register(eventManager::onServerTick);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                handler.player.sendSystemMessage(Component.literal(
                        "§d[Surprise Me!] §fРазработчик мода: §b@Beb3ix")));
        LOGGER.info("Surprise Me! initialised. Developer: @Beb3ix. Events are scheduled every 60 seconds.");
    }
}
