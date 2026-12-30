package com.example.adamantium.infection;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.PillagerRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.monster.PillagerEntity;

public class InfectedPillagerRenderer extends PillagerRenderer {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/infected_pillager.png");

    public InfectedPillagerRenderer(EntityRendererManager manager) {
        super(manager);
        this.addLayer(new InfectedCrystalLayer<>(this, 0.45F, 1.0F));
    }

    @Override
    public ResourceLocation getTextureLocation(PillagerEntity entity) {
        return TEXTURE;
    }
}
