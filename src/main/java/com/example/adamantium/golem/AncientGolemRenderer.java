package com.example.adamantium.golem;

import com.example.adamantium.AdamantiumMod;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

/**
 * The Ancient Golem has its own model, texture and scale, separate from the vault golem.
 */
public class AncientGolemRenderer extends MobRenderer<AncientGolemEntity, AncientGolemModel<AncientGolemEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/ancient_golem.png");
    private static final ResourceLocation GLOW =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/ancient_golem_glow.png");

    public AncientGolemRenderer(EntityRendererManager manager) {
        super(manager, new AncientGolemModel<>(), 1.8F);
        addLayer(new GolemGlowLayer<>(this, GLOW));
    }

    @Override
    protected void scale(AncientGolemEntity golem, MatrixStack stack, float partialTicks) {
        // The colossus towers over the vault golem: its model is 61 px tall against 54 px, and the
        // scale turns that into about 5.7 blocks. Its feet sit at y = 28 instead of vanilla y = 24,
        // so the model is lifted by a quarter block after scaling to keep it planted on the floor.
        stack.scale(1.5F, 1.5F, 1.5F);
        stack.translate(0.0D, -0.25D, 0.0D);
    }

    @Override
    public ResourceLocation getTextureLocation(AncientGolemEntity golem) {
        return TEXTURE;
    }
}
