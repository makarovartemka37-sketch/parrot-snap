package com.parrotsnap.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.parrotsnap.entity.ExoticParrotEntity;
import net.minecraft.client.model.ParrotModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class ExoticParrotRenderer extends MobRenderer<ExoticParrotEntity, ParrotModel> {

    public ExoticParrotRenderer(EntityRendererProvider.Context context) {
        super(context, new ParrotModel(context.bakeLayer(ModelLayers.PARROT)), 0.3F);
    }

    @Override
    public ResourceLocation getTextureLocation(ExoticParrotEntity entity) {
        return entity.getSpecies().getTexture();
    }

    @Override
    protected float getBob(ExoticParrotEntity livingBase, float partialTicks) {
        float f = Mth.lerp(partialTicks, livingBase.oFlap, livingBase.flap);
        float f1 = Mth.lerp(partialTicks, livingBase.oFlapSpeed, livingBase.flapSpeed);
        return (Mth.sin(f) + 1.0F) * f1;
    }

    @Override
    protected void scale(ExoticParrotEntity entity, PoseStack poseStack, float partialTickTime) {
        float s = entity.getSpecies().getScale();
        poseStack.scale(s, s, s);
    }
}
