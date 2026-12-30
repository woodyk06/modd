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
        // The enderman torso sits much higher and is far thinner than a regular mob, so the growths are
        // lifted onto its back and shrunk to hug the narrow body instead of floating around the legs.
        this.addLayer(new InfectedCrystalLayer<>(this, 2.00F, 0.80F));
    }

    @Override
    public ResourceLocation getTextureLocation(EndermanEntity entity) {
        return TEXTURE;
    }
}
