package com.parrotsnap.registry;

import com.parrotsnap.ParrotSnapMod;
import com.parrotsnap.item.CameraItem;
import com.parrotsnap.item.EncyclopediaItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, ParrotSnapMod.MOD_ID);

    public static final RegistryObject<Item> CAMERA = ITEMS.register("camera",
            () -> new CameraItem(new Item.Properties().stacksTo(1), 22.0D, 0.55F, false));

    public static final RegistryObject<Item> TELEPHOTO_CAMERA = ITEMS.register("telephoto_camera",
            () -> new CameraItem(new Item.Properties().stacksTo(1), 44.0D, 0.30F, true));

    public static final RegistryObject<Item> ENCYCLOPEDIA = ITEMS.register("encyclopedia",
            () -> new EncyclopediaItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> EXOTIC_PARROT_SPAWN_EGG = ITEMS.register("exotic_parrot_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.EXOTIC_PARROT, 0x1E56D9, 0xF5C518, new Item.Properties()));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
