package com.example.adamantium.dragon;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class LegendaryDragonRenderer extends MobRenderer<LegendaryDragonEntity, LegendaryDragonModel> {
    private static final ResourceLocation[] TEXTURES = DragonMutationTextures.textures("legendary_dragon");

    public LegendaryDragonRenderer(EntityRendererManager manager) {
        super(manager, new LegendaryDragonModel(TEXTURES[DragonMutation.NONE]), 0.3F);
        addLayer(new DragonGlowLayer<>(this, "legendary_dragon"));
    }

    @Override
    public ResourceLocation getTextureLocation(LegendaryDragonEntity dragon) {
        return TEXTURES[DragonMutation.clamp(dragon.getMutation())];
    }

    @Override
    protected void scale(LegendaryDragonEntity dragon, MatrixStack matrixStack, float partialTickTime) {
        // getRenderScale already includes the legendary +10% size bonus.
        float factor = dragon.getRenderScale();
        matrixStack.scale(factor, factor, factor);
    }
}
