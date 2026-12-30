package com.example.adamantium.dragon;

import com.example.adamantium.AdamantiumMod;
import com.example.adamantium.demonlord.EntityGlowLayer;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class InfectedDragonRenderer extends MobRenderer<InfectedDragonEntity, InfectedDragonModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/infected_dragon.png");
    private static final ResourceLocation GLOW =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/infected_dragon_glow.png");

    public InfectedDragonRenderer(EntityRendererManager manager) {
        super(manager, new InfectedDragonModel(TEXTURE), 0.3F);
        addLayer(new EntityGlowLayer<>(this, GLOW));
    }

    @Override
    public ResourceLocation getTextureLocation(InfectedDragonEntity dragon) {
        return TEXTURE;
    }

    @Override
    protected void scale(InfectedDragonEntity dragon, MatrixStack matrixStack, float partialTickTime) {
        // The model is authored at full block scale; hatchling and later stages share it.
        float factor = 0.8F * (InfectedDragonEntity.scaleForStage(dragon.getStage())
                / InfectedDragonEntity.scaleForStage(0));
        matrixStack.scale(factor, factor, factor);
    }
}
