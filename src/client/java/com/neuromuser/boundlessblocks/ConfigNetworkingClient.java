package com.neuromuser.boundlessblocks;

import com.neuromuser.boundlessblocks.config.ConfigManager;
import com.neuromuser.boundlessblocks.config.ConfigSyncPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class ConfigNetworkingClient {
    public static void init() {
        ClientPlayNetworking.registerGlobalReceiver(ConfigSyncPayload.ID, (payload, context) -> {
            String json = payload.json();

            context.client().execute(() -> {
                ConfigManager.receiveServerConfig(json);
                BoundlessBlocks.LOGGER.info("Received server config");
            });
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            ConfigManager.clearServerConfig();
            BoundlessBlocks.LOGGER.info("Disconnected from server, cleared server config");
        });
    }
}