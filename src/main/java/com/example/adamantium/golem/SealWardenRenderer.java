package com.example.adamantium.golem;

import com.example.adamantium.AdamantiumMod;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

/**
 * The Seal Warden's own renderer: the tall knight-of-the-seal model, its own iron-and-amber
 * textures and a scale that turns the 48 px model into a figure just under two blocks tall.
 * The model's feet sit at y = 28 instead of vanilla y = 24, so it is lifted by a quarter block
 * after scaling to keep it planted on the floor.
 */
public class SealWardenRenderer extends MobRenderer<SealWardenEntity, SealWardenModel<SealWardenEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/seal_warden.png");
    private static final ResourceLocation GLOW =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/seal_warden_glow.png");

    public SealWardenRenderer(EntityRendererManager manager) {
        super(manager, new SealWardenModel<>(), 0.8F);
        addLayer(new GolemGlowLayer<>(this, GLOW));
    }

    @Override
    protected void scale(SealWardenEntity warden, MatrixStack stack, float partialTicks) {
        stack.scale(0.62F, 0.62F, 0.62F);
        stack.translate(0.0D, -0.25D, 0.0D);
    }

    @Override
    public ResourceLocation getTextureLocation(SealWardenEntity warden) {
        return TEXTURE;
    }
}
