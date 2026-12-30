package com.example.adamantium.infection;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.VindicatorRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.monster.VindicatorEntity;

public class InfectedVindicatorRenderer extends VindicatorRenderer {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/infected_vindicator.png");

    public InfectedVindicatorRenderer(EntityRendererManager manager) {
        super(manager);
        this.addLayer(new InfectedCrystalLayer<>(this, 0.45F, 1.0F));
    }

    @Override
    public ResourceLocation getTextureLocation(VindicatorEntity entity) {
        return TEXTURE;
    }
}
