package com.parrotsnap;

import com.mojang.logging.LogUtils;
import com.parrotsnap.network.ModNetworking;
import com.parrotsnap.registry.ModCreativeTabs;
import com.parrotsnap.registry.ModEntities;
import com.parrotsnap.registry.ModItems;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(ParrotSnapMod.MOD_ID)
public class ParrotSnapMod {
    public static final String MOD_ID = "parrotsnap";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ParrotSnapMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModItems.register(modEventBus);
        ModEntities.register(modEventBus);
        ModCreativeTabs.register(modEventBus);

        modEventBus.addListener(this::commonSetup);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(ModNetworking::register);
        LOGGER.info("Parrot Snap initialized with {} encyclopedia species!",
                com.parrotsnap.species.ParrotSpecies.values().length);
    }
}
