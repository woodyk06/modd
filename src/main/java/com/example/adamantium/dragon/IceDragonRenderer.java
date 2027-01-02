package com.example.adamantium.dragon;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class IceDragonRenderer extends MobRenderer<IceDragonEntity, IceDragonModel> {
    private static final ResourceLocation[] TEXTURES = DragonMutationTextures.textures("ice_dragon");

    public IceDragonRenderer(EntityRendererManager manager) {
        super(manager, new IceDragonModel(TEXTURES[DragonMutation.NONE]), 0.3F);
        addLayer(new DragonGlowLayer<>(this, "ice_dragon"));
    }

    @Override
    public ResourceLocation getTextureLocation(IceDragonEntity dragon) {
        return TEXTURES[DragonMutation.clamp(dragon.getMutation())];
    }

    @Override
    protected void scale(IceDragonEntity dragon, MatrixStack matrixStack, float partialTickTime) {
        // The model is authored at full block scale; Ice and Fire growth smoothly scales it by age.
        float factor = dragon.getRenderScale();
        matrixStack.scale(factor, factor, factor);
    }
}
