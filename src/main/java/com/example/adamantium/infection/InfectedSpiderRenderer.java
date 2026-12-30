package com.example.adamantium.infection;

import com.example.adamantium.AdamantiumMod;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.SpiderRenderer;
import net.minecraft.util.ResourceLocation;

public class InfectedSpiderRenderer extends SpiderRenderer<InfectedSpiderEntity> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/infected_spider.png");

    public InfectedSpiderRenderer(EntityRendererManager manager) {
        super(manager);
        this.addLayer(new InfectedCrystalLayer<>(this, 0.30F, 0.8F));
    }

    @Override
    protected void scale(InfectedSpiderEntity entity, MatrixStack stack, float partialTicks) {
        super.scale(entity, stack, partialTicks);
        stack.scale(1.1F, 1.1F, 1.1F);
    }

    @Override
    public ResourceLocation getTextureLocation(InfectedSpiderEntity entity) {
        return TEXTURE;
    }
}
