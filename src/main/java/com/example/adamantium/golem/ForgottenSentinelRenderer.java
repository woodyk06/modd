package com.example.adamantium.golem;

import com.example.adamantium.AdamantiumMod;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

/**
 * The Forgotten Sentinel's renderer: the hovering Sunken Idol, broader and taller than the Seal
 * Warden. Its base rests at y = 28 like the other great golems, so the model is lifted after
 * scaling.
 */
public class ForgottenSentinelRenderer
        extends MobRenderer<ForgottenSentinelEntity, ForgottenSentinelModel<ForgottenSentinelEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/forgotten_sentinel.png");
    private static final ResourceLocation GLOW =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/forgotten_sentinel_glow.png");

    public ForgottenSentinelRenderer(EntityRendererManager manager) {
        super(manager, new ForgottenSentinelModel<>(), 0.85F);
        addLayer(new GolemGlowLayer<>(this, GLOW));
    }

    @Override
    protected void scale(ForgottenSentinelEntity sentinel, MatrixStack stack, float partialTicks) {
        stack.scale(0.7F, 0.7F, 0.7F);
        stack.translate(0.0D, -0.25D, 0.0D);
    }

    @Override
    public ResourceLocation getTextureLocation(ForgottenSentinelEntity sentinel) {
        return TEXTURE;
    }
}
