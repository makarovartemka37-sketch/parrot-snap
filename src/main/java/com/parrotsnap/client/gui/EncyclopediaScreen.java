package com.parrotsnap.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.parrotsnap.ParrotSnapMod;
import com.parrotsnap.capability.IParrotDex;
import com.parrotsnap.client.ClientParrotDexData;
import com.parrotsnap.entity.ExoticParrotEntity;
import com.parrotsnap.registry.ModEntities;
import com.parrotsnap.species.ParrotSpecies;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Parrot;
import org.joml.Quaternionf;

import java.util.ArrayList;
import java.util.List;

public class EncyclopediaScreen extends Screen {
    private static final ResourceLocation BOOK_BG =
            new ResourceLocation(ParrotSnapMod.MOD_ID, "textures/gui/encyclopedia_gui.png");

    private static final int BOOK_W = 256;
    private static final int BOOK_H = 180;

    private enum FilterMode { ALL, DISCOVERED, UNDISCOVERED }

    private FilterMode filterMode = FilterMode.ALL;
    private List<ParrotSpecies> filteredList = new ArrayList<>();
    private int currentIndex = 0;

    private ExoticParrotEntity previewExotic;
    private Parrot previewVanilla;
    private float spinAngle = 0f;

    public EncyclopediaScreen() {
        super(Component.translatable("gui.parrotsnap.encyclopedia.title"));
    }

    @Override
    protected void init() {
        super.init();
        rebuildList();

        int left = (this.width - BOOK_W) / 2;
        int top = (this.height - BOOK_H) / 2;

        this.addRenderableWidget(
                Button.builder(Component.literal("◀"), btn -> {
                    if (!filteredList.isEmpty()) {
                        currentIndex = (currentIndex - 1 + filteredList.size()) % filteredList.size();
                    }
                }).bounds(left + 16, top + BOOK_H - 26, 26, 18).build()
        );

        this.addRenderableWidget(
                Button.builder(Component.literal("▶"), btn -> {
                    if (!filteredList.isEmpty()) {
                        currentIndex = (currentIndex + 1) % filteredList.size();
                    }
                }).bounds(left + BOOK_W - 42, top + BOOK_H - 26, 26, 18).build()
        );

        this.addRenderableWidget(
                Button.builder(getFilterLabel(), btn -> {
                    filterMode = switch (filterMode) {
                        case ALL -> FilterMode.DISCOVERED;
                        case DISCOVERED -> FilterMode.UNDISCOVERED;
                        case UNDISCOVERED -> FilterMode.ALL;
                    };
                    currentIndex = 0;
                    rebuildList();
                    btn.setMessage(getFilterLabel());
                }).bounds(left + BOOK_W / 2 - 48, top + BOOK_H - 26, 96, 18).build()
        );

        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) {
            previewExotic = ModEntities.EXOTIC_PARROT.get().create(mc.level);
            previewVanilla = EntityType.PARROT.create(mc.level);
        }
    }

    private Component getFilterLabel() {
        return switch (filterMode) {
            case ALL -> Component.translatable("gui.parrotsnap.filter.all");
            case DISCOVERED -> Component.translatable("gui.parrotsnap.filter.discovered");
            case UNDISCOVERED -> Component.translatable("gui.parrotsnap.filter.undiscovered");
        };
    }

    private void rebuildList() {
        IParrotDex dex = ClientParrotDexData.get();
        filteredList = new ArrayList<>();
        for (ParrotSpecies s : ParrotSpecies.values()) {
            boolean found = dex.isDiscovered(s.getId());
            if (filterMode == FilterMode.ALL
                    || (filterMode == FilterMode.DISCOVERED && found)
                    || (filterMode == FilterMode.UNDISCOVERED && !found)) {
                filteredList.add(s);
            }
        }
        if (currentIndex >= filteredList.size()) {
            currentIndex = 0;
        }
    }

    @Override
    public void render(GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(gui);

        int left = (this.width - BOOK_W) / 2;
        int top = (this.height - BOOK_H) / 2;

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        gui.blit(BOOK_BG, left, top, 0, 0, BOOK_W, BOOK_H, 256, 256);

        IParrotDex dex = ClientParrotDexData.get();
        int totalSpecies = ParrotSpecies.values().length;
        int discoveredTotal = dex.getDiscoveredCount();

        Component progressComp = Component.translatable("gui.parrotsnap.progress", discoveredTotal, totalSpecies);
        gui.drawString(this.font, progressComp, left + 18, top + 12, 0xFF4A3520, false);

        int barX = left + 18;
        int barY = top + 23;
        int barW = 98;
        gui.fill(barX, barY, barX + barW, barY + 5, 0xFFC4B393);
        int fillW = totalSpecies > 0 ? (barW * discoveredTotal) / totalSpecies : 0;
        gui.fill(barX, barY, barX + fillW, barY + 5, 0xFF3E8E41);

        if (filteredList.isEmpty()) {
            gui.drawCenteredString(this.font,
                    Component.translatable("gui.parrotsnap.empty_filter"),
                    left + BOOK_W / 2, top + 82, 0xFF5A4530);
            super.render(gui, mouseX, mouseY, partialTick);
            return;
        }

        ParrotSpecies species = filteredList.get(currentIndex);
        boolean discovered = dex.isDiscovered(species.getId());
        IParrotDex.SpeciesRecord record = dex.getRecord(species.getId());

        String pageCounter = (currentIndex + 1) + " / " + filteredList.size();
        gui.drawString(this.font, pageCounter, left + BOOK_W - 18 - this.font.width(pageCounter), top + 12, 0xFF6B5338, false);

        // --- LEFT PAGE: Model viewport + Rarity ---
        int boxX = left + 18;
        int boxY = top + 34;
        int boxW = 98;
        int boxH = 88;
        gui.fill(boxX, boxY, boxX + boxW, boxY + boxH, discovered ? 0xFFEFE4C8 : 0xFF3B352D);
        gui.fill(boxX, boxY, boxX + boxW, boxY + 1, 0xFF8C7355);
        gui.fill(boxX, boxY + boxH - 1, boxX + boxW, boxY + boxH, 0xFF8C7355);
        gui.fill(boxX, boxY, boxX + 1, boxY + boxH, 0xFF8C7355);
        gui.fill(boxX + boxW - 1, boxY, boxX + boxW, boxY + boxH, 0xFF8C7355);

        if (discovered) {
            spinAngle = (spinAngle + partialTick * 1.4F) % 360F;
            LivingEntity entityToRender = preparePreviewEntity(species);
            if (entityToRender != null) {
                renderParrotInBook(gui, boxX + boxW / 2, boxY + boxH - 12, 46, spinAngle, entityToRender);
            }
        } else {
            gui.drawCenteredString(this.font, "?", boxX + boxW / 2, boxY + 34, 0xFF9E9180);
            gui.drawCenteredString(this.font,
                    Component.translatable("gui.parrotsnap.undiscovered_short"),
                    boxX + boxW / 2, boxY + 50, 0xFF8C8070);
        }

        Component rarityComp = species.getRarity().getDisplayName();
        gui.drawString(this.font, rarityComp, left + 18, top + 128, species.getRarity().getColor() | 0xFF000000, false);

        int bestStars = record != null ? record.bestStars() : 0;
        String starsStr = "★".repeat(bestStars) + "☆".repeat(3 - bestStars);
        gui.drawString(this.font, starsStr, left + 18, top + 140,
                bestStars > 0 ? 0xFFD48806 : 0xFF9A8B74, false);

        // --- RIGHT PAGE: Name, Biome, Description, Stats ---
        int rx = left + 138;
        int maxTextW = 100;

        Component titleComp = discovered
                ? species.getDisplayName()
                : Component.translatable("gui.parrotsnap.unknown_name");
        int y = top + 24;
        for (FormattedCharSequence line : this.font.split(titleComp, maxTextW)) {
            gui.drawString(this.font, line, rx, y, 0xFF2B1D0E, false);
            y += 10;
        }

        y += 4;
        gui.drawString(this.font, Component.translatable("gui.parrotsnap.habitat"), rx, y, 0xFF6B5338, false);
        y += 10;
        for (FormattedCharSequence line : this.font.split(species.getBiomeHint(), maxTextW)) {
            gui.drawString(this.font, line, rx, y, 0xFF2D6A4F, false);
            y += 9;
        }

        y += 6;
        Component descComp = discovered
                ? species.getDescription()
                : Component.translatable("gui.parrotsnap.locked_desc");
        for (FormattedCharSequence line : this.font.split(descComp, maxTextW)) {
            if (y > top + 126) break;
            gui.drawString(this.font, line, rx, y, 0xFF4A3B2C, false);
            y += 9;
        }

        if (record != null) {
            Component countComp = Component.translatable("gui.parrotsnap.photos_count", record.photoCount());
            gui.drawString(this.font, countComp, rx, top + 138, 0xFF5C4733, false);
        }

        super.render(gui, mouseX, mouseY, partialTick);
    }

    private LivingEntity preparePreviewEntity(ParrotSpecies species) {
        if (species.isVanilla()) {
            if (previewVanilla != null && species.getVanillaVariant() != null) {
                previewVanilla.setVariant(species.getVanillaVariant());
            }
            return previewVanilla;
        } else {
            if (previewExotic != null) {
                previewExotic.setSpecies(species);
            }
            return previewExotic;
        }
    }

    private void renderParrotInBook(GuiGraphics gui, int x, int y, int scale, float angleDeg, LivingEntity entity) {
        entity.yBodyRot = 0.0F;
        entity.setYRot(0.0F);
        entity.setXRot(0.0F);
        entity.yHeadRot = 0.0F;
        entity.yHeadRotO = 0.0F;

        Quaternionf pose = new Quaternionf()
                .rotateZ((float) Math.PI)
                .rotateX((float) Math.toRadians(12.0F))
                .rotateY((float) Math.toRadians(angleDeg));

        InventoryScreen.renderEntityInInventory(gui, x, y, scale, pose, null, entity);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
