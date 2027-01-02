package com.example.adamantium.dragon;

import com.example.adamantium.AdamantiumMod;
import com.example.adamantium.demonlord.EntityGlowLayer;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class PoisonDragonRenderer extends MobRenderer<PoisonDragonEntity, PoisonDragonModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/poison_dragon.png");
    private static final ResourceLocation GLOW =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/poison_dragon_glow.png");

    public PoisonDragonRenderer(EntityRendererManager manager) {
        super(manager, new PoisonDragonModel(TEXTURE), 0.3F);
        addLayer(new EntityGlowLayer<>(this, GLOW));
    }

    @Override
    public ResourceLocation getTextureLocation(PoisonDragonEntity dragon) {
        return TEXTURE;
    }

    @Override
    protected void scale(PoisonDragonEntity dragon, MatrixStack matrixStack, float partialTickTime) {
        // The model is authored at full block scale; Ice and Fire growth smoothly scales it by age.
        float factor = dragon.getRenderScale();
        matrixStack.scale(factor, factor, factor);
    }
}
