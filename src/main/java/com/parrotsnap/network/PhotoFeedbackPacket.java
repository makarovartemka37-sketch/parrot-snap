package com.parrotsnap.network;

import com.parrotsnap.client.ClientHooks;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class PhotoFeedbackPacket {
    public PhotoFeedbackPacket() {}

    public static void encode(PhotoFeedbackPacket msg, FriendlyByteBuf buf) {
    }

    public static PhotoFeedbackPacket decode(FriendlyByteBuf buf) {
        return new PhotoFeedbackPacket();
    }

    public static void handle(PhotoFeedbackPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> ClientHooks::handlePhotoFlash)
        );
        ctx.get().setPacketHandled(true);
    }
}
