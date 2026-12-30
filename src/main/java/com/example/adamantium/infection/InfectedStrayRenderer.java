package com.example.adamantium.infection;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.StrayRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.monster.AbstractSkeletonEntity;

public class InfectedStrayRenderer extends StrayRenderer {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/infected_stray.png");

    public InfectedStrayRenderer(EntityRendererManager manager) {
        super(manager);
        this.addLayer(new InfectedCrystalLayer<>(this, 0.42F, 0.95F));
    }

    @Override
    public ResourceLocation getTextureLocation(AbstractSkeletonEntity entity) {
        return TEXTURE;
    }
}
