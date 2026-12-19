package com.parrotsnap.capability;

import net.minecraft.nbt.CompoundTag;

import java.util.Map;

public interface IParrotDex {
    record SpeciesRecord(int photoCount, int bestStars, long firstDay) {}

    /**
     * Records a photo of a parrot species.
     * @return true if this was the very first discovery of the species.
     */
    boolean recordPhoto(String speciesId, int stars, long worldDay);

    boolean isDiscovered(String speciesId);

    SpeciesRecord getRecord(String speciesId);

    Map<String, SpeciesRecord> getAllRecords();

    int getDiscoveredCount();

    void unlockAll(long worldDay);

    void reset();

    void copyFrom(IParrotDex source);

    CompoundTag saveNBT();

    void loadNBT(CompoundTag tag);
}
