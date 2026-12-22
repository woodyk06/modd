package com.example.adamantium;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.entity.BipedRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;

public class DemonRenderer extends BipedRenderer<DemonEntity, DemonModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/dark_demon.png");

    public DemonRenderer(EntityRendererManager manager) {
        super(manager, new DemonModel(), 0.5F);
    }

    @Override
    public void render(DemonEntity demon, float yaw, float partialTicks, MatrixStack stack,
                       IRenderTypeBuffer buffer, int light) {
        stack.pushPose();
        int emerge = demon.getEmerge();
        if (emerge > 0) {
            float left = Math.max(0.0F, emerge - partialTicks) / DemonEntity.EMERGE_TICKS;
            stack.translate(0.0D, -2.5D * left, 0.0D);
        }
        super.render(demon, yaw, partialTicks, stack, buffer, light);
        stack.popPose();
    }

    @Override
    protected void scale(DemonEntity demon, MatrixStack stack, float partialTicks) {
        stack.scale(1.15F, 1.15F, 1.15F);
    }

    @Override
    public ResourceLocation getTextureLocation(DemonEntity demon) {
        return TEXTURE;
    }
}
