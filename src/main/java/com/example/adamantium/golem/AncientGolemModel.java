package com.example.adamantium.golem;

import com.google.common.collect.ImmutableList;
import net.minecraft.client.renderer.entity.model.SegmentedModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;

/**
 * The Ancient Golem: a weathered shrine colossus, not a repainted vault golem. It is a head taller
 * and half again as broad as the vault golem: a cracked chest of rune-framed crystal, a hump of raw
 * crystal shards with a crystal crown, one boulder shoulder ending in a knuckle-walking fist and a
 * slimmer clawed arm. Its face is carved to intimidate: slanted blazing eyes under heavy frowning
 * stone brows, a dark nasal ridge and a jagged fanged maw. The model's feet rest at y = 28 instead
 * of vanilla y = 24, so the renderer lifts it by 0.25 blocks before scaling.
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
        body.setPos(0.0F, 12.0F, 0.0F);
        body.texOffs(0, 0).addBox(-7.0F, 0.0F, -5.0F, 14.0F, 5.0F, 10.0F);          // pelvis
        body.texOffs(49, 0).addBox(-8.0F, 4.0F, -6.0F, 16.0F, 3.0F, 12.0F);         // waist
        body.texOffs(106, 0).addBox(-13.0F, -13.0F, -7.0F, 26.0F, 16.0F, 14.0F);    // chest
        body.texOffs(187, 0).addBox(-9.0F, -17.0F, -6.0F, 18.0F, 4.0F, 12.0F);      // chestTop
        body.texOffs(0, 31).addBox(-10.0F, -22.0F, 0.0F, 20.0F, 8.0F, 9.0F);        // hump
        body.texOffs(59, 31).addBox(-8.0F, -13.0F, -8.0F, 16.0F, 3.0F, 1.0F);       // coreTop
        body.texOffs(94, 31).addBox(-8.0F, -1.0F, -8.0F, 16.0F, 4.0F, 1.0F);        // coreBottom
        body.texOffs(129, 31).addBox(-9.0F, -10.0F, -8.0F, 2.0F, 9.0F, 1.0F);       // corePostL
        body.texOffs(136, 31).addBox(7.0F, -10.0F, -8.0F, 2.0F, 9.0F, 1.0F);        // corePostR
        body.texOffs(143, 31).addBox(-7.0F, -10.0F, -7.8F, 14.0F, 9.0F, 1.0F);      // core
        body.texOffs(174, 31).addBox(-1.0F, -10.0F, -8.3F, 2.0F, 9.0F, 1.0F);       // coreBarV
        body.texOffs(181, 31).addBox(-7.0F, -6.0F, -8.3F, 14.0F, 2.0F, 1.0F);       // coreBarH
        body.texOffs(212, 31).addBox(13.0F, -9.0F, -4.0F, 1.0F, 12.0F, 8.0F);       // flankL
        body.texOffs(212, 31).addBox(-14.0F, -9.0F, -4.0F, 1.0F, 12.0F, 8.0F);      // flankR
        body.texOffs(231, 31).addBox(-1.0F, -11.0F, 7.0F, 2.0F, 17.0F, 1.0F);       // spine
        body.texOffs(238, 31).addBox(-8.0F, -28.0F, 2.0F, 3.0F, 7.0F, 3.0F);        // humpCrystalA
        body.texOffs(0, 52).addBox(-2.0F, -33.0F, 3.0F, 3.0F, 12.0F, 3.0F);         // humpCrystalB
        body.texOffs(13, 52).addBox(3.0F, -31.0F, 2.0F, 3.0F, 10.0F, 3.0F);         // humpCrystalC
        body.texOffs(26, 52).addBox(7.0F, -27.0F, 5.0F, 2.0F, 6.0F, 2.0F);          // humpCrystalD
        body.texOffs(35, 52).addBox(-5.0F, -26.0F, 7.0F, 2.0F, 5.0F, 2.0F);         // humpCrystalE
        body.texOffs(44, 52).addBox(1.0F, -25.0F, 8.0F, 2.0F, 4.0F, 2.0F);          // humpCrystalF
        body.texOffs(53, 52).addBox(-10.0F, -24.0F, 6.0F, 2.0F, 4.0F, 2.0F);        // humpCrystalG
        body.texOffs(62, 52).addBox(-12.0F, -6.0F, 7.0F, 5.0F, 4.0F, 1.0F);         // mossShoulderL
        body.texOffs(75, 52).addBox(7.0F, -16.0F, -8.0F, 5.0F, 2.0F, 1.0F);         // mossShoulderR

        // ---- head: jutting weathered skull under a heavy cowl, crowned with crystal shards ----
        head = new ModelRenderer(this);
        head.setPos(0.0F, -18.0F, -7.0F); // pivot 0, -6, -7 in model space
        head.texOffs(88, 52).addBox(-6.0F, -10.0F, -7.0F, 12.0F, 10.0F, 10.0F);    // skull
        head.texOffs(133, 52).addBox(-8.0F, -14.0F, -8.0F, 16.0F, 4.0F, 13.0F);     // cowl
        head.texOffs(192, 52).addBox(-5.0F, 0.0F, -7.0F, 10.0F, 4.0F, 9.0F);        // jaw
        head.texOffs(231, 52).addBox(-8.0F, -8.2F, -8.2F, 6.0F, 1.0F, 1.0F);        // browSlabL
        head.texOffs(231, 52).addBox(2.0F, -8.2F, -8.2F, 6.0F, 1.0F, 1.0F);         // browSlabR
        head.texOffs(246, 52).addBox(-5.0F, -7.2F, -8.4F, 3.0F, 1.0F, 1.0F);        // browFrownL
        head.texOffs(246, 52).addBox(2.0F, -7.2F, -8.4F, 3.0F, 1.0F, 1.0F);         // browFrownR
        head.texOffs(0, 73).addBox(-1.0F, -7.6F, -8.6F, 2.0F, 2.0F, 1.0F);          // browBridge
        head.texOffs(7, 73).addBox(-6.0F, -7.0F, -7.6F, 1.0F, 1.0F, 1.0F);          // eyeTopL
        head.texOffs(7, 73).addBox(5.0F, -7.0F, -7.6F, 1.0F, 1.0F, 1.0F);           // eyeTopR
        head.texOffs(12, 73).addBox(-6.0F, -6.0F, -7.6F, 3.0F, 1.0F, 1.0F);         // eyeBotL
        head.texOffs(12, 73).addBox(3.0F, -6.0F, -7.6F, 3.0F, 1.0F, 1.0F);          // eyeBotR
        head.texOffs(21, 73).addBox(-1.0F, -6.0F, -8.4F, 2.0F, 5.0F, 1.0F);         // nasal
        head.texOffs(28, 73).addBox(-7.0F, -5.0F, -8.0F, 1.0F, 4.0F, 1.0F);         // cheekL
        head.texOffs(28, 73).addBox(6.0F, -5.0F, -8.0F, 1.0F, 4.0F, 1.0F);          // cheekR
        head.texOffs(33, 73).addBox(-5.0F, 1.0F, -7.8F, 10.0F, 2.0F, 1.0F);         // maw
        head.texOffs(56, 73).addBox(-4.0F, 0.6F, -8.2F, 1.0F, 2.0F, 1.0F);          // fangOuterL
        head.texOffs(56, 73).addBox(3.0F, 0.6F, -8.2F, 1.0F, 2.0F, 1.0F);           // fangOuterR
        head.texOffs(61, 73).addBox(-0.5F, 1.0F, -8.2F, 1.0F, 2.0F, 1.0F);          // fangMid
        head.texOffs(66, 73).addBox(-3.0F, 1.2F, -8.2F, 1.0F, 2.0F, 1.0F);          // fangLowerL
        head.texOffs(66, 73).addBox(2.0F, 1.2F, -8.2F, 1.0F, 2.0F, 1.0F);           // fangLowerR
        head.texOffs(71, 73).addBox(-2.0F, -27.0F, -5.0F, 4.0F, 13.0F, 4.0F);       // crownC
        head.texOffs(88, 73).addBox(-8.0F, -22.0F, -3.0F, 3.0F, 8.0F, 3.0F);        // crownL
        head.texOffs(88, 73).addBox(5.0F, -22.0F, -3.0F, 3.0F, 8.0F, 3.0F);         // crownR
        head.texOffs(101, 73).addBox(-6.0F, -20.0F, 1.0F, 2.0F, 6.0F, 2.0F);        // crownBL
        head.texOffs(101, 73).addBox(4.0F, -20.0F, 1.0F, 2.0F, 6.0F, 2.0F);         // crownBR
        head.texOffs(110, 73).addBox(-5.0F, -19.0F, -6.0F, 2.0F, 5.0F, 2.0F);       // crownMidL
        head.texOffs(110, 73).addBox(3.0F, -19.0F, -6.0F, 2.0F, 5.0F, 2.0F);        // crownMidR
        body.addChild(head);

        // ---- right arm: boulder shoulder, massive forearm and a giant fist that walks on its knuckles ----
        rightArm = new ModelRenderer(this);
        rightArm.setPos(-15.0F, -12.0F, 0.0F); // pivot -15, 0, 0 in model space
        rightArm.texOffs(119, 73).addBox(-9.0F, -8.0F, -8.0F, 14.0F, 11.0F, 16.0F); // boulder
        rightArm.texOffs(180, 73).addBox(-9.0F, 2.0F, -8.0F, 14.0F, 3.0F, 16.0F);   // boulderBand
        rightArm.texOffs(0, 101).addBox(-7.0F, 4.0F, -6.0F, 10.0F, 8.0F, 12.0F);    // upperR
        rightArm.texOffs(45, 101).addBox(-9.0F, 10.0F, -7.0F, 15.0F, 9.0F, 14.0F);   // forearmR
        rightArm.texOffs(104, 101).addBox(-9.0F, 15.0F, -7.4F, 15.0F, 1.0F, 1.0F);   // wristRuneR
        rightArm.texOffs(137, 101).addBox(-10.0F, 17.0F, -8.0F, 17.0F, 11.0F, 16.0F); // fistR
        rightArm.texOffs(204, 101).addBox(-10.0F, 22.0F, -9.0F, 3.0F, 5.0F, 2.0F);   // knuckle0
        rightArm.texOffs(215, 101).addBox(-6.0F, 22.0F, -9.0F, 4.0F, 6.0F, 2.0F);    // knuckle1
        rightArm.texOffs(228, 101).addBox(-1.0F, 22.0F, -9.0F, 4.0F, 5.0F, 2.0F);    // knuckle2
        rightArm.texOffs(215, 101).addBox(3.0F, 22.0F, -9.0F, 4.0F, 6.0F, 2.0F);     // knuckle3
        rightArm.texOffs(0, 129).addBox(-4.0F, 19.0F, -8.4F, 8.0F, 3.0F, 1.0F);      // fistRune
        rightArm.texOffs(19, 129).addBox(-6.0F, -12.0F, -2.0F, 3.0F, 4.0F, 3.0F);    // armCrystalA
        rightArm.texOffs(238, 31).addBox(-1.0F, -15.0F, -1.0F, 3.0F, 7.0F, 3.0F);    // armCrystalB
        rightArm.texOffs(44, 52).addBox(3.0F, -12.0F, 2.0F, 2.0F, 4.0F, 2.0F);       // armCrystalC
        rightArm.texOffs(32, 129).addBox(-10.0F, 11.0F, -3.0F, 1.0F, 5.0F, 3.0F);    // armCrystalD
        rightArm.texOffs(44, 52).addBox(-10.0F, 13.0F, 2.0F, 2.0F, 4.0F, 2.0F);      // armCrystalE
        body.addChild(rightArm);

        // ---- left arm: slimmer, lifted so its long crystal claws just brush the ground ----
        leftArm = new ModelRenderer(this);
        leftArm.setPos(14.0F, -15.0F, 0.0F); // pivot 14, -3, 0 in model space
        leftArm.texOffs(41, 129).addBox(0.0F, -7.0F, -6.0F, 11.0F, 8.0F, 12.0F);    // shoulderL
        leftArm.texOffs(88, 129).addBox(-2.0F, 1.0F, -5.0F, 8.0F, 8.0F, 10.0F);      // upperL
        leftArm.texOffs(125, 129).addBox(-1.0F, 9.0F, -5.0F, 9.0F, 9.0F, 10.0F);     // forearmL
        leftArm.texOffs(164, 129).addBox(-1.0F, 15.0F, -5.4F, 9.0F, 1.0F, 1.0F);     // wristRuneL
        leftArm.texOffs(185, 129).addBox(-1.0F, 18.0F, -6.0F, 9.0F, 5.0F, 11.0F);    // palmL
        leftArm.texOffs(226, 129).addBox(0.0F, 23.0F, -6.0F, 2.0F, 8.0F, 1.0F);      // claw0
        leftArm.texOffs(233, 129).addBox(3.0F, 23.0F, -7.0F, 2.0F, 7.0F, 1.0F);      // claw1
        leftArm.texOffs(240, 129).addBox(6.0F, 24.0F, -6.0F, 2.0F, 6.0F, 1.0F);      // claw2
        leftArm.texOffs(247, 129).addBox(8.0F, 20.0F, -3.0F, 2.0F, 5.0F, 2.0F);      // thumb
        leftArm.texOffs(0, 150).addBox(1.0F, -11.0F, -3.0F, 2.0F, 4.0F, 2.0F);       // armCrystalL1
        leftArm.texOffs(9, 150).addBox(6.0F, -10.0F, 1.0F, 2.0F, 3.0F, 2.0F);        // armCrystalL2
        leftArm.texOffs(18, 150).addBox(9.0F, -9.0F, 3.0F, 2.0F, 2.0F, 2.0F);        // armCrystalL3
        body.addChild(leftArm);

        // ---- legs: tree-trunk pillars with rune-carved feet ----
        rightLeg = new ModelRenderer(this);
        rightLeg.setPos(-7.0F, 10.0F, 0.0F);
        rightLeg.texOffs(27, 150).addBox(-5.0F, 0.0F, -5.0F, 10.0F, 7.0F, 10.0F);    // thighR
        rightLeg.texOffs(68, 150).addBox(-6.0F, 6.0F, -6.0F, 12.0F, 3.0F, 12.0F);    // kneeR
        rightLeg.texOffs(117, 150).addBox(-5.0F, 9.0F, -5.0F, 10.0F, 6.0F, 10.0F);   // shinR
        rightLeg.texOffs(158, 150).addBox(-6.0F, 14.0F, -8.0F, 12.0F, 4.0F, 15.0F);  // footR
        rightLeg.texOffs(213, 150).addBox(-6.0F, 14.0F, -8.4F, 12.0F, 2.0F, 1.0F);   // footRuneR
        leftLeg = new ModelRenderer(this);
        leftLeg.setPos(7.0F, 10.0F, 0.0F);
        leftLeg.texOffs(27, 150).addBox(-5.0F, 0.0F, -5.0F, 10.0F, 7.0F, 10.0F);     // thighL
        leftLeg.texOffs(68, 150).addBox(-6.0F, 6.0F, -6.0F, 12.0F, 3.0F, 12.0F);     // kneeL
        leftLeg.texOffs(117, 150).addBox(-5.0F, 9.0F, -5.0F, 10.0F, 6.0F, 10.0F);    // shinL
        leftLeg.texOffs(158, 150).addBox(-6.0F, 14.0F, -8.0F, 12.0F, 4.0F, 15.0F);   // footL
        leftLeg.texOffs(213, 150).addBox(-6.0F, 14.0F, -8.4F, 12.0F, 2.0F, 1.0F);    // footRuneL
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
        rightLeg.y = 10.0F - Math.max(0.0F, walk) * 0.8F;
        leftLeg.y = 10.0F - Math.max(0.0F, -walk) * 0.8F;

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
