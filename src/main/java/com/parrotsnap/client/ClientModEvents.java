package com.parrotsnap.client;

import com.parrotsnap.ParrotSnapMod;
import com.parrotsnap.client.renderer.ExoticParrotRenderer;
import com.parrotsnap.registry.ModEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ParrotSnapMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.EXOTIC_PARROT.get(), ExoticParrotRenderer::new);
    }
}
