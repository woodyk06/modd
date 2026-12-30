package com.example.adamantium.infection;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.EvokerRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.monster.EvokerEntity;

public class InfectedEvokerRenderer extends EvokerRenderer<EvokerEntity> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/infected_evoker.png");

    public InfectedEvokerRenderer(EntityRendererManager manager) {
        super(manager);
        this.addLayer(new InfectedCrystalLayer<>(this, 0.45F, 1.0F));
    }

    @Override
    public ResourceLocation getTextureLocation(EvokerEntity entity) {
        return TEXTURE;
    }
}
