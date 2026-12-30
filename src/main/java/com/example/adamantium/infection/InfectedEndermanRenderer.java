package com.example.adamantium.infection;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.EndermanRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.monster.EndermanEntity;

public class InfectedEndermanRenderer extends EndermanRenderer {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/infected_enderman.png");

    public InfectedEndermanRenderer(EntityRendererManager manager) {
        super(manager);
        this.addLayer(new InfectedCrystalLayer<>(this, 1.20F, 1.15F));
    }

    @Override
    public ResourceLocation getTextureLocation(EndermanEntity entity) {
        return TEXTURE;
    }
}
