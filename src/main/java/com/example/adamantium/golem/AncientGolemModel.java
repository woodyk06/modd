package com.example.adamantium.golem;

import com.google.common.collect.ImmutableList;
import net.minecraft.client.renderer.entity.model.SegmentedModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;

/**
 * The Ancient Golem: a weathered shrine colossus, not a repainted vault golem. It is hunched
 * under a hump of raw crystal, wears a crystal crown, carries one oversized boulder shoulder
 * with a giant stone fist and a slimmer arm tipped with crystal claws, and its chest is a
 * rune-framed core instead of plate armour.
 */
public class AncientGolemModel<T extends AncientGolemEntity> extends SegmentedModel<T> {
    private final ModelRenderer body;
    private final ModelRenderer head;
    private final ModelRenderer rightArm;
    private final ModelRenderer leftArm;
    private final ModelRenderer rightLeg;
    private final ModelRenderer leftLeg;

    public AncientGolemModel() {
        texWidth = 256;
        texHeight = 256;

        // ---- body ----
        body = new ModelRenderer(this);
        body.setPos(0.0F, 8.0F, 0.0F);
        body.texOffs(0, 0).addBox(-6.0F, 0.0F, -4.0F, 12.0F, 4.0F, 8.0F);        // pelvis
        body.texOffs(41, 0).addBox(-7.0F, 3.0F, -5.0F, 14.0F, 2.0F, 10.0F);       // waist
        body.texOffs(90, 0).addBox(-11.0F, -11.0F, -6.0F, 22.0F, 14.0F, 12.0F);    // chest
        body.texOffs(159, 0).addBox(-7.0F, -14.0F, -5.0F, 14.0F, 3.0F, 10.0F);    // chestTop
        body.texOffs(208, 0).addBox(-8.0F, -17.0F, 1.0F, 16.0F, 7.0F, 7.0F);      // hump
        body.texOffs(0, 27).addBox(-6.0F, -11.0F, -7.0F, 12.0F, 3.0F, 1.0F);       // coreTop
        body.texOffs(27, 27).addBox(-6.0F, 0.0F, -7.0F, 12.0F, 3.0F, 1.0F);       // coreBottom
        body.texOffs(54, 27).addBox(-7.0F, -8.0F, -7.0F, 2.0F, 8.0F, 1.0F);       // corePostL
        body.texOffs(61, 27).addBox(5.0F, -8.0F, -7.0F, 2.0F, 8.0F, 1.0F);        // corePostR
        body.texOffs(68, 27).addBox(-5.0F, -8.0F, -6.8F, 10.0F, 8.0F, 1.0F);      // core
        body.texOffs(91, 27).addBox(11.0F, -7.0F, -3.0F, 1.0F, 10.0F, 6.0F);      // flankL
        body.texOffs(106, 27).addBox(-12.0F, -7.0F, -3.0F, 1.0F, 10.0F, 6.0F);    // flankR
        body.texOffs(121, 27).addBox(-1.0F, -9.0F, 6.0F, 2.0F, 14.0F, 1.0F);      // spine
        body.texOffs(128, 27).addBox(-6.0F, -23.0F, 3.0F, 2.0F, 6.0F, 2.0F);      // humpCrystalA
        body.texOffs(137, 27).addBox(-2.0F, -26.0F, 4.0F, 2.0F, 9.0F, 2.0F);      // humpCrystalB
        body.texOffs(146, 27).addBox(2.0F, -25.0F, 3.0F, 2.0F, 8.0F, 2.0F);       // humpCrystalC
        body.texOffs(155, 27).addBox(5.0F, -22.0F, 5.0F, 2.0F, 5.0F, 2.0F);       // humpCrystalD
        body.texOffs(164, 27).addBox(-4.0F, -20.0F, 7.0F, 2.0F, 4.0F, 2.0F);      // humpCrystalE
        body.texOffs(173, 27).addBox(1.0F, -19.0F, 7.0F, 2.0F, 3.0F, 2.0F);       // humpCrystalF
        body.texOffs(182, 27).addBox(-10.0F, -5.0F, 6.0F, 4.0F, 3.0F, 1.0F);      // mossShoulderL
        body.texOffs(193, 27).addBox(6.0F, -13.0F, -6.0F, 5.0F, 2.0F, 1.0F);      // mossShoulderR

        // ---- head: weathered skull under a cowl, crowned with crystal shards ----
        head = new ModelRenderer(this);
        head.setPos(0.0F, -14.0F, -5.0F);
        head.texOffs(206, 27).addBox(-5.0F, -8.0F, -5.0F, 10.0F, 8.0F, 8.0F);     // skull
        head.texOffs(0, 44).addBox(-6.0F, -10.0F, -6.0F, 12.0F, 3.0F, 10.0F);     // cowl
        head.texOffs(45, 44).addBox(-4.0F, -1.0F, -5.0F, 8.0F, 3.0F, 7.0F);       // jaw
        head.texOffs(76, 44).addBox(-6.0F, -8.0F, -6.0F, 12.0F, 1.0F, 1.0F);      // brow
        head.texOffs(103, 44).addBox(-3.0F, -6.0F, -5.2F, 2.0F, 2.0F, 1.0F);      // eyeL
        head.texOffs(110, 44).addBox(1.0F, -6.0F, -5.2F, 2.0F, 2.0F, 1.0F);       // eyeR
        head.texOffs(117, 44).addBox(-4.0F, -2.0F, -5.2F, 8.0F, 1.0F, 1.0F);      // mouth
        head.texOffs(136, 44).addBox(-1.0F, -16.0F, -4.0F, 2.0F, 7.0F, 2.0F);     // crownC
        head.texOffs(145, 44).addBox(-6.0F, -14.0F, -2.0F, 2.0F, 5.0F, 2.0F);     // crownL
        head.texOffs(154, 44).addBox(4.0F, -14.0F, -2.0F, 2.0F, 5.0F, 2.0F);      // crownR
        head.texOffs(163, 44).addBox(-5.0F, -13.0F, 1.0F, 2.0F, 5.0F, 2.0F);      // crownBL
        head.texOffs(172, 44).addBox(3.0F, -13.0F, 1.0F, 2.0F, 5.0F, 2.0F);       // crownBR
        head.texOffs(181, 44).addBox(-6.0F, -10.0F, -6.0F, 1.0F, 4.0F, 3.0F);     // hoodSlabL
        head.texOffs(190, 44).addBox(5.0F, -10.0F, -6.0F, 1.0F, 4.0F, 3.0F);      // hoodSlabR
        body.addChild(head);

        // ---- right arm: boulder shoulder, massive forearm and giant stone fist ----
        rightArm = new ModelRenderer(this);
        rightArm.setPos(-12.0F, -9.0F, 0.0F);
        rightArm.texOffs(199, 44).addBox(-7.0F, -6.0F, -6.0F, 10.0F, 9.0F, 12.0F); // boulder
        rightArm.texOffs(0, 66).addBox(-7.0F, 1.0F, -6.0F, 10.0F, 2.0F, 12.0F);    // boulderBand
        rightArm.texOffs(45, 66).addBox(-5.0F, 2.0F, -5.0F, 8.0F, 8.0F, 10.0F);    // upperR
        rightArm.texOffs(82, 66).addBox(-7.0F, 8.0F, -6.0F, 12.0F, 9.0F, 12.0F);   // forearmR
        rightArm.texOffs(131, 66).addBox(-7.0F, 13.0F, -6.4F, 12.0F, 1.0F, 1.0F);  // wristRune
        rightArm.texOffs(158, 66).addBox(-8.0F, 15.0F, -7.0F, 14.0F, 10.0F, 14.0F); // fistR
        rightArm.texOffs(215, 66).addBox(-8.0F, 19.0F, -8.0F, 3.0F, 4.0F, 2.0F);   // knuckle0
        rightArm.texOffs(226, 66).addBox(-4.0F, 19.0F, -8.0F, 3.0F, 5.0F, 2.0F);   // knuckle1
        rightArm.texOffs(237, 66).addBox(0.0F, 19.0F, -8.0F, 3.0F, 4.0F, 2.0F);    // knuckle2
        rightArm.texOffs(0, 91).addBox(4.0F, 19.0F, -8.0F, 3.0F, 5.0F, 2.0F);      // knuckle3
        rightArm.texOffs(11, 91).addBox(-3.0F, 15.0F, -7.4F, 6.0F, 3.0F, 1.0F);    // fistRune
        rightArm.texOffs(26, 91).addBox(-5.0F, -9.0F, -1.0F, 2.0F, 3.0F, 2.0F);    // armCrystalA
        rightArm.texOffs(35, 91).addBox(-2.0F, -11.0F, -2.0F, 2.0F, 5.0F, 2.0F);   // armCrystalB
        rightArm.texOffs(44, 91).addBox(0.0F, -9.0F, 2.0F, 2.0F, 3.0F, 2.0F);      // armCrystalC
        rightArm.texOffs(53, 91).addBox(-8.0F, 9.0F, -2.0F, 1.0F, 4.0F, 3.0F);     // armCrystalD
        rightArm.texOffs(62, 91).addBox(-8.0F, 11.0F, 1.0F, 2.0F, 3.0F, 2.0F);     // armCrystalE
        body.addChild(rightArm);

        // ---- left arm: slimmer, ending in crystal claws ----
        leftArm = new ModelRenderer(this);
        leftArm.setPos(12.0F, -9.0F, 0.0F);
        leftArm.texOffs(71, 91).addBox(0.0F, -5.0F, -5.0F, 8.0F, 6.0F, 10.0F);     // shoulderL
        leftArm.texOffs(108, 91).addBox(-2.0F, 1.0F, -4.0F, 6.0F, 7.0F, 8.0F);     // upperL
        leftArm.texOffs(137, 91).addBox(-1.0F, 7.0F, -4.0F, 7.0F, 8.0F, 8.0F);     // forearmL
        leftArm.texOffs(168, 91).addBox(-1.0F, 12.0F, -4.4F, 7.0F, 1.0F, 1.0F);    // wristRuneL
        leftArm.texOffs(185, 91).addBox(-1.0F, 14.0F, -5.0F, 7.0F, 4.0F, 9.0F);    // palmL
        leftArm.texOffs(218, 91).addBox(0.0F, 18.0F, -5.0F, 2.0F, 6.0F, 1.0F);     // claw0
        leftArm.texOffs(225, 91).addBox(2.0F, 18.0F, -6.0F, 2.0F, 5.0F, 1.0F);     // claw1
        leftArm.texOffs(232, 91).addBox(5.0F, 18.0F, -5.0F, 2.0F, 4.0F, 1.0F);     // claw2
        leftArm.texOffs(239, 91).addBox(6.0F, 16.0F, -2.0F, 1.0F, 4.0F, 2.0F);     // thumb
        leftArm.texOffs(246, 91).addBox(1.0F, -8.0F, -3.0F, 2.0F, 4.0F, 2.0F);     // armCrystalL1
        leftArm.texOffs(0, 108).addBox(5.0F, -8.0F, 1.0F, 2.0F, 3.0F, 2.0F);       // armCrystalL2
        leftArm.texOffs(9, 108).addBox(3.0F, -7.0F, 3.0F, 2.0F, 2.0F, 2.0F);       // armCrystalL3
        body.addChild(leftArm);

        // ---- legs: stump-thick pillars with rune-carved feet ----
        rightLeg = new ModelRenderer(this);
        rightLeg.setPos(-6.0F, 11.0F, 0.0F);
        rightLeg.texOffs(18, 108).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 6.0F, 8.0F);    // thighR
        rightLeg.texOffs(51, 108).addBox(-5.0F, 5.0F, -5.0F, 10.0F, 2.0F, 10.0F);  // kneeR
        rightLeg.texOffs(92, 108).addBox(-4.0F, 7.0F, -4.0F, 8.0F, 5.0F, 8.0F);    // shinR
        rightLeg.texOffs(125, 108).addBox(-5.0F, 10.0F, -6.0F, 10.0F, 3.0F, 11.0F); // footR
        rightLeg.texOffs(168, 108).addBox(-5.0F, 10.0F, -6.4F, 10.0F, 2.0F, 1.0F); // footRuneR
        leftLeg = new ModelRenderer(this);
        leftLeg.setPos(6.0F, 11.0F, 0.0F);
        leftLeg.texOffs(18, 108).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 6.0F, 8.0F);     // thighL
        leftLeg.texOffs(51, 108).addBox(-5.0F, 5.0F, -5.0F, 10.0F, 2.0F, 10.0F);   // kneeL
        leftLeg.texOffs(92, 108).addBox(-4.0F, 7.0F, -4.0F, 8.0F, 5.0F, 8.0F);     // shinL
        leftLeg.texOffs(125, 108).addBox(-5.0F, 10.0F, -6.0F, 10.0F, 3.0F, 11.0F); // footL
        leftLeg.texOffs(168, 108).addBox(-5.0F, 10.0F, -6.4F, 10.0F, 2.0F, 1.0F);  // footRuneL
    }

    @Override
    public Iterable<ModelRenderer> parts() {
        // head and arms are children of body, so they are drawn through it and must not be listed again
        return ImmutableList.of(body, rightLeg, leftLeg);
    }

    @Override
    public void setupAnim(T golem, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        float walk = MathHelper.cos(limbSwing * 0.5F) * Math.min(1.0F, limbSwingAmount);
        float breath = MathHelper.sin(age * 0.05F);

        // slow, heavy, hunched gait: the torso tips forward and the head stays level
        body.xRot = 0.13F + breath * 0.018F + walk * 0.02F;
        body.zRot = walk * 0.05F;
        body.yRot = 0.0F;
        head.yRot = headYaw * ((float) Math.PI / 180.0F) * 0.55F;
        head.xRot = headPitch * ((float) Math.PI / 180.0F) * 0.45F - 0.1F + breath * 0.015F;
        head.zRot = MathHelper.sin(age * 0.03F) * 0.02F;

        rightLeg.xRot = walk * 0.75F;
        leftLeg.xRot = -walk * 0.75F;
        rightLeg.y = 11.0F - Math.max(0.0F, walk) * 0.8F;
        leftLeg.y = 11.0F - Math.max(0.0F, -walk) * 0.8F;

        rightArm.zRot = 0.06F + breath * 0.02F;
        leftArm.zRot = -0.05F - breath * 0.025F;
        rightArm.yRot = 0.0F;
        leftArm.yRot = 0.0F;

        if (golem.getThrowTicks() > 0) {
            // the boulder arm winds back and hurls a crystal bolt
            float t = 1.0F - golem.getThrowTicks() / 20.0F;
            rightArm.xRot = t < 0.4F ? -2.7F * (t / 0.4F) : -2.7F + 2.7F * ((t - 0.4F) / 0.6F);
            rightArm.zRot = 0.06F - 0.2F * MathHelper.sin(t * (float) Math.PI);
            leftArm.xRot = 0.35F;
        } else if (golem.getAttackTicks() > 0) {
            // both arms rise, then the boulder fist slams down
            float t = golem.getAttackTicks() / 14.0F;
            float raise = t > 0.45F ? -2.4F * (1.0F - t) / 0.55F : -2.4F * t / 0.45F;
            rightArm.xRot = raise;
            leftArm.xRot = raise * 0.85F;
            body.xRot += 0.13F * Math.abs(raise) / 2.4F;
        } else {
            rightArm.xRot = -walk * 0.45F - 0.08F + breath * 0.02F;
            leftArm.xRot = walk * 0.6F - 0.05F - breath * 0.02F;
        }
    }
}
