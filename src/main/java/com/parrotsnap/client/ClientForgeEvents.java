package com.parrotsnap.client;

import com.parrotsnap.ParrotSnapMod;
import com.parrotsnap.item.CameraItem;
import com.parrotsnap.photo.PhotoEvaluator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ComputeFovModifierEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ParrotSnapMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientForgeEvents {

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            ClientParrotDexData.tickFlash();
        }
    }

    @SubscribeEvent
    public static void onComputeFov(ComputeFovModifierEvent event) {
        Player player = event.getPlayer();
        if (player.isUsingItem() && player.getUseItem().getItem() instanceof CameraItem camera) {
            event.setNewFovModifier(event.getFovModifier() * camera.getZoomFactor());
        }
    }

    @SubscribeEvent
    public static void onRenderOverlay(RenderGuiOverlayEvent.Post event) {
        if (event.getOverlay() != VanillaGuiOverlay.CROSSHAIR.type()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null) {
            return;
        }

        GuiGraphics gui = event.getGuiGraphics();
        int width = event.getWindow().getGuiScaledWidth();
        int height = event.getWindow().getGuiScaledHeight();

        // 1. Camera viewfinder HUD while aiming
        if (player.isUsingItem() && player.getUseItem().getItem() instanceof CameraItem camera) {
            renderViewfinder(gui, mc, player, camera, width, height);
        }

        // 2. Shutter flash fade-out
        int flash = ClientParrotDexData.getFlashTicks();
        if (flash > 0) {
            int alpha = Math.min(200, flash * 26);
            int color = (alpha << 24) | 0xFFFFFF;
            gui.fill(0, 0, width, height, color);
        }
    }

    private static void renderViewfinder(GuiGraphics gui, Minecraft mc, Player player,
                                         CameraItem camera, int w, int h) {
        // Subtle dark border vignette
        int borderColor = 0x77000000;
        int padX = Math.max(24, w / 8);
        int padY = Math.max(18, h / 8);
        gui.fill(0, 0, w, padY, borderColor);
        gui.fill(0, h - padY, w, h, borderColor);
        gui.fill(0, padY, padX, h - padY, borderColor);
        gui.fill(w - padX, padY, w, h - padY, borderColor);

        PhotoEvaluator.PhotoResult target = PhotoEvaluator.findParrotInFrame(player, camera.getMaxRange());
        boolean locked = target != null;
        int frameColor = locked ? 0xFF55FF55 : 0xCCFFFFFF;

        // Corner brackets
        int x1 = padX + 8;
        int y1 = padY + 8;
        int x2 = w - padX - 8;
        int y2 = h - padY - 8;
        int len = 18;
        int thick = 2;

        // Top-left
        gui.fill(x1, y1, x1 + len, y1 + thick, frameColor);
        gui.fill(x1, y1, x1 + thick, y1 + len, frameColor);
        // Top-right
        gui.fill(x2 - len, y1, x2, y1 + thick, frameColor);
        gui.fill(x2 - thick, y1, x2, y1 + len, frameColor);
        // Bottom-left
        gui.fill(x1, y2 - thick, x1 + len, y2, frameColor);
        gui.fill(x1, y2 - len, x1 + thick, y2, frameColor);
        // Bottom-right
        gui.fill(x2 - len, y2 - thick, x2, y2, frameColor);
        gui.fill(x2 - thick, y2 - len, x2, y2, frameColor);

        // Center focus reticle
        int cx = w / 2;
        int cy = h / 2;
        int r = 12;
        gui.fill(cx - r, cy - r, cx - r + 5, cy - r + 1, frameColor);
        gui.fill(cx - r, cy - r, cx - r + 1, cy - r + 5, frameColor);
        gui.fill(cx + r - 5, cy - r, cx + r, cy - r + 1, frameColor);
        gui.fill(cx + r - 1, cy - r, cx + r, cy - r + 5, frameColor);
        gui.fill(cx - r, cy + r - 1, cx - r + 5, cy + r, frameColor);
        gui.fill(cx - r, cy + r - 5, cx - r + 1, cy + r, frameColor);
        gui.fill(cx + r - 5, cy + r - 1, cx + r, cy + r, frameColor);
        gui.fill(cx + r - 1, cy + r - 5, cx + r, cy + r, frameColor);

        // HUD status labels
        String lensLabel = camera.isTelephoto() ? "TELEPHOTO x3.3" : "LENS x1.8";
        gui.drawString(mc.font, lensLabel, x1 + 6, y1 + 6, 0xFFE0E0E0, true);

        Component hint = Component.translatable("hud.parrotsnap.release_to_snap");
        gui.drawCenteredString(mc.font, hint, cx, y2 - 14, 0xFFDDDDDD);

        if (locked) {
            boolean discovered = ClientParrotDexData.get().isDiscovered(target.species().getId());
            Component lockText = discovered
                    ? Component.translatable("hud.parrotsnap.target_known", target.species().getDisplayName())
                    : Component.translatable("hud.parrotsnap.target_unknown");
            gui.drawCenteredString(mc.font, lockText, cx, y1 + 6, discovered ? 0xFF55FF55 : 0xFFFFDD44);
        }
    }
}
