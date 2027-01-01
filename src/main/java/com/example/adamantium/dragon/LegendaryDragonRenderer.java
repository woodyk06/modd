package com.example.adamantium.dragon;

import com.example.adamantium.AdamantiumMod;
import com.example.adamantium.demonlord.EntityGlowLayer;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class LegendaryDragonRenderer extends MobRenderer<LegendaryDragonEntity, LegendaryDragonModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/legendary_dragon.png");
    private static final ResourceLocation GLOW =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/legendary_dragon_glow.png");

    public LegendaryDragonRenderer(EntityRendererManager manager) {
        super(manager, new LegendaryDragonModel(TEXTURE), 0.3F);
        addLayer(new EntityGlowLayer<>(this, GLOW));
    }

    @Override
    public ResourceLocation getTextureLocation(LegendaryDragonEntity dragon) {
        return TEXTURE;
    }

    @Override
    protected void scale(LegendaryDragonEntity dragon, MatrixStack matrixStack, float partialTickTime) {
        // getRenderScale already includes the legendary +10% size bonus.
        float factor = dragon.getRenderScale();
        matrixStack.scale(factor, factor, factor);
    }
}
