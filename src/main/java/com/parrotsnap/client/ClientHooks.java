package com.parrotsnap.client;

import com.parrotsnap.client.gui.EncyclopediaScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;

public class ClientHooks {
    public static void openEncyclopediaScreen() {
        Minecraft.getInstance().setScreen(new EncyclopediaScreen());
    }

    public static void handleSyncEncyclopedia(CompoundTag data) {
        ClientParrotDexData.updateFromNBT(data);
    }

    public static void handlePhotoFlash() {
        ClientParrotDexData.triggerCameraFlash();
    }
}
