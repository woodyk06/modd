package com.example.adamantium.creature;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.AbstractEyesLayer;
import net.minecraft.entity.MobEntity;
import net.minecraft.util.ResourceLocation;

public class CreatureRenderer<T extends MobEntity> extends MobRenderer<T, CreatureModel<T>> {
    private final ResourceLocation texture;

    public CreatureRenderer(EntityRendererManager manager, String name, boolean eater) {
        super(manager, new CreatureModel<>(eater), eater ? 0.9F : 0.6F);
        texture = new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/" + name + ".png");
        RenderType glow = RenderType.eyes(
                new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/" + name + "_glow.png"));
        addLayer(new AbstractEyesLayer<T, CreatureModel<T>>(this) {
            @Override
            public RenderType renderType() {
                return glow;
            }
        });
    }

    @Override
    public ResourceLocation getTextureLocation(T mob) {
        return texture;
    }
}
