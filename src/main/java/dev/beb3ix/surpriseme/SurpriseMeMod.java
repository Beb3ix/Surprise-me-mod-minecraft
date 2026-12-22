package dev.beb3ix.surpriseme;

import dev.beb3ix.surpriseme.event.EventManager;
import dev.beb3ix.surpriseme.network.SurpriseMeNetwork;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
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
        LOGGER.info("Surprise Me! initialised. Events are scheduled every 60 seconds.");
    }
}
