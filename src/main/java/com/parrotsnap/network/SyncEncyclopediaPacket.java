package com.parrotsnap.network;

import com.parrotsnap.client.ClientHooks;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SyncEncyclopediaPacket {
    private final CompoundTag data;

    public SyncEncyclopediaPacket(CompoundTag data) {
        this.data = data;
    }

    public static void encode(SyncEncyclopediaPacket msg, FriendlyByteBuf buf) {
        buf.writeNbt(msg.data);
    }

    public static SyncEncyclopediaPacket decode(FriendlyByteBuf buf) {
        CompoundTag nbt = buf.readNbt();
        return new SyncEncyclopediaPacket(nbt != null ? nbt : new CompoundTag());
    }

    public static void handle(SyncEncyclopediaPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.handleSyncEncyclopedia(msg.data))
        );
        ctx.get().setPacketHandled(true);
    }
}
