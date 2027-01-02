package com.example.adamantium.dragon;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class PoisonDragonRenderer extends MobRenderer<PoisonDragonEntity, PoisonDragonModel> {
    private static final ResourceLocation[] TEXTURES = DragonMutationTextures.textures("poison_dragon");

    public PoisonDragonRenderer(EntityRendererManager manager) {
        super(manager, new PoisonDragonModel(TEXTURES[DragonMutation.NONE]), 0.3F);
        addLayer(new DragonGlowLayer<>(this, "poison_dragon"));
    }

    @Override
    public ResourceLocation getTextureLocation(PoisonDragonEntity dragon) {
        return TEXTURES[DragonMutation.clamp(dragon.getMutation())];
    }

    @Override
    protected void scale(PoisonDragonEntity dragon, MatrixStack matrixStack, float partialTickTime) {
        // The model is authored at full block scale; Ice and Fire growth smoothly scales it by age.
        float factor = dragon.getRenderScale();
        matrixStack.scale(factor, factor, factor);
    }
}
