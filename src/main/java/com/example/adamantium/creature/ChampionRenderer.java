package com.example.adamantium.creature;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.BipedRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.layers.AbstractEyesLayer;
import net.minecraft.client.renderer.entity.model.SkeletonModel;
import net.minecraft.util.ResourceLocation;

/** The fallen champion: a skeleton in weathered iron, with embers burning in his eye sockets. */
public class ChampionRenderer extends BipedRenderer<FallenChampionEntity, SkeletonModel<FallenChampionEntity>> {
    private final ResourceLocation texture;

    public ChampionRenderer(EntityRendererManager manager) {
        super(manager, new SkeletonModel<>(0.0F, true), 0.5F);
        texture = new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/fallen_champion.png");
        final RenderType glow = RenderType.eyes(
                new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/fallen_champion_glow.png"));
        addLayer(new AbstractEyesLayer<FallenChampionEntity, SkeletonModel<FallenChampionEntity>>(this) {
            @Override
            public RenderType renderType() {
                return glow;
            }
        });
    }

    @Override
    public ResourceLocation getTextureLocation(FallenChampionEntity entity) {
        return texture;
    }
}
