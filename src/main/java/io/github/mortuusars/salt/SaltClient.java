package io.github.mortuusars.salt;

import io.github.mortuusars.salt.event.ClientEvents;
import net.fabricmc.api.ClientModInitializer;

public class SaltClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientEvents.onClientSetup();
    }
}
