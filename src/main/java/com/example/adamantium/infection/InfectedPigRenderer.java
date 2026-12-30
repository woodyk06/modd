package com.example.adamantium.infection;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.PigRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.passive.PigEntity;

public class InfectedPigRenderer extends PigRenderer {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/infected_pig.png");

    public InfectedPigRenderer(EntityRendererManager manager) {
        super(manager);
        this.addLayer(new InfectedCrystalLayer<>(this, 0.42F, 0.85F));
    }

    @Override
    public ResourceLocation getTextureLocation(PigEntity entity) {
        return TEXTURE;
    }
}
