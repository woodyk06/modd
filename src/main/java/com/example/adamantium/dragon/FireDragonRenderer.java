package com.example.adamantium.dragon;

import com.example.adamantium.AdamantiumMod;
import com.example.adamantium.demonlord.EntityGlowLayer;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class FireDragonRenderer extends MobRenderer<FireDragonEntity, FireDragonModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/fire_dragon.png");
    private static final ResourceLocation GLOW =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/fire_dragon_glow.png");

    public FireDragonRenderer(EntityRendererManager manager) {
        super(manager, new FireDragonModel(TEXTURE), 0.3F);
        addLayer(new EntityGlowLayer<>(this, GLOW));
    }

    @Override
    public ResourceLocation getTextureLocation(FireDragonEntity dragon) {
        return TEXTURE;
    }

    @Override
    protected void scale(FireDragonEntity dragon, MatrixStack matrixStack, float partialTickTime) {
        // The model is authored at full block scale; Ice and Fire growth smoothly scales it by age.
        float factor = dragon.getRenderScale();
        matrixStack.scale(factor, factor, factor);
    }
}
