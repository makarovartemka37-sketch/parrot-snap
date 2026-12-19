package com.parrotsnap.registry;

import com.parrotsnap.ParrotSnapMod;
import com.parrotsnap.entity.ExoticParrotEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ParrotSnapMod.MOD_ID);

    public static final RegistryObject<EntityType<ExoticParrotEntity>> EXOTIC_PARROT =
            ENTITY_TYPES.register("exotic_parrot",
                    () -> EntityType.Builder.of(ExoticParrotEntity::new, MobCategory.CREATURE)
                            .sized(0.5F, 0.9F)
                            .clientTrackingRange(8)
                            .build(new ResourceLocation(ParrotSnapMod.MOD_ID, "exotic_parrot").toString()));

    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }
}
