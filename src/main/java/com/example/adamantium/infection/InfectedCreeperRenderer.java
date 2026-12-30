package com.example.adamantium.infection;

import com.example.adamantium.AdamantiumMod;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.model.CreeperModel;
import net.minecraft.util.ResourceLocation;

public class InfectedCreeperRenderer
        extends MobRenderer<InfectedCreeperEntity, CreeperModel<InfectedCreeperEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/infected_creeper.png");

    public InfectedCreeperRenderer(EntityRendererManager manager) {
        super(manager, new CreeperModel<>(), 0.5F);
        this.addLayer(new InfectedCrystalLayer<>(this, 0.63F, 0.85F));
    }

    @Override
    protected void scale(InfectedCreeperEntity entity, MatrixStack stack, float partialTicks) {
        super.scale(entity, stack, partialTicks);
        stack.scale(0.95F, 0.95F, 0.95F);
    }

    @Override
    public ResourceLocation getTextureLocation(InfectedCreeperEntity entity) {
        return TEXTURE;
    }
}
