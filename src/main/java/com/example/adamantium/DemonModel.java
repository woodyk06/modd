package com.example.adamantium;

import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;

public class DemonModel extends BipedModel<DemonEntity> {
    private final ModelRenderer cloak;
    private final ModelRenderer[] tatters = new ModelRenderer[3];

    public DemonModel() {
        super(0.0F, 0.0F, 64, 64);
        hat.visible = false;
        hood.addChild(part(0, 32, -5.0F, -9.0F, -5.5F, 10.0F, 1.0F, 11.0F));
        hood.addChild(part(0, 32, -5.0F, -8.0F, 4.0F, 10.0F, 9.0F, 1.0F));
        hood.addChild(part(0, 32, -5.0F, -8.0F, -5.5F, 1.0F, 9.0F, 10.0F));
        hood.addChild(part(0, 32, 4.0F, -8.0F, -5.5F, 1.0F, 9.0F, 10.0F));
        head.addChild(part(40, 52, -4.0F, -11.0F, -4.0F, 2.0F, 3.0F, 2.0F));
        head.addChild(part(40, 52, 2.0F, -11.0F, -4.0F, 2.0F, 3.0F, 2.0F));
        body.addChild(part(0, 32, -8.5F, -0.5F, -3.0F, 17.0F, 4.0F, 6.0F));
        body.addChild(part(0, 32, -4.5F, 10.0F, -2.5F, 9.0F, 3.0F, 5.0F));
        rightArm.addChild(part(40, 52, -3.0F, 10.0F, -2.0F, 1.0F, 5.0F, 1.0F));
        rightArm.addChild(part(40, 52, -1.5F, 10.0F, -2.0F, 1.0F, 5.0F, 1.0F));
        rightArm.addChild(part(40, 52, 0.0F, 10.0F, -2.0F, 1.0F, 5.0F, 1.0F));
        leftArm.addChild(part(40, 52, -1.0F, 10.0F, -2.0F, 1.0F, 5.0F, 1.0F));
        leftArm.addChild(part(40, 52, 0.5F, 10.0F, -2.0F, 1.0F, 5.0F, 1.0F));
        leftArm.addChild(part(40, 52, 2.0F, 10.0F, -2.0F, 1.0F, 5.0F, 1.0F));
        rightLeg.addChild(part(0, 52, -2.5F, 0.0F, -3.0F, 5.0F, 8.0F, 1.0F));
        rightLeg.addChild(part(0, 52, -2.5F, 0.0F, 2.0F, 5.0F, 9.0F, 1.0F));
        rightLeg.addChild(part(16, 16, -2.5F, 10.0F, -4.0F, 5.0F, 2.0F, 3.0F));
        rightLeg.addChild(part(40, 52, -1.5F, 11.0F, -6.0F, 1.0F, 1.0F, 2.0F));
        rightLeg.addChild(part(40, 52, 0.5F, 11.0F, -6.0F, 1.0F, 1.0F, 2.0F));
        leftLeg.addChild(part(0, 52, -2.5F, 0.0F, -3.0F, 5.0F, 8.0F, 1.0F));
        leftLeg.addChild(part(0, 52, -2.5F, 0.0F, 2.0F, 5.0F, 9.0F, 1.0F));
        leftLeg.addChild(part(16, 16, -2.5F, 10.0F, -4.0F, 5.0F, 2.0F, 3.0F));
        leftLeg.addChild(part(40, 52, -1.5F, 11.0F, -6.0F, 1.0F, 1.0F, 2.0F));
        leftLeg.addChild(part(40, 52, 0.5F, 11.0F, -6.0F, 1.0F, 1.0F, 2.0F));
        cloak = part(0, 32, -5.0F, 0.0F, 0.0F, 10.0F, 15.0F, 1.0F);
        cloak.setPos(0.0F, 2.0F, 3.4F);
        body.addChild(cloak);
        tatters[0] = part(0, 52, -4.5F, 0.0F, 0.0F, 3.0F, 7.0F, 1.0F);
        tatters[0].setPos(0.0F, 15.0F, 0.0F);
        cloak.addChild(tatters[0]);
        tatters[1] = part(0, 52, -1.5F, 0.0F, 0.0F, 3.0F, 9.0F, 1.0F);
        tatters[1].setPos(0.0F, 15.0F, 0.0F);
        cloak.addChild(tatters[1]);
        tatters[2] = part(0, 52, 1.5F, 0.0F, 0.0F, 3.0F, 6.0F, 1.0F);
        tatters[2].setPos(0.0F, 15.0F, 0.0F);
        cloak.addChild(tatters[2]);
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
        float speed = Math.min(1.0F, limbSwingAmount);
        float step = MathHelper.cos(limbSwing * 0.6662F);
        // long strides with feet that lift
        rightLeg.xRot = step * 0.65F * speed;
        leftLeg.xRot = -step * 0.65F * speed;
        rightLeg.y = 12.0F - Math.max(0.0F, MathHelper.sin(limbSwing * 0.6662F)) * 1.5F * speed;
        leftLeg.y = 12.0F - Math.max(0.0F, -MathHelper.sin(limbSwing * 0.6662F)) * 1.5F * speed;
        // the torso sways and leans into the walk
        body.yRot += step * 0.12F * speed;
        body.zRot = MathHelper.sin(limbSwing * 0.6662F) * 0.06F * speed;
        head.zRot = MathHelper.sin(age * 0.045F) * 0.08F;
        head.xRot += 0.18F;
        // a sudden twitch of the head every few seconds
        float twitch = age % 90.0F;
        if (twitch < 6.0F) head.zRot += MathHelper.sin(twitch * 2.2F) * 0.35F;
        if (demon.isAggressive()) {
            // hunting: the claws reach for the prey
            rightArm.xRot = -1.45F + MathHelper.sin(age * 0.25F) * 0.12F - attackTime * 0.6F;
            leftArm.xRot = -1.45F - MathHelper.sin(age * 0.25F) * 0.12F - attackTime * 0.6F;
            head.xRot -= 0.15F;
        } else {
            rightArm.xRot -= 0.2F - MathHelper.sin(age * 0.05F) * 0.08F;
            leftArm.xRot -= 0.2F + MathHelper.sin(age * 0.05F) * 0.08F;
        }
        cloak.xRot = 0.08F + speed * 0.35F + MathHelper.sin(age * 0.07F) * 0.04F;
        for (int i = 0; i < tatters.length; i++) {
            tatters[i].xRot = 0.05F + speed * 0.15F + MathHelper.sin(age * 0.16F + i * 2.1F) * (0.08F + speed * 0.08F);
        }
        int emerge = demon.getEmerge();
        if (emerge > 0) {
            float raise = Math.min(1.0F, emerge / 20.0F);
            rightArm.xRot = -2.8F * raise + MathHelper.sin(age * 0.6F) * 0.25F * raise;
            leftArm.xRot = -2.8F * raise - MathHelper.sin(age * 0.6F) * 0.25F * raise;
            head.xRot = 0.5F * raise;
        }
    }
}
