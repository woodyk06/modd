package com.example.adamantium.infection;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.ChickenRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.passive.ChickenEntity;

public class InfectedChickenRenderer extends ChickenRenderer {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/infected_chicken.png");

    public InfectedChickenRenderer(EntityRendererManager manager) {
        super(manager);
        this.addLayer(new InfectedCrystalLayer<>(this, 0.25F, 0.55F));
    }

    @Override
    public ResourceLocation getTextureLocation(ChickenEntity entity) {
        return TEXTURE;
    }
}
