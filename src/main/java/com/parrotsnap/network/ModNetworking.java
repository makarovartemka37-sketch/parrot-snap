package com.parrotsnap.network;

import com.parrotsnap.ParrotSnapMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModNetworking {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel INSTANCE = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ParrotSnapMod.MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static int packetId = 0;

    public static void register() {
        INSTANCE.messageBuilder(SyncEncyclopediaPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SyncEncyclopediaPacket::encode)
                .decoder(SyncEncyclopediaPacket::decode)
                .consumerMainThread(SyncEncyclopediaPacket::handle)
                .add();

        INSTANCE.messageBuilder(PhotoFeedbackPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PhotoFeedbackPacket::encode)
                .decoder(PhotoFeedbackPacket::decode)
                .consumerMainThread(PhotoFeedbackPacket::handle)
                .add();
    }

    public static <MSG> void sendToPlayer(ServerPlayer player, MSG message) {
        INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), message);
    }
}
