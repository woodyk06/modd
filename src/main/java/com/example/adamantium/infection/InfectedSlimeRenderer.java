package com.example.adamantium.infection;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.SlimeRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.monster.SlimeEntity;

public class InfectedSlimeRenderer extends SlimeRenderer {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/infected_slime.png");

    public InfectedSlimeRenderer(EntityRendererManager manager) {
        super(manager);
        this.addLayer(new InfectedCrystalLayer<>(this, 0.35F, 0.75F));
    }

    @Override
    public ResourceLocation getTextureLocation(SlimeEntity entity) {
        return TEXTURE;
    }
}
