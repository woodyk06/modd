package com.example.adamantium.dragon;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class InfectedDragonRenderer extends MobRenderer<InfectedDragonEntity, InfectedDragonModel> {
    private static final ResourceLocation[] TEXTURES = DragonMutationTextures.textures("infected_dragon");

    public InfectedDragonRenderer(EntityRendererManager manager) {
        super(manager, new InfectedDragonModel(TEXTURES[DragonMutation.NONE]), 0.3F);
        addLayer(new DragonGlowLayer<>(this, "infected_dragon"));
    }

    @Override
    public ResourceLocation getTextureLocation(InfectedDragonEntity dragon) {
        return TEXTURES[DragonMutation.clamp(dragon.getMutation())];
    }

    @Override
    protected void scale(InfectedDragonEntity dragon, MatrixStack matrixStack, float partialTickTime) {
        // The model is authored at full block scale; Ice and Fire growth smoothly scales it by age.
        float factor = dragon.getRenderScale();
        matrixStack.scale(factor, factor, factor);
    }
}
