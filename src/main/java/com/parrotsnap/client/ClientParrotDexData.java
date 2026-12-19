package com.parrotsnap.client;

import com.parrotsnap.capability.IParrotDex;
import com.parrotsnap.capability.ParrotDexImpl;
import net.minecraft.nbt.CompoundTag;

public class ClientParrotDexData {
    private static final ParrotDexImpl CLIENT_DEX = new ParrotDexImpl();
    private static int flashTicks = 0;

    public static void updateFromNBT(CompoundTag tag) {
        CLIENT_DEX.loadNBT(tag);
    }

    public static IParrotDex get() {
        return CLIENT_DEX;
    }

    public static void triggerCameraFlash() {
        flashTicks = 8;
    }

    public static void tickFlash() {
        if (flashTicks > 0) {
            flashTicks--;
        }
    }

    public static int getFlashTicks() {
        return flashTicks;
    }
}
