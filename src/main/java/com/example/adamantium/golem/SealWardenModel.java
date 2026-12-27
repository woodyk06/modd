package com.example.adamantium.golem;

import com.google.common.collect.ImmutableList;
import net.minecraft.client.renderer.entity.model.SegmentedModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;

/**
 * The Seal Warden's own body: a tall, narrow knight of the seal, not a repainted golem. He wears dark
 * iron plate over chain mail with bronze trim: a horned great-helm with a glowing amber visor, a high
 * gorget and collar, layered pauldrons stamped with amber seals, a long tabard, a round buckler bound
 * to his left arm and the Sealbreaker maul in his right hand. Feet rest at y = 28 instead of vanilla
 * y = 24, so the renderer lifts the model before scaling.
 */
public class SealWardenModel<T extends SealWardenEntity> extends SegmentedModel<T> {
    private final ModelRenderer body;
    private final ModelRenderer head;
    private final ModelRenderer rightArm;
    private final ModelRenderer leftArm;
    private final ModelRenderer rightLeg;
    private final ModelRenderer leftLeg;

    public SealWardenModel() {
        texWidth = 256;
        texHeight = 256;

        // ---- body (pivot 0, 12, 0) ----
        body = new ModelRenderer(this);
        body.setPos(0.0F, 12.0F, 0.0F);
        body.texOffs(0, 0).addBox(-5.0F, 0.0F, -4.0F, 10.0F, 5.0F, 8.0F);           // pelvis
        body.texOffs(37, 0).addBox(-6.0F, 2.0F, -5.0F, 12.0F, 2.0F, 10.0F);          // belt
        body.texOffs(62, 0).addBox(-4.0F, 2.0F, -5.6F, 8.0F, 14.0F, 1.0F);           // tabardFront
        body.texOffs(81, 0).addBox(-4.0F, 2.0F, 4.6F, 8.0F, 12.0F, 1.0F);            // tabardBack
        body.texOffs(0, 18).addBox(-6.0F, -4.0F, -4.0F, 12.0F, 4.0F, 8.0F);          // waist
        body.texOffs(42, 18).addBox(-8.0F, -16.0F, -5.0F, 16.0F, 12.0F, 10.0F);      // chest
        body.texOffs(86, 18).addBox(-7.0F, -15.0F, -6.0F, 14.0F, 10.0F, 1.0F);       // chestPlateFront
        body.texOffs(117, 18).addBox(-3.0F, -13.0F, -6.6F, 6.0F, 6.0F, 1.0F);        // seal
        body.texOffs(132, 18).addBox(-5.0F, -14.0F, -6.3F, 10.0F, 1.0F, 1.0F);       // sealFrameTop
        body.texOffs(132, 18).addBox(-5.0F, -7.0F, -6.3F, 10.0F, 1.0F, 1.0F);        // sealFrameBottom
        body.texOffs(155, 18).addBox(-5.0F, -13.0F, -6.3F, 1.0F, 6.0F, 1.0F);        // sealFrameL
        body.texOffs(155, 18).addBox(4.0F, -13.0F, -6.3F, 1.0F, 6.0F, 1.0F);         // sealFrameR
        body.texOffs(164, 18).addBox(-6.0F, -19.0F, -4.0F, 12.0F, 3.0F, 8.0F);       // gorget
        body.texOffs(209, 18).addBox(-9.0F, -23.0F, -4.0F, 3.0F, 4.0F, 8.0F);        // collarL
        body.texOffs(209, 18).addBox(6.0F, -23.0F, -4.0F, 3.0F, 4.0F, 8.0F);         // collarR
        body.texOffs(0, 37).addBox(-1.0F, -15.0F, 5.0F, 2.0F, 12.0F, 1.0F);          // backSpine
        body.texOffs(9, 37).addBox(-4.0F, -14.0F, 5.2F, 8.0F, 8.0F, 1.0F);           // backSeal
        body.texOffs(31, 37).addBox(-2.0F, -11.0F, 5.6F, 4.0F, 3.0F, 1.0F);          // backSealCore

        // ---- head (pivot 0, -17, 0 rel body) ----
        head = new ModelRenderer(this);
        head.setPos(0.0F, -17.0F, 0.0F);
        head.texOffs(44, 37).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 3.0F, 6.0F);           // neck
        head.texOffs(69, 37).addBox(-5.0F, -9.0F, -5.0F, 10.0F, 9.0F, 10.0F);        // helm
        head.texOffs(111, 37).addBox(-6.0F, -11.0F, -6.0F, 12.0F, 2.0F, 12.0F);      // helmTop
        head.texOffs(161, 37).addBox(-1.0F, -15.0F, -3.0F, 2.0F, 4.0F, 6.0F);        // helmCrest
        head.texOffs(0, 53).addBox(-6.0F, -9.5F, -6.0F, 12.0F, 1.5F, 1.0F);          // brow
        head.texOffs(27, 53).addBox(-4.0F, -8.0F, -5.7F, 3.0F, 1.5F, 0.9F);          // eyeL
        head.texOffs(27, 53).addBox(1.0F, -8.0F, -5.7F, 3.0F, 1.5F, 0.9F);           // eyeR
        head.texOffs(38, 53).addBox(-1.0F, -8.0F, -5.7F, 2.0F, 4.0F, 0.9F);          // visorStem
        head.texOffs(46, 53).addBox(-5.0F, -4.0F, -5.4F, 10.0F, 1.0F, 1.0F);         // jawGuard
        head.texOffs(69, 53).addBox(-8.0F, -8.0F, -1.0F, 3.0F, 6.0F, 3.0F);          // hornL
        head.texOffs(69, 53).addBox(5.0F, -8.0F, -1.0F, 3.0F, 6.0F, 3.0F);           // hornR
        head.texOffs(83, 53).addBox(-9.0F, -13.0F, -1.5F, 2.0F, 5.0F, 2.0F);         // hornTipL
        head.texOffs(83, 53).addBox(7.0F, -13.0F, -1.5F, 2.0F, 5.0F, 2.0F);          // hornTipR
        head.texOffs(93, 53).addBox(-1.5F, -13.5F, -6.2F, 3.0F, 3.0F, 1.0F);         // crestGem
        body.addChild(head);

        // ---- right arm (pivot -11, -14, 0 rel body): Sealbreaker maul ----
        rightArm = new ModelRenderer(this);
        rightArm.setPos(-11.0F, -14.0F, 0.0F);
        rightArm.texOffs(101, 53).addBox(-5.0F, -4.0F, -5.0F, 9.0F, 5.0F, 10.0F);    // pauldronR
        rightArm.texOffs(145, 53).addBox(-5.5F, 0.0F, -5.5F, 10.0F, 2.0F, 11.0F);    // pauldronTrimR
        rightArm.texOffs(178, 53).addBox(-1.0F, -3.0F, -5.7F, 3.0F, 3.0F, 0.9F);     // pauldronSealR
        rightArm.texOffs(188, 53).addBox(-4.0F, 2.0F, -4.0F, 7.0F, 8.0F, 8.0F);      // upperR
        rightArm.texOffs(219, 53).addBox(-4.5F, 9.0F, -4.5F, 8.0F, 3.0F, 9.0F);      // elbowR
        rightArm.texOffs(0, 72).addBox(-5.0F, 11.0F, -5.0F, 9.0F, 8.0F, 9.0F);       // forearmR
        rightArm.texOffs(38, 72).addBox(-5.0F, 13.0F, -5.6F, 9.0F, 1.0F, 1.0F);      // runeBandR
        rightArm.texOffs(57, 72).addBox(-5.5F, 18.0F, -5.5F, 10.0F, 6.0F, 10.0F);    // gauntletR
        rightArm.texOffs(98, 72).addBox(-5.5F, 21.0F, -6.2F, 10.0F, 2.0F, 1.0F);    // knuckleR
        rightArm.texOffs(119, 72).addBox(-1.0F, 4.0F, -1.0F, 2.0F, 26.0F, 2.0F);     // maulHaft
        rightArm.texOffs(129, 72).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 7.0F, 6.0F);      // maulHead
        rightArm.texOffs(158, 72).addBox(-4.5F, 2.0F, -3.5F, 9.0F, 2.0F, 7.0F);      // maulBand
        rightArm.texOffs(191, 72).addBox(-2.0F, 1.0F, -3.6F, 4.0F, 4.0F, 1.0F);      // maulCore
        body.addChild(rightArm);

        // ---- left arm (pivot 11, -14, 0 rel body): round seal buckler ----
        leftArm = new ModelRenderer(this);
        leftArm.setPos(11.0F, -14.0F, 0.0F);
        leftArm.texOffs(101, 53).addBox(-4.0F, -4.0F, -5.0F, 9.0F, 5.0F, 10.0F);     // pauldronL
        leftArm.texOffs(145, 53).addBox(-4.5F, 0.0F, -5.5F, 10.0F, 2.0F, 11.0F);     // pauldronTrimL
        leftArm.texOffs(202, 72).addBox(0.0F, -3.0F, -5.7F, 3.0F, 3.0F, 0.9F);       // pauldronSealL
        leftArm.texOffs(188, 53).addBox(-3.0F, 2.0F, -4.0F, 7.0F, 8.0F, 8.0F);       // upperL
        leftArm.texOffs(219, 53).addBox(-3.5F, 9.0F, -4.5F, 8.0F, 3.0F, 9.0F);       // elbowL
        leftArm.texOffs(0, 72).addBox(-4.0F, 11.0F, -5.0F, 9.0F, 8.0F, 9.0F);        // forearmL
        leftArm.texOffs(38, 72).addBox(-4.0F, 13.0F, -5.6F, 9.0F, 1.0F, 1.0F);       // runeBandL
        leftArm.texOffs(210, 72).addBox(-4.5F, 18.0F, -5.5F, 10.0F, 6.0F, 10.0F);    // gauntletL
        leftArm.texOffs(98, 72).addBox(-4.5F, 21.0F, -6.2F, 10.0F, 2.0F, 1.0F);      // knuckleL
        leftArm.texOffs(0, 99).addBox(-7.0F, 10.0F, -7.0F, 12.0F, 12.0F, 2.0F);      // buckler
        leftArm.texOffs(30, 99).addBox(-7.0F, 9.0F, -7.5F, 12.0F, 1.0F, 2.0F);       // bucklerRimTop
        leftArm.texOffs(30, 99).addBox(-7.0F, 21.0F, -7.5F, 12.0F, 1.0F, 2.0F);      // bucklerRimBottom
        leftArm.texOffs(0, 99).addBox(-8.0F, 10.0F, -7.5F, 1.0F, 12.0F, 2.0F);       // bucklerRimL
        leftArm.texOffs(0, 99).addBox(5.0F, 10.0F, -7.5F, 1.0F, 12.0F, 2.0F);        // bucklerRimR
        leftArm.texOffs(50, 99).addBox(-3.0F, 14.0F, -7.8F, 6.0F, 5.0F, 1.0F);       // bucklerBoss
        body.addChild(leftArm);

        // ---- legs (pivots -5, 10, 0 and 5, 10, 0) ----
        rightLeg = new ModelRenderer(this);
        rightLeg.setPos(-5.0F, 10.0F, 0.0F);
        rightLeg.texOffs(65, 99).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 7.0F, 8.0F);       // thighR
        rightLeg.texOffs(106, 99).addBox(-5.0F, -2.0F, -5.0F, 10.0F, 5.0F, 10.0F);   // tassetR
        rightLeg.texOffs(147, 99).addBox(-2.0F, -1.0F, -5.5F, 4.0F, 3.0F, 1.0F);     // tassetSealR
        rightLeg.texOffs(158, 99).addBox(-4.5F, 6.0F, -5.0F, 9.0F, 3.0F, 10.0F);     // kneeR
        rightLeg.texOffs(200, 99).addBox(-2.0F, 7.0F, -5.6F, 4.0F, 1.0F, 1.0F);      // kneeEmberR
        rightLeg.texOffs(211, 99).addBox(-4.0F, 9.0F, -4.0F, 8.0F, 5.0F, 8.0F);      // shinR
        rightLeg.texOffs(0, 116).addBox(-4.5F, 14.0F, -6.0F, 9.0F, 4.0F, 11.0F);     // footR
        leftLeg = new ModelRenderer(this);
        leftLeg.setPos(5.0F, 10.0F, 0.0F);
        leftLeg.texOffs(65, 99).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 7.0F, 8.0F);        // thighL
        leftLeg.texOffs(106, 99).addBox(-5.0F, -2.0F, -5.0F, 10.0F, 5.0F, 10.0F);    // tassetL
        leftLeg.texOffs(147, 99).addBox(-2.0F, -1.0F, -5.5F, 4.0F, 3.0F, 1.0F);      // tassetSealL
        leftLeg.texOffs(158, 99).addBox(-4.5F, 6.0F, -5.0F, 9.0F, 3.0F, 10.0F);      // kneeL
        leftLeg.texOffs(200, 99).addBox(-2.0F, 7.0F, -5.6F, 4.0F, 1.0F, 1.0F);       // kneeEmberL
        leftLeg.texOffs(211, 99).addBox(-4.0F, 9.0F, -4.0F, 8.0F, 5.0F, 8.0F);       // shinL
        leftLeg.texOffs(0, 116).addBox(-4.5F, 14.0F, -6.0F, 9.0F, 4.0F, 11.0F);      // footL
    }

    @Override
    public Iterable<ModelRenderer> parts() {
        return ImmutableList.of(body, rightLeg, leftLeg);
    }

    @Override
    public void setupAnim(T warden, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        float walk = MathHelper.cos(limbSwing * 0.5F) * Math.min(1.0F, limbSwingAmount);
        float breath = MathHelper.sin(age * 0.06F);

        body.xRot = 0.04F + breath * 0.015F + walk * 0.02F;
        body.zRot = walk * 0.035F;
        body.yRot = 0.0F;
        head.yRot = headYaw * ((float) Math.PI / 180.0F) * 0.6F;
        head.xRot = headPitch * ((float) Math.PI / 180.0F) * 0.5F + breath * 0.012F;

        rightLeg.xRot = walk * 0.7F;
        leftLeg.xRot = -walk * 0.7F;
        rightLeg.y = 10.0F - Math.max(0.0F, walk) * 0.6F;
        leftLeg.y = 10.0F - Math.max(0.0F, -walk) * 0.6F;

        // the buckler arm is held before the body, the maul arm hangs a little out
        leftArm.xRot = -0.55F + walk * 0.18F - breath * 0.02F;
        leftArm.zRot = -0.08F;
        leftArm.yRot = 0.18F;
        rightArm.zRot = 0.1F + breath * 0.018F;
        rightArm.yRot = 0.0F;

        if (warden.getThrowTicks() > 0) {
            // both arms heave up: the Sealbreaker is raised to loose a volley or to call the seal's power
            float t = 1.0F - warden.getThrowTicks() / 20.0F;
            float raise = t < 0.5F ? -2.5F * (t / 0.5F) : -2.5F;
            rightArm.xRot = raise;
            rightArm.zRot = 0.1F - 0.25F * MathHelper.sin(t * (float) Math.PI);
            leftArm.xRot = raise * 0.55F - 0.2F;
            leftArm.zRot = -0.35F;
            leftArm.yRot = 0.0F;
        } else if (warden.getAttackTicks() > 0) {
            // the maul swings from overhead down in front
            float t = warden.getAttackTicks() / 14.0F;
            float swing = t > 0.35F ? -2.3F * (1.0F - t) / 0.65F : -2.3F * t / 0.35F;
            rightArm.xRot = swing;
            leftArm.xRot = -0.55F - 0.3F * t;
        } else {
            rightArm.xRot = walk * 0.35F - 0.12F + breath * 0.02F;
        }
    }
}
