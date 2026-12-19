package com.parrotsnap.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.parrotsnap.entity.ExoticParrotEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ParrotRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Parrot;

public class ExoticParrotRenderer extends ParrotRenderer {

    public ExoticParrotRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(Parrot entity) {
        if (entity instanceof ExoticParrotEntity exotic) {
            return exotic.getSpecies().getTexture();
        }
        return super.getTextureLocation(entity);
    }

    @Override
    protected void scale(Parrot entity, PoseStack poseStack, float partialTickTime) {
        if (entity instanceof ExoticParrotEntity exotic) {
            float s = exotic.getSpecies().getScale();
            poseStack.scale(s, s, s);
        }
    }
}
