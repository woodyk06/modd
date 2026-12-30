package com.example.adamantium.infection;

import com.example.adamantium.AdamantiumMod;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.BipedRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.layers.BipedArmorLayer;
import net.minecraft.client.renderer.entity.model.ZombieModel;
import net.minecraft.util.ResourceLocation;

public class InfectedZombieRenderer
        extends BipedRenderer<InfectedZombieEntity, ZombieModel<InfectedZombieEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/infected_zombie.png");

    public InfectedZombieRenderer(EntityRendererManager manager) {
        super(manager, new ZombieModel<>(0.0F, false), 0.5F);
        this.addLayer(new BipedArmorLayer<>(this, new ZombieModel<>(0.5F, true), new ZombieModel<>(1.0F, true)));
        this.addLayer(new InfectedCrystalLayer<>(this, 0.40F, 1.0F));
    }

    @Override
    protected void scale(InfectedZombieEntity entity, MatrixStack stack, float partialTicks) {
        super.scale(entity, stack, partialTicks);
        stack.scale(1.08F, 1.08F, 1.08F);
    }

    @Override
    public ResourceLocation getTextureLocation(InfectedZombieEntity entity) {
        return TEXTURE;
    }
}
