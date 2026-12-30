package com.example.adamantium.infection;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.DrownedRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.monster.ZombieEntity;

public class InfectedDrownedRenderer extends DrownedRenderer {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/infected_drowned.png");

    public InfectedDrownedRenderer(EntityRendererManager manager) {
        super(manager);
        this.addLayer(new InfectedCrystalLayer<>(this, 0.42F, 1.0F));
    }

    @Override
    public ResourceLocation getTextureLocation(ZombieEntity entity) {
        return TEXTURE;
    }
}
