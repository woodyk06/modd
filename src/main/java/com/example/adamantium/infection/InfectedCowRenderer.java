package com.example.adamantium.infection;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.CowRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.passive.CowEntity;

public class InfectedCowRenderer extends CowRenderer {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/infected_cow.png");

    public InfectedCowRenderer(EntityRendererManager manager) {
        super(manager);
        this.addLayer(new InfectedCrystalLayer<>(this, 0.55F, 1.0F));
    }

    @Override
    public ResourceLocation getTextureLocation(CowEntity entity) {
        return TEXTURE;
    }
}
