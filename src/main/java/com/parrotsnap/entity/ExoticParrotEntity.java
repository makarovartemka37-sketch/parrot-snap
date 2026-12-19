package com.parrotsnap.entity;

import com.parrotsnap.species.ParrotSpecies;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

public class ExoticParrotEntity extends Parrot {
    private static final EntityDataAccessor<String> DATA_SPECIES =
            SynchedEntityData.defineId(ExoticParrotEntity.class, EntityDataSerializers.STRING);

    public ExoticParrotEntity(EntityType<? extends Parrot> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_SPECIES, ParrotSpecies.HYACINTH_MACAW.getId());
    }

    public ParrotSpecies getSpecies() {
        ParrotSpecies species = ParrotSpecies.byId(this.entityData.get(DATA_SPECIES));
        return species.isVanilla() ? ParrotSpecies.HYACINTH_MACAW : species;
    }

    public void setSpecies(ParrotSpecies species) {
        if (species.isVanilla()) {
            species = ParrotSpecies.HYACINTH_MACAW;
        }
        this.entityData.set(DATA_SPECIES, species.getId());
    }

    @Override
    protected Component getTypeName() {
        return this.getSpecies().getDisplayName();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("ParrotSpecies", this.getSpecies().getId());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("ParrotSpecies")) {
            this.setSpecies(ParrotSpecies.byId(tag.getString("ParrotSpecies")));
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        // Kakapo is a heavy, mostly ground-dwelling nocturnal parrot: gently pull it down if it flies too high
        if (!this.level().isClientSide && this.getSpecies() == ParrotSpecies.KAKAPO) {
            if (!this.onGround() && this.getDeltaMovement().y > 0.08D) {
                this.setDeltaMovement(this.getDeltaMovement().x, 0.04D, this.getDeltaMovement().z);
            }
        }
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType reason, @Nullable SpawnGroupData spawnData,
                                        @Nullable CompoundTag dataTag) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);
        if (dataTag == null || !dataTag.contains("ParrotSpecies")) {
            ParrotSpecies chosen = ParrotSpecies.pickForBiome(level.getBiome(this.blockPosition()), level.getRandom());
            this.setSpecies(chosen);
        }
        return result;
    }

    public static boolean checkExoticParrotSpawnRules(EntityType<ExoticParrotEntity> type,
                                                      LevelAccessor level,
                                                      MobSpawnType spawnType,
                                                      BlockPos pos,
                                                      RandomSource random) {
        BlockState below = level.getBlockState(pos.below());
        boolean validGround = below.is(BlockTags.PARROTS_SPAWNABLE_ON)
                || below.is(BlockTags.SAND)
                || below.is(BlockTags.TERRACOTTA)
                || below.is(BlockTags.SNOW)
                || below.is(BlockTags.DIRT)
                || below.is(Blocks.MUD)
                || below.is(Blocks.MANGROVE_ROOTS)
                || below.is(Blocks.MOSS_BLOCK)
                || below.is(Blocks.STONE);

        // Allow slightly dimmer light so Dark Forest / Lush Caves species (Kakapo, Dracula, Sun Conure) can spawn
        boolean goodLight = level.getRawBrightness(pos, 0) > 6;
        return validGround && goodLight;
    }
}
