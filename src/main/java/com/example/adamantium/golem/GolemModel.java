package com.example.adamantium.golem;

import com.google.common.collect.ImmutableList;
import net.minecraft.client.renderer.entity.model.SegmentedModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;

public class GolemModel<T extends GolemEntity> extends SegmentedModel<T> {
    private final ModelRenderer body;
    private final ModelRenderer head;
    private final ModelRenderer rightArm;
    private final ModelRenderer leftArm;
    private final ModelRenderer rightLeg;
    private final ModelRenderer leftLeg;

    public GolemModel(boolean guardian) {
        if (guardian) {
            texWidth = 128;
            texHeight = 128;
            body = new ModelRenderer(this);
            body.setPos(0.0F, 12.0F, 0.0F);
            body.texOffs(0, 0).addBox(-7.0F, -8.0F, -5.0F, 14.0F, 10.0F, 11.0F);
            body.texOffs(0, 21).addBox(-5.0F, -12.0F, -2.0F, 10.0F, 4.0F, 8.0F);
            body.texOffs(56, 33).addBox(-4.0F, 2.0F, -3.0F, 8.0F, 3.0F, 6.0F);
            body.texOffs(36, 21).addBox(-7.0F, -20.0F, 1.0F, 3.0F, 9.0F, 3.0F);
            body.texOffs(52, 44).addBox(-3.0F, -17.0F, 3.0F, 2.0F, 5.0F, 2.0F);
            body.texOffs(84, 33).addBox(-10.0F, -15.0F, -1.0F, 2.0F, 7.0F, 2.0F);
            head = new ModelRenderer(this);
            head.setPos(0.0F, 8.0F, -6.0F);
            head.texOffs(48, 21).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 7.0F, 5.0F);
            head.texOffs(60, 44).addBox(-5.0F, -6.0F, -5.0F, 10.0F, 3.0F, 4.0F);
            head.texOffs(88, 44).addBox(-3.0F, 3.0F, -4.0F, 6.0F, 2.0F, 4.0F);
            rightArm = new ModelRenderer(this);
            rightArm.setPos(-8.0F, 7.0F, 0.0F);
            rightArm.texOffs(74, 21).addBox(-5.0F, -3.0F, -3.0F, 5.0F, 6.0F, 6.0F);
            rightArm.texOffs(80, 0).addBox(-5.0F, 3.0F, -2.0F, 4.0F, 10.0F, 4.0F);
            rightArm.texOffs(96, 21).addBox(-7.0F, 13.0F, -4.0F, 7.0F, 4.0F, 7.0F);
            leftArm = new ModelRenderer(this);
            leftArm.setPos(8.0F, 7.0F, 0.0F);
            leftArm.texOffs(50, 0).addBox(0.0F, -4.0F, -4.0F, 7.0F, 7.0F, 8.0F);
            leftArm.texOffs(0, 33).addBox(2.0F, 3.0F, -2.0F, 4.0F, 7.0F, 4.0F);
            leftArm.texOffs(92, 33).addBox(1.0F, 10.0F, -2.0F, 5.0F, 5.0F, 4.0F);
            leftArm.texOffs(108, 44).addBox(3.0F, 15.0F, -1.0F, 2.0F, 2.0F, 2.0F);
            rightLeg = new ModelRenderer(this);
            rightLeg.setPos(-4.0F, 17.0F, 0.0F);
            rightLeg.texOffs(16, 33).addBox(-3.0F, 0.0F, -2.0F, 5.0F, 5.0F, 5.0F);
            rightLeg.texOffs(0, 44).addBox(-4.0F, 5.0F, -4.0F, 6.0F, 2.0F, 7.0F);
            leftLeg = new ModelRenderer(this);
            leftLeg.setPos(4.0F, 17.0F, 0.0F);
            leftLeg.texOffs(36, 33).addBox(-2.0F, 0.0F, -2.0F, 5.0F, 5.0F, 5.0F);
            leftLeg.texOffs(26, 44).addBox(-2.0F, 5.0F, -4.0F, 6.0F, 2.0F, 7.0F);
        } else {
            texWidth = 256;
            texHeight = 256;
            body = new ModelRenderer(this);
            body.setPos(0.0F, -2.0F, 0.0F);
            body.texOffs(0, 0).addBox(-11.0F, -14.0F, -6.0F, 22.0F, 13.0F, 13.0F);
            body.texOffs(68, 44).addBox(-6.0F, -1.0F, -4.0F, 12.0F, 6.0F, 8.0F);
            body.texOffs(176, 26).addBox(-9.0F, 5.0F, -5.0F, 18.0F, 5.0F, 10.0F);
            body.texOffs(196, 44).addBox(-8.0F, -19.0F, 0.0F, 16.0F, 5.0F, 8.0F);
            body.texOffs(68, 59).addBox(-4.0F, -11.0F, -8.0F, 8.0F, 8.0F, 2.0F);
            body.texOffs(88, 59).addBox(-8.0F, -26.0F, 3.0F, 3.0F, 7.0F, 3.0F);
            body.texOffs(100, 59).addBox(5.0F, -25.0F, 3.0F, 3.0F, 6.0F, 3.0F);
            body.texOffs(0, 59).addBox(-2.0F, -28.0F, 4.0F, 4.0F, 9.0F, 4.0F);
            head = new ModelRenderer(this);
            head.setPos(0.0F, -14.0F, -7.0F);
            head.texOffs(92, 26).addBox(-5.0F, -8.0F, -5.0F, 10.0F, 9.0F, 8.0F);
            head.texOffs(156, 59).addBox(-6.0F, -9.0F, -6.0F, 12.0F, 3.0F, 4.0F);
            head.texOffs(112, 59).addBox(-7.0F, -12.0F, -2.0F, 2.0F, 6.0F, 3.0F);
            head.texOffs(122, 59).addBox(5.0F, -12.0F, -2.0F, 2.0F, 6.0F, 3.0F);
            rightArm = new ModelRenderer(this);
            rightArm.setPos(-12.0F, -10.0F, 0.0F);
            rightArm.texOffs(146, 0).addBox(-9.0F, -7.0F, -6.0F, 11.0F, 10.0F, 12.0F);
            rightArm.texOffs(128, 26).addBox(-6.0F, 3.0F, -3.0F, 6.0F, 11.0F, 6.0F);
            rightArm.texOffs(70, 0).addBox(-8.0F, 13.0F, -5.0F, 9.0F, 15.0F, 10.0F);
            rightArm.texOffs(0, 26).addBox(-9.0F, 27.0F, -6.0F, 11.0F, 6.0F, 12.0F);
            rightArm.texOffs(132, 59).addBox(-7.0F, -13.0F, -1.0F, 3.0F, 6.0F, 3.0F);
            leftArm = new ModelRenderer(this);
            leftArm.setPos(12.0F, -10.0F, 0.0F);
            leftArm.texOffs(192, 0).addBox(-2.0F, -7.0F, -6.0F, 11.0F, 10.0F, 12.0F);
            leftArm.texOffs(152, 26).addBox(0.0F, 3.0F, -3.0F, 6.0F, 11.0F, 6.0F);
            leftArm.texOffs(108, 0).addBox(-1.0F, 13.0F, -5.0F, 9.0F, 15.0F, 10.0F);
            leftArm.texOffs(46, 26).addBox(-2.0F, 27.0F, -6.0F, 11.0F, 6.0F, 12.0F);
            leftArm.texOffs(144, 59).addBox(4.0F, -13.0F, -1.0F, 3.0F, 6.0F, 3.0F);
            rightLeg = new ModelRenderer(this);
            rightLeg.setPos(-6.0F, 9.0F, 0.0F);
            rightLeg.texOffs(16, 59).addBox(-4.0F, 0.0F, -3.0F, 7.0F, 7.0F, 6.0F);
            rightLeg.texOffs(0, 44).addBox(-5.0F, 6.0F, -4.0F, 9.0F, 7.0F, 8.0F);
            rightLeg.texOffs(108, 44).addBox(-6.0F, 12.0F, -6.0F, 11.0F, 3.0F, 11.0F);
            leftLeg = new ModelRenderer(this);
            leftLeg.setPos(6.0F, 9.0F, 0.0F);
            leftLeg.texOffs(42, 59).addBox(-3.0F, 0.0F, -3.0F, 7.0F, 7.0F, 6.0F);
            leftLeg.texOffs(34, 44).addBox(-4.0F, 6.0F, -4.0F, 9.0F, 7.0F, 8.0F);
            leftLeg.texOffs(152, 44).addBox(-5.0F, 12.0F, -6.0F, 11.0F, 3.0F, 11.0F);
        }
    }

    @Override
    public Iterable<ModelRenderer> parts() {
        return ImmutableList.of(body, head, rightArm, leftArm, rightLeg, leftLeg);
    }

    @Override
    public void setupAnim(T golem, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        float walk = MathHelper.cos(limbSwing * 0.45F) * limbSwingAmount;
        float breath = MathHelper.sin(age * 0.06F);
        head.yRot = headYaw * ((float) Math.PI / 180.0F) * 0.6F;
        head.xRot = headPitch * ((float) Math.PI / 180.0F) * 0.5F + breath * 0.02F;
        body.zRot = walk * 0.05F;
        body.xRot = breath * 0.015F;
        rightLeg.xRot = walk * 0.9F;
        leftLeg.xRot = -walk * 0.9F;
        rightArm.zRot = 0.03F + breath * 0.025F;
        leftArm.zRot = -0.03F - breath * 0.025F;
        if (golem.getThrowTicks() > 0) {
            // one arm winds back and hurls the bolt
            float t = 1.0F - golem.getThrowTicks() / 20.0F;
            rightArm.xRot = t < 0.4F ? -2.9F * (t / 0.4F) : -2.9F + 2.9F * ((t - 0.4F) / 0.6F);
            leftArm.xRot = 0.3F;
        } else if (golem.getAttackTicks() > 0) {
            // both fists go up, then slam down
            float t = golem.getAttackTicks() / 14.0F;
            float raise = t > 0.45F ? -2.4F * (1.0F - t) / 0.55F : -2.4F * t / 0.45F;
            rightArm.xRot = raise;
            leftArm.xRot = raise;
        } else {
            rightArm.xRot = -walk * 0.7F;
            leftArm.xRot = walk * 0.7F;
        }
    }
}
