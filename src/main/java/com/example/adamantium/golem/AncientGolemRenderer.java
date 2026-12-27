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
        super(manager, new AncientGolemModel<>(), 1.3F);
        addLayer(new GolemGlowLayer<>(this, GLOW));
    }

    @Override
    protected void scale(AncientGolemEntity golem, MatrixStack stack, float partialTicks) {
        stack.scale(0.95F, 0.95F, 0.95F);
    }

    @Override
    public ResourceLocation getTextureLocation(AncientGolemEntity golem) {
        return TEXTURE;
    }
}
