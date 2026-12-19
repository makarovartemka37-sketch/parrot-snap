package com.parrotsnap.capability;

import com.parrotsnap.species.ParrotSpecies;
import net.minecraft.nbt.CompoundTag;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class ParrotDexImpl implements IParrotDex {
    private final Map<String, SpeciesRecord> records = new LinkedHashMap<>();

    @Override
    public boolean recordPhoto(String speciesId, int stars, long worldDay) {
        int clampedStars = Math.max(1, Math.min(3, stars));
        SpeciesRecord existing = records.get(speciesId);
        if (existing == null) {
            records.put(speciesId, new SpeciesRecord(1, clampedStars, worldDay));
            return true;
        }
        int newBest = Math.max(existing.bestStars(), clampedStars);
        records.put(speciesId, new SpeciesRecord(existing.photoCount() + 1, newBest, existing.firstDay()));
        return false;
    }

    @Override
    public boolean isDiscovered(String speciesId) {
        return records.containsKey(speciesId);
    }

    @Override
    public SpeciesRecord getRecord(String speciesId) {
        return records.get(speciesId);
    }

    @Override
    public Map<String, SpeciesRecord> getAllRecords() {
        return Collections.unmodifiableMap(records);
    }

    @Override
    public int getDiscoveredCount() {
        return records.size();
    }

    @Override
    public void unlockAll(long worldDay) {
        for (ParrotSpecies species : ParrotSpecies.values()) {
            records.put(species.getId(), new SpeciesRecord(1, 3, worldDay));
        }
    }

    @Override
    public void reset() {
        records.clear();
    }

    @Override
    public void copyFrom(IParrotDex source) {
        this.records.clear();
        this.records.putAll(source.getAllRecords());
    }

    @Override
    public CompoundTag saveNBT() {
        CompoundTag root = new CompoundTag();
        CompoundTag entries = new CompoundTag();
        for (Map.Entry<String, SpeciesRecord> entry : records.entrySet()) {
            CompoundTag recTag = new CompoundTag();
            recTag.putInt("Count", entry.getValue().photoCount());
            recTag.putInt("BestStars", entry.getValue().bestStars());
            recTag.putLong("FirstDay", entry.getValue().firstDay());
            entries.put(entry.getKey(), recTag);
        }
        root.put("Entries", entries);
        return root;
    }

    @Override
    public void loadNBT(CompoundTag tag) {
        records.clear();
        if (tag.contains("Entries")) {
            CompoundTag entries = tag.getCompound("Entries");
            for (String key : entries.getAllKeys()) {
                CompoundTag recTag = entries.getCompound(key);
                int count = recTag.getInt("Count");
                int stars = recTag.getInt("BestStars");
                long day = recTag.getLong("FirstDay");
                records.put(key, new SpeciesRecord(Math.max(1, count), Math.max(1, Math.min(3, stars)), day));
            }
        }
    }
}
