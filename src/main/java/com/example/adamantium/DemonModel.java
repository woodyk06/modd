package com.example.adamantium;

import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;

public class DemonModel extends BipedModel<DemonEntity> {
    private final ModelRenderer cloak;

    public DemonModel() {
        super(0.0F);
        hat.visible = false;
        ModelRenderer hood = new ModelRenderer(this, 32, 0);
        hood.addBox(-4.0F, -8.0F, -3.0F, 8.0F, 9.0F, 7.0F, 0.7F);
        head.addChild(hood);
        cloak = new ModelRenderer(this, 16, 16);
        cloak.setPos(0.0F, 0.0F, 2.5F);
        cloak.addBox(-6.0F, 0.0F, 0.0F, 12.0F, 21.0F, 1.0F);
        body.addChild(cloak);
    }

    @Override
    public void setupAnim(DemonEntity demon, float limbSwing, float limbSwingAmount, float age,
                          float headYaw, float headPitch) {
        super.setupAnim(demon, limbSwing, limbSwingAmount, age, headYaw, headPitch);
        cloak.xRot = 0.08F + limbSwingAmount * 0.9F + MathHelper.sin(age * 0.08F) * 0.05F;
        int emerge = demon.getEmerge();
        if (emerge > 0) {
            float raise = Math.min(1.0F, emerge / 20.0F);
            rightArm.xRot = -2.8F * raise + MathHelper.sin(age * 0.6F) * 0.25F * raise;
            leftArm.xRot = -2.8F * raise - MathHelper.sin(age * 0.6F) * 0.25F * raise;
            head.xRot = 0.5F * raise;
        }
    }
}
