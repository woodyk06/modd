package com.example.adamantium.dragon;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.IEntityRenderer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** Full-bright glow overlay that swaps its texture together with the dragon's colour mutation. */
public class DragonGlowLayer<T extends InfectedDragonEntity, M extends EntityModel<T>> extends LayerRenderer<T, M> {
    private final RenderType[] types;

    public DragonGlowLayer(IEntityRenderer<T, M> renderer, String species) {
        super(renderer);
        this.types = DragonMutationTextures.glowTypes(species);
    }

    @Override
    public void render(MatrixStack stack, IRenderTypeBuffer buffer, int packedLight, T dragon,
                       float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        IVertexBuilder vertex = buffer.getBuffer(types[DragonMutation.clamp(dragon.getMutation())]);
        getParentModel().renderToBuffer(stack, vertex, packedLight, OverlayTexture.NO_OVERLAY,
                1.0F, 1.0F, 1.0F, 1.0F);
    }
}
