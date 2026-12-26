package com.example.adamantium.demonlord;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.IEntityRenderer;
import net.minecraft.client.renderer.entity.layers.AbstractEyesLayer;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ResourceLocation;

/** Generic full-bright overlay layer: eyes, gems and other glowing accents. */
public class EntityGlowLayer<T extends LivingEntity, M extends EntityModel<T>> extends AbstractEyesLayer<T, M> {
    private final RenderType type;

    public EntityGlowLayer(IEntityRenderer<T, M> renderer, ResourceLocation texture) {
        super(renderer);
        type = RenderType.eyes(texture);
    }

    @Override
    public RenderType renderType() {
        return type;
    }
}
