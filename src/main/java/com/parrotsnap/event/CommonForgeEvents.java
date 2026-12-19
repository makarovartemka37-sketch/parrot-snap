package com.parrotsnap.event;

import com.parrotsnap.ParrotSnapMod;
import com.parrotsnap.capability.ParrotDexProvider;
import com.parrotsnap.command.ParrotSnapCommand;
import com.parrotsnap.network.ModNetworking;
import com.parrotsnap.network.SyncEncyclopediaPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ParrotSnapMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class CommonForgeEvents {
    private static final ResourceLocation PARROT_DEX_ID =
            new ResourceLocation(ParrotSnapMod.MOD_ID, "parrot_dex");

    @SubscribeEvent
    public static void attachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            if (!event.getObject().getCapability(ParrotDexProvider.PARROT_DEX).isPresent()) {
                ParrotDexProvider provider = new ParrotDexProvider();
                event.addCapability(PARROT_DEX_ID, provider);
                event.addListener(provider::invalidate);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        event.getOriginal().reviveCaps();
        event.getOriginal().getCapability(ParrotDexProvider.PARROT_DEX).ifPresent(oldStore ->
                event.getEntity().getCapability(ParrotDexProvider.PARROT_DEX).ifPresent(newStore ->
                        newStore.copyFrom(oldStore)
                )
        );
        event.getOriginal().invalidateCaps();
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        syncPlayer(event.getEntity());
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        syncPlayer(event.getEntity());
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        syncPlayer(event.getEntity());
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        ParrotSnapCommand.register(event.getDispatcher());
    }

    private static void syncPlayer(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.getCapability(ParrotDexProvider.PARROT_DEX).ifPresent(dex ->
                    ModNetworking.sendToPlayer(serverPlayer, new SyncEncyclopediaPacket(dex.saveNBT()))
            );
        }
    }
}
