package com.parrotsnap.registry;

import com.parrotsnap.ParrotSnapMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ParrotSnapMod.MOD_ID);

    public static final RegistryObject<CreativeModeTab> PARROT_SNAP_TAB =
            CREATIVE_MODE_TABS.register("parrotsnap_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.parrotsnap"))
                    .icon(() -> new ItemStack(ModItems.CAMERA.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.CAMERA.get());
                        output.accept(ModItems.TELEPHOTO_CAMERA.get());
                        output.accept(ModItems.ENCYCLOPEDIA.get());
                        output.accept(ModItems.EXOTIC_PARROT_SPAWN_EGG.get());
                    })
                    .build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
