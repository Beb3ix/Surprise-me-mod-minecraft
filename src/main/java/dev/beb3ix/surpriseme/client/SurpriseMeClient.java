package dev.beb3ix.surpriseme.client;

import dev.beb3ix.surpriseme.network.WheelPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class SurpriseMeClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        WheelHud.register();
        ClientPlayNetworking.registerGlobalReceiver(WheelPayload.TYPE,
                (payload, context) -> WheelHud.start(payload.eventId(), payload.ticksUntilNextSpin()));
    }
}
