package com.example.adamantium.creature;

import com.google.common.collect.ImmutableList;
import net.minecraft.client.renderer.entity.model.SegmentedModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.entity.MobEntity;
import net.minecraft.util.math.MathHelper;

/** Armored beetle and spider eater: body, head, lower jaw and legs (even = right side). */
public class CreatureModel<T extends MobEntity> extends SegmentedModel<T> {
    private final ModelRenderer body;
    private final ModelRenderer head;
    private final ModelRenderer jaw;
    private final ModelRenderer[] legs;
    private final boolean eater;

    public CreatureModel(boolean eater) {
        this.eater = eater;
        if (eater) {
            texWidth = 128;
            texHeight = 128;
            legs = new ModelRenderer[4];
            body = new ModelRenderer(this);
            body.setPos(0.0F, 15.0F, 0.0F);
            body.texOffs(0, 0).addBox(-6.0F, -5.0F, -8.0F, 12.0F, 9.0F, 14.0F);
            body.texOffs(52, 0).addBox(-5.0F, -4.0F, 6.0F, 10.0F, 7.0F, 7.0F);
            body.texOffs(36, 36).addBox(-3.0F, -2.0F, 13.0F, 6.0F, 4.0F, 6.0F);
            body.texOffs(60, 36).addBox(-1.0F, -11.0F, -6.0F, 2.0F, 6.0F, 3.0F);
            body.texOffs(64, 23).addBox(-2.0F, -13.0F, -1.0F, 4.0F, 8.0F, 3.0F);
            body.texOffs(70, 36).addBox(-1.0F, -11.0F, 4.0F, 2.0F, 6.0F, 3.0F);
            body.texOffs(66, 55).addBox(-1.0F, -8.0F, 9.0F, 2.0F, 4.0F, 2.0F);
            body.texOffs(74, 55).addBox(-1.0F, -6.0F, 15.0F, 2.0F, 4.0F, 2.0F);
            body.texOffs(0, 63).addBox(-8.0F, -4.0F, -3.0F, 2.0F, 2.0F, 2.0F);
            body.texOffs(8, 63).addBox(6.0F, -4.0F, -3.0F, 2.0F, 2.0F, 2.0F);
            body.texOffs(16, 63).addBox(-8.0F, -3.0F, 3.0F, 2.0F, 2.0F, 2.0F);
            body.texOffs(24, 63).addBox(6.0F, -3.0F, 3.0F, 2.0F, 2.0F, 2.0F);
            body.texOffs(32, 63).addBox(-6.0F, -7.0F, -5.0F, 2.0F, 2.0F, 2.0F);
            body.texOffs(40, 63).addBox(4.0F, -7.0F, -5.0F, 2.0F, 2.0F, 2.0F);
            head = new ModelRenderer(this);
            head.setPos(0.0F, 15.0F, -8.0F);
            head.texOffs(86, 0).addBox(-6.0F, -5.0F, -8.0F, 12.0F, 5.0F, 9.0F);
            head.texOffs(80, 36).addBox(-4.0F, 0.0F, -6.0F, 8.0F, 1.0F, 7.0F);
            head.texOffs(80, 63).addBox(-5.0F, 0.0F, -8.0F, 1.0F, 2.0F, 1.0F);
            head.texOffs(88, 63).addBox(-2.0F, 0.0F, -8.0F, 1.0F, 1.0F, 1.0F);
            head.texOffs(92, 63).addBox(1.0F, 0.0F, -8.0F, 1.0F, 1.0F, 1.0F);
            head.texOffs(84, 63).addBox(4.0F, 0.0F, -8.0F, 1.0F, 2.0F, 1.0F);
            head.texOffs(78, 23).addBox(-9.0F, -9.0F, -7.0F, 2.0F, 7.0F, 4.0F);
            head.texOffs(90, 23).addBox(7.0F, -9.0F, -7.0F, 2.0F, 7.0F, 4.0F);
            jaw = new ModelRenderer(this);
            jaw.setPos(0.0F, 16.0F, -8.0F);
            jaw.texOffs(0, 36).addBox(-5.0F, 1.0F, -7.0F, 10.0F, 3.0F, 8.0F);
            jaw.texOffs(96, 63).addBox(-5.0F, 0.0F, -7.0F, 1.0F, 1.0F, 1.0F);
            jaw.texOffs(100, 63).addBox(4.0F, 0.0F, -7.0F, 1.0F, 1.0F, 1.0F);
            legs[0] = new ModelRenderer(this);
            legs[0].setPos(-6.0F, 14.0F, -4.0F);
            legs[0].texOffs(0, 47).addBox(-8.0F, -3.0F, -2.0F, 9.0F, 4.0F, 4.0F);
            legs[0].texOffs(0, 23).addBox(-11.0F, -2.0F, -2.0F, 4.0F, 9.0F, 4.0F);
            legs[0].texOffs(26, 47).addBox(-12.0F, 7.0F, -3.0F, 5.0F, 3.0F, 5.0F);
            legs[0].texOffs(82, 55).addBox(-13.0F, 8.0F, -4.0F, 2.0F, 2.0F, 3.0F);
            legs[0].texOffs(48, 63).addBox(-10.0F, -5.0F, -1.0F, 2.0F, 2.0F, 2.0F);
            legs[1] = new ModelRenderer(this);
            legs[1].setPos(6.0F, 14.0F, -4.0F);
            legs[1].texOffs(46, 47).addBox(-1.0F, -3.0F, -2.0F, 9.0F, 4.0F, 4.0F);
            legs[1].texOffs(16, 23).addBox(7.0F, -2.0F, -2.0F, 4.0F, 9.0F, 4.0F);
            legs[1].texOffs(72, 47).addBox(7.0F, 7.0F, -3.0F, 5.0F, 3.0F, 5.0F);
            legs[1].texOffs(92, 55).addBox(11.0F, 8.0F, -4.0F, 2.0F, 2.0F, 3.0F);
            legs[1].texOffs(56, 63).addBox(8.0F, -5.0F, -1.0F, 2.0F, 2.0F, 2.0F);
            legs[2] = new ModelRenderer(this);
            legs[2].setPos(-6.0F, 14.0F, 7.0F);
            legs[2].texOffs(92, 47).addBox(-8.0F, -3.0F, -2.0F, 9.0F, 4.0F, 4.0F);
            legs[2].texOffs(32, 23).addBox(-11.0F, -2.0F, -2.0F, 4.0F, 9.0F, 4.0F);
            legs[2].texOffs(0, 55).addBox(-12.0F, 7.0F, -3.0F, 5.0F, 3.0F, 5.0F);
            legs[2].texOffs(102, 55).addBox(-13.0F, 8.0F, -4.0F, 2.0F, 2.0F, 3.0F);
            legs[2].texOffs(64, 63).addBox(-10.0F, -5.0F, -1.0F, 2.0F, 2.0F, 2.0F);
            legs[3] = new ModelRenderer(this);
            legs[3].setPos(6.0F, 14.0F, 7.0F);
            legs[3].texOffs(20, 55).addBox(-1.0F, -3.0F, -2.0F, 9.0F, 4.0F, 4.0F);
            legs[3].texOffs(48, 23).addBox(7.0F, -2.0F, -2.0F, 4.0F, 9.0F, 4.0F);
            legs[3].texOffs(46, 55).addBox(7.0F, 7.0F, -3.0F, 5.0F, 3.0F, 5.0F);
            legs[3].texOffs(112, 55).addBox(11.0F, 8.0F, -4.0F, 2.0F, 2.0F, 3.0F);
            legs[3].texOffs(72, 63).addBox(8.0F, -5.0F, -1.0F, 2.0F, 2.0F, 2.0F);
        } else {
            texWidth = 128;
            texHeight = 128;
            legs = new ModelRenderer[6];
            body = new ModelRenderer(this);
            body.setPos(0.0F, 16.0F, 0.0F);
            body.texOffs(0, 0).addBox(-7.0F, -6.0F, -6.0F, 14.0F, 7.0F, 15.0F);
            body.texOffs(0, 22).addBox(-5.0F, -9.0F, -4.0F, 10.0F, 3.0F, 11.0F);
            body.texOffs(58, 0).addBox(-5.0F, 1.0F, -5.0F, 10.0F, 3.0F, 13.0F);
            body.texOffs(68, 22).addBox(-2.0F, -13.0F, -2.0F, 4.0F, 4.0F, 4.0F);
            body.texOffs(40, 36).addBox(-5.0F, -11.0F, 2.0F, 2.0F, 3.0F, 2.0F);
            body.texOffs(48, 36).addBox(3.0F, -11.0F, 2.0F, 2.0F, 3.0F, 2.0F);
            body.texOffs(56, 36).addBox(-1.0F, -12.0F, 5.0F, 2.0F, 3.0F, 2.0F);
            head = new ModelRenderer(this);
            head.setPos(0.0F, 17.0F, -7.0F);
            head.texOffs(42, 22).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 6.0F, 5.0F);
            head.texOffs(84, 22).addBox(-1.0F, -9.0F, -4.0F, 2.0F, 5.0F, 2.0F);
            head.texOffs(16, 36).addBox(-5.0F, 0.0F, -7.0F, 2.0F, 2.0F, 4.0F);
            head.texOffs(28, 36).addBox(3.0F, 0.0F, -7.0F, 2.0F, 2.0F, 4.0F);
            jaw = new ModelRenderer(this);
            jaw.setPos(0.0F, 17.0F, -7.0F);
            legs[0] = new ModelRenderer(this);
            legs[0].setPos(-6.0F, 19.0F, -3.0F);
            legs[0].texOffs(64, 36).addBox(-7.0F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F);
            legs[0].texOffs(92, 22).addBox(-9.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F);
            legs[1] = new ModelRenderer(this);
            legs[1].setPos(6.0F, 19.0F, -3.0F);
            legs[1].texOffs(82, 36).addBox(0.0F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F);
            legs[1].texOffs(100, 22).addBox(7.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F);
            legs[2] = new ModelRenderer(this);
            legs[2].setPos(-6.0F, 19.0F, 2.0F);
            legs[2].texOffs(100, 36).addBox(-7.0F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F);
            legs[2].texOffs(108, 22).addBox(-9.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F);
            legs[3] = new ModelRenderer(this);
            legs[3].setPos(6.0F, 19.0F, 2.0F);
            legs[3].texOffs(0, 43).addBox(0.0F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F);
            legs[3].texOffs(116, 22).addBox(7.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F);
            legs[4] = new ModelRenderer(this);
            legs[4].setPos(-6.0F, 19.0F, 7.0F);
            legs[4].texOffs(18, 43).addBox(-7.0F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F);
            legs[4].texOffs(0, 36).addBox(-9.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F);
            legs[5] = new ModelRenderer(this);
            legs[5].setPos(6.0F, 19.0F, 7.0F);
            legs[5].texOffs(36, 43).addBox(0.0F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F);
            legs[5].texOffs(8, 36).addBox(7.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F);
        }
    }

    @Override
    public Iterable<ModelRenderer> parts() {
        ImmutableList.Builder<ModelRenderer> parts = ImmutableList.builder();
        return parts.add(body, head, jaw).add(legs).build();
    }

    @Override
    public void setupAnim(T mob, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        head.yRot = headYaw * ((float) Math.PI / 180.0F) * 0.5F;
        head.xRot = headPitch * ((float) Math.PI / 180.0F) * 0.3F;
        jaw.yRot = head.yRot;
        float bite = MathHelper.sin(attackTime * (float) Math.PI);
        float breath = MathHelper.sin(age * 0.09F);
        jaw.xRot = head.xRot + (eater ? 0.14F + breath * 0.07F + bite * 0.6F : 0.0F);
        head.xRot -= bite * 0.3F;
        body.zRot = MathHelper.cos(limbSwing * 0.7F) * limbSwingAmount * 0.04F;
        for (int i = 0; i < legs.length; i++) {
            float side = i % 2 == 0 ? 1.0F : -1.0F;
            // diagonal legs move together
            float phase = (i / 2 + i % 2) % 2 == 0 ? 0.0F : (float) Math.PI;
            float step = limbSwing * (eater ? 0.7F : 1.4F) + phase;
            legs[i].yRot = MathHelper.cos(step) * limbSwingAmount * 0.6F * side;
            legs[i].zRot = Math.max(0.0F, MathHelper.sin(step)) * limbSwingAmount * 0.45F * side;
        }
    }
}
