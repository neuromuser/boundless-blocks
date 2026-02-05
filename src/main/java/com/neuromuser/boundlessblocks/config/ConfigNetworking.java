package com.neuromuser.boundlessblocks.config;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public class ConfigNetworking {
    private static final Identifier SYNC_ID = new Identifier("boundless-blocks", "config");

    public static void sendToClient(ServerPlayerEntity player) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeString(ConfigManager.toJson());
        ServerPlayNetworking.send(player, SYNC_ID, buf);
    }

    public static Identifier getSyncId() {
        return SYNC_ID;
    }
}
