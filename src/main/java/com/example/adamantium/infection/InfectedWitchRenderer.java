package com.example.adamantium.infection;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.WitchRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.monster.WitchEntity;

public class InfectedWitchRenderer extends WitchRenderer {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/infected_witch.png");

    public InfectedWitchRenderer(EntityRendererManager manager) {
        super(manager);
        this.addLayer(new InfectedCrystalLayer<>(this, 0.50F, 1.0F));
    }

    @Override
    public ResourceLocation getTextureLocation(WitchEntity entity) {
        return TEXTURE;
    }
}
