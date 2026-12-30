package com.example.adamantium.infection;

import com.example.adamantium.AdamantiumMod;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.BipedRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.layers.BipedArmorLayer;
import net.minecraft.client.renderer.entity.model.SkeletonModel;
import net.minecraft.util.ResourceLocation;

public class InfectedSkeletonRenderer
        extends BipedRenderer<InfectedSkeletonEntity, SkeletonModel<InfectedSkeletonEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/infected_skeleton.png");

    public InfectedSkeletonRenderer(EntityRendererManager manager) {
        super(manager, new SkeletonModel<>(), 0.5F);
        this.addLayer(new BipedArmorLayer<>(this, new SkeletonModel<>(0.5F, true), new SkeletonModel<>(1.0F, true)));
        this.addLayer(new InfectedCrystalLayer<>(this, 0.40F, 0.95F));
    }

    @Override
    protected void scale(InfectedSkeletonEntity entity, MatrixStack stack, float partialTicks) {
        super.scale(entity, stack, partialTicks);
        stack.scale(1.06F, 1.06F, 1.06F);
    }

    @Override
    public ResourceLocation getTextureLocation(InfectedSkeletonEntity entity) {
        return TEXTURE;
    }
}
