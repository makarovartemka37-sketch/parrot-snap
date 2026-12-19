package com.parrotsnap.species;

import com.parrotsnap.ParrotSnapMod;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public enum ParrotSpecies {
    // --- Vanilla 5 variants (recognized when photographing vanilla Parrots) ---
    VANILLA_RED_BLUE("vanilla_red_blue", Rarity.COMMON, 1.0f, true, Parrot.Variant.RED_BLUE,
            new ResourceLocation("minecraft", "textures/entity/parrot/parrot_red_blue.png")),
    VANILLA_BLUE("vanilla_blue", Rarity.COMMON, 1.0f, true, Parrot.Variant.BLUE,
            new ResourceLocation("minecraft", "textures/entity/parrot/parrot_blue.png")),
    VANILLA_GREEN("vanilla_green", Rarity.COMMON, 1.0f, true, Parrot.Variant.GREEN,
            new ResourceLocation("minecraft", "textures/entity/parrot/parrot_green.png")),
    VANILLA_YELLOW_BLUE("vanilla_yellow_blue", Rarity.COMMON, 1.0f, true, Parrot.Variant.YELLOW_BLUE,
            new ResourceLocation("minecraft", "textures/entity/parrot/parrot_yellow_blue.png")),
    VANILLA_GRAY("vanilla_gray", Rarity.COMMON, 1.0f, true, Parrot.Variant.GRAY,
            new ResourceLocation("minecraft", "textures/entity/parrot/parrot_grey.png")),

    // --- 12 New Exotic Species (spawned via ExoticParrotEntity across biomes) ---
    HYACINTH_MACAW("hyacinth_macaw", Rarity.RARE, 1.25f, false, null,
            new ResourceLocation(ParrotSnapMod.MOD_ID, "textures/entity/parrot/hyacinth_macaw.png")),
    KEA("kea", Rarity.UNCOMMON, 1.08f, false, null,
            new ResourceLocation(ParrotSnapMod.MOD_ID, "textures/entity/parrot/kea.png")),
    KAKAPO("kakapo", Rarity.LEGENDARY, 1.30f, false, null,
            new ResourceLocation(ParrotSnapMod.MOD_ID, "textures/entity/parrot/kakapo.png")),
    BUDGERIGAR_GREEN("budgerigar_green", Rarity.COMMON, 0.78f, false, null,
            new ResourceLocation(ParrotSnapMod.MOD_ID, "textures/entity/parrot/budgerigar_green.png")),
    BUDGERIGAR_BLUE("budgerigar_blue", Rarity.COMMON, 0.78f, false, null,
            new ResourceLocation(ParrotSnapMod.MOD_ID, "textures/entity/parrot/budgerigar_blue.png")),
    SULPHUR_COCKATOO("sulphur_cockatoo", Rarity.UNCOMMON, 1.10f, false, null,
            new ResourceLocation(ParrotSnapMod.MOD_ID, "textures/entity/parrot/sulphur_cockatoo.png")),
    GALAH("galah", Rarity.UNCOMMON, 1.02f, false, null,
            new ResourceLocation(ParrotSnapMod.MOD_ID, "textures/entity/parrot/galah.png")),
    LOVEBIRD("lovebird", Rarity.UNCOMMON, 0.80f, false, null,
            new ResourceLocation(ParrotSnapMod.MOD_ID, "textures/entity/parrot/lovebird.png")),
    AFRICAN_GREY("african_grey", Rarity.RARE, 1.04f, false, null,
            new ResourceLocation(ParrotSnapMod.MOD_ID, "textures/entity/parrot/african_grey.png")),
    SUN_CONURE("sun_conure", Rarity.RARE, 0.94f, false, null,
            new ResourceLocation(ParrotSnapMod.MOD_ID, "textures/entity/parrot/sun_conure.png")),
    RAINBOW_LORIKEET("rainbow_lorikeet", Rarity.RARE, 0.96f, false, null,
            new ResourceLocation(ParrotSnapMod.MOD_ID, "textures/entity/parrot/rainbow_lorikeet.png")),
    DRACULA_PARROT("dracula_parrot", Rarity.LEGENDARY, 1.22f, false, null,
            new ResourceLocation(ParrotSnapMod.MOD_ID, "textures/entity/parrot/dracula_parrot.png"));

    public enum Rarity {
        COMMON("common", 0x55AA55),
        UNCOMMON("uncommon", 0x3A86FF),
        RARE("rare", 0x9B5DE5),
        LEGENDARY("legendary", 0xE69F00);

        private final String id;
        private final int color;

        Rarity(String id, int color) {
            this.id = id;
            this.color = color;
        }

        public int getColor() {
            return color;
        }

        public Component getDisplayName() {
            return Component.translatable("rarity.parrotsnap." + id);
        }
    }

    private final String id;
    private final Rarity rarity;
    private final float scale;
    private final boolean vanilla;
    @Nullable
    private final Parrot.Variant vanillaVariant;
    private final ResourceLocation texture;

    ParrotSpecies(String id, Rarity rarity, float scale, boolean vanilla,
                  @Nullable Parrot.Variant vanillaVariant, ResourceLocation texture) {
        this.id = id;
        this.rarity = rarity;
        this.scale = scale;
        this.vanilla = vanilla;
        this.vanillaVariant = vanillaVariant;
        this.texture = texture;
    }

    public String getId() {
        return id;
    }

    public Rarity getRarity() {
        return rarity;
    }

    public float getScale() {
        return scale;
    }

    public boolean isVanilla() {
        return vanilla;
    }

    @Nullable
    public Parrot.Variant getVanillaVariant() {
        return vanillaVariant;
    }

    public ResourceLocation getTexture() {
        return texture;
    }

    public Component getDisplayName() {
        return Component.translatable("species.parrotsnap." + id + ".name");
    }

    public Component getBiomeHint() {
        return Component.translatable("species.parrotsnap." + id + ".biome");
    }

    public Component getDescription() {
        return Component.translatable("species.parrotsnap." + id + ".desc");
    }

    public static ParrotSpecies byId(String id) {
        for (ParrotSpecies species : values()) {
            if (species.id.equals(id)) {
                return species;
            }
        }
        return HYACINTH_MACAW;
    }

    @Nullable
    public static ParrotSpecies findById(String id) {
        for (ParrotSpecies species : values()) {
            if (species.id.equals(id)) {
                return species;
            }
        }
        return null;
    }

    public static ParrotSpecies fromVanillaVariant(Parrot.Variant variant) {
        for (ParrotSpecies species : values()) {
            if (species.vanilla && species.vanillaVariant == variant) {
                return species;
            }
        }
        return VANILLA_RED_BLUE;
    }

    public static List<ParrotSpecies> exoticValues() {
        return Arrays.stream(values()).filter(s -> !s.vanilla).toList();
    }

    public static ParrotSpecies pickForBiome(Holder<Biome> biomeHolder, RandomSource random) {
        List<ParrotSpecies> pool = new ArrayList<>();

        if (biomeHolder.is(Biomes.BAMBOO_JUNGLE)) {
            addWeighted(pool, SULPHUR_COCKATOO, 6);
            addWeighted(pool, HYACINTH_MACAW, 2);
            addWeighted(pool, SUN_CONURE, 2);
        } else if (biomeHolder.is(Biomes.SPARSE_JUNGLE)) {
            addWeighted(pool, AFRICAN_GREY, 5);
            addWeighted(pool, SUN_CONURE, 4);
            addWeighted(pool, HYACINTH_MACAW, 2);
        } else if (biomeHolder.is(BiomeTags.IS_JUNGLE)) {
            addWeighted(pool, HYACINTH_MACAW, 4);
            addWeighted(pool, SUN_CONURE, 4);
            addWeighted(pool, AFRICAN_GREY, 3);
            addWeighted(pool, SULPHUR_COCKATOO, 3);
        } else if (biomeHolder.is(BiomeTags.IS_SAVANNA)) {
            addWeighted(pool, BUDGERIGAR_GREEN, 5);
            addWeighted(pool, BUDGERIGAR_BLUE, 5);
        } else if (biomeHolder.is(BiomeTags.IS_MOUNTAIN)) {
            addWeighted(pool, KEA, 8);
        } else if (biomeHolder.is(BiomeTags.IS_BADLANDS)) {
            addWeighted(pool, GALAH, 8);
        } else if (biomeHolder.is(BiomeTags.IS_BEACH)) {
            addWeighted(pool, RAINBOW_LORIKEET, 7);
        } else if (biomeHolder.is(Biomes.DARK_FOREST)) {
            addWeighted(pool, KAKAPO, 4);
            addWeighted(pool, DRACULA_PARROT, 3);
        } else if (biomeHolder.is(Biomes.OLD_GROWTH_PINE_TAIGA) || biomeHolder.is(Biomes.OLD_GROWTH_SPRUCE_TAIGA)) {
            addWeighted(pool, KAKAPO, 6);
        } else if (biomeHolder.is(Biomes.MANGROVE_SWAMP)) {
            addWeighted(pool, DRACULA_PARROT, 5);
            addWeighted(pool, RAINBOW_LORIKEET, 3);
        } else if (biomeHolder.is(Biomes.FLOWER_FOREST) || biomeHolder.is(Biomes.BIRCH_FOREST)) {
            addWeighted(pool, LOVEBIRD, 7);
            addWeighted(pool, RAINBOW_LORIKEET, 2);
        } else if (biomeHolder.is(Biomes.LUSH_CAVES)) {
            addWeighted(pool, SUN_CONURE, 6);
            addWeighted(pool, KAKAPO, 2);
        }

        if (pool.isEmpty()) {
            List<ParrotSpecies> exotics = exoticValues();
            return exotics.get(random.nextInt(exotics.size()));
        }

        return pool.get(random.nextInt(pool.size()));
    }

    private static void addWeighted(List<ParrotSpecies> pool, ParrotSpecies species, int weight) {
        for (int i = 0; i < weight; i++) {
            pool.add(species);
        }
    }

    public static ParrotSpecies identifyParrot(Parrot parrot) {
        if (parrot instanceof com.parrotsnap.entity.ExoticParrotEntity exotic) {
            return exotic.getSpecies();
        }
        return fromVanillaVariant(parrot.getVariant());
    }
}
