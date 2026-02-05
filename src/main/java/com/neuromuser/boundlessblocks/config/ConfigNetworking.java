package com.neuromuser.boundlessblocks.config;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public class ConfigNetworking {
    private static final Identifier SYNC_ID = Identifier.of("boundless-blocks", "config");

    public static void sendToClient(ServerPlayerEntity player) {
        ConfigSyncPayload payload = new ConfigSyncPayload(ConfigManager.toJson());
        ServerPlayNetworking.send(player, payload);
    }

    public static Identifier getSyncId() {
        return SYNC_ID;
    }
}