package com.example.adamantium;

import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;

public class DemonModel extends BipedModel<DemonEntity> {
    private final ModelRenderer cloak;

    public DemonModel() {
        super(0.0F, 0.0F, 64, 64);
        hat.visible = false;
        rightLeg.visible = false;
        leftLeg.visible = false;
        head.addChild(part(0, 32, -5.0F, -9.0F, -5.5F, 10.0F, 1.0F, 11.0F));
        head.addChild(part(0, 32, -5.0F, -8.0F, 4.0F, 10.0F, 9.0F, 1.0F));
        head.addChild(part(0, 32, -5.0F, -8.0F, -5.5F, 1.0F, 9.0F, 10.0F));
        head.addChild(part(0, 32, 4.0F, -8.0F, -5.5F, 1.0F, 9.0F, 10.0F));
        body.addChild(part(0, 32, -8.5F, -0.5F, -3.0F, 17.0F, 4.0F, 6.0F));
        body.addChild(part(0, 32, -4.5F, 10.0F, -2.5F, 9.0F, 5.0F, 5.0F));
        body.addChild(part(0, 32, -5.0F, 15.0F, -3.0F, 10.0F, 5.0F, 6.0F));
        body.addChild(part(0, 52, -6.0F, 20.0F, -3.5F, 12.0F, 4.0F, 7.0F));
        rightArm.addChild(part(40, 52, -3.0F, 10.0F, -2.0F, 1.0F, 4.0F, 1.0F));
        rightArm.addChild(part(40, 52, -1.5F, 10.0F, -2.0F, 1.0F, 4.0F, 1.0F));
        rightArm.addChild(part(40, 52, 0.0F, 10.0F, -2.0F, 1.0F, 4.0F, 1.0F));
        leftArm.addChild(part(40, 52, -1.0F, 10.0F, -2.0F, 1.0F, 4.0F, 1.0F));
        leftArm.addChild(part(40, 52, 0.5F, 10.0F, -2.0F, 1.0F, 4.0F, 1.0F));
        leftArm.addChild(part(40, 52, 2.0F, 10.0F, -2.0F, 1.0F, 4.0F, 1.0F));
        cloak = part(0, 32, -5.0F, 2.0F, 3.6F, 10.0F, 19.0F, 1.0F);
        body.addChild(cloak);
    }

    private ModelRenderer part(int u, int v, float x, float y, float z, float w, float h, float d) {
        ModelRenderer renderer = new ModelRenderer(this, u, v);
        renderer.addBox(x, y, z, w, h, d);
        return renderer;
    }

    @Override
    public void setupAnim(DemonEntity demon, float limbSwing, float limbSwingAmount, float age,
                          float headYaw, float headPitch) {
        super.setupAnim(demon, limbSwing, limbSwingAmount, age, headYaw, headPitch);
        head.xRot += 0.18F;
        rightArm.xRot -= 0.25F - MathHelper.sin(age * 0.05F) * 0.08F;
        leftArm.xRot -= 0.25F + MathHelper.sin(age * 0.05F) * 0.08F;
        cloak.xRot = 0.05F + limbSwingAmount * 0.6F + MathHelper.sin(age * 0.06F) * 0.02F;
        int emerge = demon.getEmerge();
        if (emerge > 0) {
            float raise = Math.min(1.0F, emerge / 20.0F);
            rightArm.xRot = -2.8F * raise + MathHelper.sin(age * 0.6F) * 0.25F * raise;
            leftArm.xRot = -2.8F * raise - MathHelper.sin(age * 0.6F) * 0.25F * raise;
            head.xRot = 0.5F * raise;
        }
    }
}
