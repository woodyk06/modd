package com.example.adamantium.golem;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.IEntityRenderer;
import net.minecraft.client.renderer.entity.layers.AbstractEyesLayer;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ResourceLocation;

/** Eyes, cores and crystals glow in the dark; shared by the vault golem and the ancient golem. */
public class GolemGlowLayer<T extends LivingEntity, M extends EntityModel<T>> extends AbstractEyesLayer<T, M> {
    private final RenderType type;

    public GolemGlowLayer(IEntityRenderer<T, M> renderer, ResourceLocation texture) {
        super(renderer);
        type = RenderType.eyes(texture);
    }

    @Override
    public RenderType renderType() {
        return type;
    }
}
