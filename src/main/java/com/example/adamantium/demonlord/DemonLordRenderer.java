package com.example.adamantium.demonlord;

import com.example.adamantium.AdamantiumMod;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.entity.BipedRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;

public class DemonLordRenderer extends BipedRenderer<DemonLordEntity, DemonLordModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/demon_lord.png");
    private static final ResourceLocation GLOW =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/demon_lord_glow.png");

    public DemonLordRenderer(EntityRendererManager manager) {
        super(manager, new DemonLordModel(), 0.9F);
        addLayer(new EntityGlowLayer<>(this, GLOW));
    }

    @Override
    public void render(DemonLordEntity lord, float yaw, float partialTicks, MatrixStack stack,
                       IRenderTypeBuffer buffer, int light) {
        stack.pushPose();
        int emerge = lord.getEmerge();
        if (emerge > 0) {
            float left = Math.max(0.0F, emerge - partialTicks) / DemonLordEntity.EMERGE_TICKS;
            stack.translate(0.0D, -3.0D * left, 0.0D);
        }
        super.render(lord, yaw, partialTicks, stack, buffer, light);
        stack.popPose();
    }

    @Override
    protected void scale(DemonLordEntity lord, MatrixStack stack, float partialTicks) {
        stack.scale(1.3F, 1.3F, 1.3F);
    }

    @Override
    public ResourceLocation getTextureLocation(DemonLordEntity lord) {
        return TEXTURE;
    }
}
