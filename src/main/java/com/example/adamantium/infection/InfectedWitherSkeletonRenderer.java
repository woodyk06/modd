package com.example.adamantium.infection;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.WitherSkeletonRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.monster.AbstractSkeletonEntity;

public class InfectedWitherSkeletonRenderer extends WitherSkeletonRenderer {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/infected_wither_skeleton.png");

    public InfectedWitherSkeletonRenderer(EntityRendererManager manager) {
        super(manager);
        this.addLayer(new InfectedCrystalLayer<>(this, 0.55F, 1.1F));
    }

    @Override
    public ResourceLocation getTextureLocation(AbstractSkeletonEntity entity) {
        return TEXTURE;
    }
}
