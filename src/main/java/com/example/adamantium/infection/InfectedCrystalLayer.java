package com.example.adamantium.infection;

import com.example.adamantium.AdamantiumMod;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.IEntityRenderer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ResourceLocation;

public class InfectedCrystalLayer<T extends LivingEntity, M extends EntityModel<T>> extends LayerRenderer<T, M> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/infected_crystals.png");
    private final InfectedCrystalModel model = new InfectedCrystalModel();
    private final float yOffset;
    private final float scale;

    public InfectedCrystalLayer(IEntityRenderer<T, M> renderer, float yOffset, float scale) {
        super(renderer);
        this.yOffset = yOffset;
        this.scale = scale;
    }

    @Override
    public void render(MatrixStack stack, IRenderTypeBuffer buffer, int packedLight, T entity,
                       float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (entity.isInvisible()) return;
        IVertexBuilder vertex = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        stack.pushPose();
        stack.translate(0.0D, this.yOffset, 0.0D);
        stack.scale(this.scale, this.scale, this.scale);
        this.model.renderToBuffer(stack, vertex, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        stack.popPose();
    }
}
