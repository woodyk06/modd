package com.example.adamantium.golem;

import com.example.adamantium.AdamantiumMod;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class GolemRenderer<T extends GolemEntity> extends MobRenderer<T, GolemModel<T>> {
    private final ResourceLocation texture;
    private final float scale;

    public GolemRenderer(EntityRendererManager manager, String name, float scale) {
        super(manager, new GolemModel<>("cave_guardian".equals(name) || "seal_warden".equals(name)), 1.1F * scale);
        this.scale = scale;
        texture = new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/" + name + ".png");
        addLayer(new GolemGlowLayer<>(this,
                new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/" + name + "_glow.png")));
    }

    @Override
    protected void scale(T golem, MatrixStack stack, float partialTicks) {
        stack.scale(scale, scale, scale);
    }

    @Override
    public ResourceLocation getTextureLocation(T golem) {
        return texture;
    }
}
