package com.example.adamantium.infection;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.RavagerRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.monster.RavagerEntity;

public class InfectedRavagerRenderer extends RavagerRenderer {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/infected_ravager.png");

    public InfectedRavagerRenderer(EntityRendererManager manager) {
        super(manager);
        this.addLayer(new InfectedCrystalLayer<>(this, 0.95F, 1.35F));
    }

    @Override
    public ResourceLocation getTextureLocation(RavagerEntity entity) {
        return TEXTURE;
    }
}
