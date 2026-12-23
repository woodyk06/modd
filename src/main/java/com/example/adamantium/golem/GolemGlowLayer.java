package com.example.adamantium.golem;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.IEntityRenderer;
import net.minecraft.client.renderer.entity.layers.AbstractEyesLayer;
import net.minecraft.util.ResourceLocation;

/** Eyes, core and crystals glow in the dark. */
public class GolemGlowLayer<T extends GolemEntity> extends AbstractEyesLayer<T, GolemModel<T>> {
    private final RenderType type;

    public GolemGlowLayer(IEntityRenderer<T, GolemModel<T>> renderer, ResourceLocation texture) {
        super(renderer);
        type = RenderType.eyes(texture);
    }

    @Override
    public RenderType renderType() {
        return type;
    }
}
