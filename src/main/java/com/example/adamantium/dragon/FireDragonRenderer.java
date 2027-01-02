package com.example.adamantium.dragon;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class FireDragonRenderer extends MobRenderer<FireDragonEntity, FireDragonModel> {
    private static final ResourceLocation[] TEXTURES = DragonMutationTextures.textures("fire_dragon");

    public FireDragonRenderer(EntityRendererManager manager) {
        super(manager, new FireDragonModel(TEXTURES[DragonMutation.NONE]), 0.3F);
        addLayer(new DragonGlowLayer<>(this, "fire_dragon"));
    }

    @Override
    public ResourceLocation getTextureLocation(FireDragonEntity dragon) {
        return TEXTURES[DragonMutation.clamp(dragon.getMutation())];
    }

    @Override
    protected void scale(FireDragonEntity dragon, MatrixStack matrixStack, float partialTickTime) {
        // The model is authored at full block scale; Ice and Fire growth smoothly scales it by age.
        float factor = dragon.getRenderScale();
        matrixStack.scale(factor, factor, factor);
    }
}
