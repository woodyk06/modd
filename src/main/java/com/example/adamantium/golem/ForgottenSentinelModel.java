package com.example.adamantium.golem;

import com.google.common.collect.ImmutableList;
import net.minecraft.client.renderer.entity.model.SegmentedModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;

/**
 * The Forgotten Sentinel's own body: the Sunken Idol of the Old City. It is nothing like the Seal
 * Warden's knight - rather than legs it floats on a tapered stone keel capped with a teal crystal,
 * hung with tattered temple vestments and three chained stone censers that swing from its belt. It is far broader
 * than tall: giant slab pauldrons with broken spikes, two colossal stone fists instead of maul and
 * buckler, a broad cracked idol-mask with a stone crown and a third glowing eye in its forehead,
 * and a broken octagonal halo ring turning slowly behind its head. Its base rests at y = 28 like
 * the other great golems, and the renderer lifts it before scaling.
 */
public class ForgottenSentinelModel<T extends ForgottenSentinelEntity> extends SegmentedModel<T> {
    private final ModelRenderer body;
    private final ModelRenderer head;
    private final ModelRenderer halo;
    private final ModelRenderer rightArm;
    private final ModelRenderer leftArm;
    private final ModelRenderer base;
    private final ModelRenderer censL;
    private final ModelRenderer censR;
    private final ModelRenderer censB;
    public ForgottenSentinelModel() {
        texWidth = 512;
        texHeight = 256;

        // ---- body ----
        body = new ModelRenderer(this);
        body.setPos(0F, 12F, 0F);
        body.texOffs(0, 0).addBox(-8F, -2F, -5F, 16F, 6F, 10F);                                 // pelvis
        body.texOffs(53, 0).addBox(-9F, 1F, -6F, 18F, 3F, 12F);                                 // belt
        body.texOffs(114, 0).addBox(-2F, 1.6F, -6.5F, 4F, 2F, 1F);                              // beltGemC
        body.texOffs(125, 0).addBox(-6.5F, 1.6F, -6.4F, 2F, 2F, 1F);                            // beltRuneL
        body.texOffs(132, 0).addBox(4F, 1.6F, -6.4F, 2F, 2F, 1F);                               // beltRuneR
        body.texOffs(139, 0).addBox(-10F, -8F, -5F, 20F, 8F, 10F);                              // abdomen
        body.texOffs(200, 0).addBox(-14F, -20F, -6F, 28F, 13F, 12F);                            // chest
        body.texOffs(281, 0).addBox(-12F, -18F, -7F, 24F, 9F, 1F);                              // chestPlate
        body.texOffs(332, 0).addBox(-7F, -17F, -7.5F, 14F, 8F, 1F);                             // emblemFrame
        body.texOffs(363, 0).addBox(-6F, -16F, -7.8F, 12F, 6F, 1F);                             // emblemDark
        body.texOffs(390, 0).addBox(-2.5F, -16.5F, -8.1F, 5F, 2F, 1F);                          // emblemTop
        body.texOffs(403, 0).addBox(-4F, -14.5F, -8.1F, 8F, 3F, 1F);                            // emblemCore
        body.texOffs(422, 0).addBox(-2.5F, -11.5F, -8.1F, 5F, 2F, 1F);                          // emblemBottom
        body.texOffs(435, 0).addBox(-11F, -12F, -7.2F, 3F, 1F, 1F);                             // chestRuneL
        body.texOffs(444, 0).addBox(8F, -12F, -7.2F, 3F, 1F, 1F);                               // chestRuneR
        body.texOffs(453, 0).addBox(-11F, -15F, -7.2F, 2F, 1F, 1F);                             // chestCrackL
        body.texOffs(460, 0).addBox(9F, -15F, -7.2F, 2F, 1F, 1F);                               // chestCrackR
        body.texOffs(0, 26).addBox(-16F, -24F, -5F, 32F, 5F, 10F);                              // yoke
        body.texOffs(85, 26).addBox(-17F, -20F, -6F, 34F, 2F, 12F);                             // yokeTrim
        body.texOffs(178, 26).addBox(-7F, -27F, -4F, 14F, 4F, 8F);                              // collar
        body.texOffs(223, 26).addBox(-11F, -26F, -4F, 4F, 4F, 8F);                              // collarL
        body.texOffs(248, 26).addBox(7F, -26F, -4F, 4F, 4F, 8F);                                // collarR
        body.texOffs(273, 26).addBox(-13F, -19F, 6F, 26F, 11F, 1F);                             // backPlate
        body.texOffs(328, 26).addBox(-2F, -19F, 6.6F, 4F, 12F, 1F);                             // spine
        body.texOffs(339, 26).addBox(-5F, -17F, 7F, 10F, 9F, 1F);                               // backSealFrame
        body.texOffs(362, 26).addBox(-3F, -15F, 7.4F, 6F, 5F, 1F);                              // backSealCore
        body.texOffs(377, 26).addBox(-1.5F, -13F, 7.8F, 3F, 3F, 1F);                            // backGem

        // ---- head ----
        head = new ModelRenderer(this);
        head.setPos(0F, -20F, 0F);
        head.texOffs(386, 26).addBox(-3.5F, 0F, -3.5F, 7F, 4F, 7F);                             // neck
        head.texOffs(415, 26).addBox(-6F, -9F, -5.5F, 12F, 10F, 11F);                           // skull
        head.texOffs(462, 26).addBox(-5F, -8F, -6.3F, 10F, 8F, 1F);                             // facePlate
        head.texOffs(0, 48).addBox(-6.5F, -9.5F, -6.7F, 13F, 2F, 1F);                           // brow
        head.texOffs(29, 48).addBox(-4.5F, -7.5F, -6.5F, 4F, 2F, 1F);                           // eyeL
        head.texOffs(40, 48).addBox(1F, -7.5F, -6.5F, 4F, 2F, 1F);                              // eyeR
        head.texOffs(51, 48).addBox(-1F, -7F, -6.8F, 2F, 5F, 1F);                               // nose
        head.texOffs(58, 48).addBox(-5F, -0.5F, -6.2F, 10F, 2F, 11F);                           // jaw
        head.texOffs(101, 48).addBox(-4F, 2F, -4F, 2F, 3F, 2F);                                 // toothL
        head.texOffs(110, 48).addBox(-0.75F, 2F, -4F, 2F, 4F, 2F);                              // toothC
        head.texOffs(119, 48).addBox(2.5F, 2F, -4F, 2F, 3F, 2F);                                // toothR
        head.texOffs(128, 48).addBox(-7F, -12F, -6F, 14F, 3F, 12F);                             // helmTop
        head.texOffs(181, 48).addBox(-7.5F, -13.5F, -5F, 15F, 2F, 10F);                         // crownBand
        head.texOffs(232, 48).addBox(-2.5F, -18F, -4F, 5F, 5F, 6F);                             // crownMid
        head.texOffs(255, 48).addBox(-6.5F, -16.5F, -3.5F, 3F, 4F, 5F);                         // crownL
        head.texOffs(272, 48).addBox(3.5F, -16.5F, -3.5F, 3F, 4F, 5F);                          // crownR
        head.texOffs(289, 48).addBox(-1.5F, -21F, -3F, 3F, 3F, 4F);                             // crownTip
        head.texOffs(304, 48).addBox(-2.5F, -11.6F, -6.6F, 5F, 3F, 1F);                         // foreheadGem
        body.addChild(head);

        // ---- halo ----
        halo = new ModelRenderer(this);
        halo.setPos(0F, -30F, 9F);
        halo.texOffs(317, 48).addBox(-6F, -14F, -1F, 12F, 3F, 2F);                              // haloTop
        halo.texOffs(346, 48).addBox(-11F, -11F, -1F, 6F, 5F, 2F);                              // haloTL
        halo.texOffs(363, 48).addBox(5F, -11F, -1F, 6F, 5F, 2F);                                // haloTR
        halo.texOffs(380, 48).addBox(-13F, -6F, -1F, 2F, 12F, 2F);                              // haloL
        halo.texOffs(389, 48).addBox(11F, -6F, -1F, 2F, 12F, 2F);                               // haloR
        halo.texOffs(398, 48).addBox(-11F, 6F, -1F, 6F, 5F, 2F);                                // haloBL
        halo.texOffs(415, 48).addBox(5F, 6F, -1F, 6F, 5F, 2F);                                  // haloBR
        halo.texOffs(432, 48).addBox(-6F, 11F, -1F, 12F, 2F, 2F);                               // haloBottom
        halo.texOffs(461, 48).addBox(-2F, -14.2F, -1.5F, 4F, 1F, 2F);                           // haloGlowTop
        halo.texOffs(474, 48).addBox(-2F, 11.8F, -1.5F, 4F, 1F, 2F);                            // haloGlowBottom
        halo.texOffs(487, 48).addBox(-14F, -2F, -1.5F, 2F, 4F, 2F);                             // haloGlowL
        halo.texOffs(496, 48).addBox(12F, -2F, -1.5F, 2F, 4F, 2F);                              // haloGlowR
        halo.texOffs(0, 64).addBox(-9F, 7.5F, -1.5F, 2F, 3F, 2F);                               // haloGlowBL
        halo.texOffs(9, 64).addBox(7F, 7.5F, -1.5F, 2F, 3F, 2F);                                // haloGlowBR
        body.addChild(halo);

        // ---- rightArm ----
        rightArm = new ModelRenderer(this);
        rightArm.setPos(-15F, -15F, 0F);
        rightArm.texOffs(18, 64).addBox(-9F, -8F, -6F, 11F, 4F, 12F);                           // pauldTopR
        rightArm.texOffs(65, 64).addBox(-11F, -4F, -7F, 14F, 6F, 14F);                          // pauldMidR
        rightArm.texOffs(122, 64).addBox(-11F, 2F, -7.5F, 14F, 2F, 15F);                        // pauldTrimR
        rightArm.texOffs(181, 64).addBox(-7F, -5F, -7.4F, 5F, 4F, 1F);                          // pauldRuneR
        rightArm.texOffs(194, 64).addBox(-9F, -12F, 0F, 3F, 6F, 4F);                            // pauldSpikeR
        rightArm.texOffs(209, 64).addBox(-4F, -10F, 2F, 2F, 4F, 3F);                            // pauldSpike2R
        rightArm.texOffs(220, 64).addBox(-6F, 2F, -4F, 9F, 9F, 8F);                             // upperArmR
        rightArm.texOffs(255, 64).addBox(-7F, 10F, -5F, 11F, 3F, 10F);                          // elbowR
        rightArm.texOffs(298, 64).addBox(-7.5F, 12F, -5.5F, 11F, 9F, 11F);                      // forearmR
        rightArm.texOffs(343, 64).addBox(-8F, 15F, -6F, 12F, 2F, 12F);                          // forearmBandR
        rightArm.texOffs(392, 64).addBox(-8.5F, 17F, -6.5F, 13F, 3F, 13F);                      // gauntletR
        rightArm.texOffs(445, 64).addBox(-8.5F, 20F, -6F, 13F, 11F, 12F);                       // fistR
        rightArm.texOffs(496, 64).addBox(-4.5F, 21F, -6.6F, 5F, 3F, 1F);                        // fistRuneR
        rightArm.texOffs(0, 88).addBox(-7.5F, 25F, -6.8F, 3F, 5F, 1F);                          // knuckle1R
        rightArm.texOffs(9, 88).addBox(-4F, 25F, -6.8F, 3F, 5F, 1F);                            // knuckle2R
        rightArm.texOffs(18, 88).addBox(-0.5F, 25F, -6.8F, 3F, 5F, 1F);                         // knuckle3R
        rightArm.texOffs(27, 88).addBox(3F, 25F, -6.8F, 2F, 5F, 1F);                            // knuckle4R
        body.addChild(rightArm);

        // ---- leftArm ----
        leftArm = new ModelRenderer(this);
        leftArm.setPos(15F, -15F, 0F);
        leftArm.texOffs(34, 88).addBox(-2F, -8F, -6F, 11F, 4F, 12F);                            // pauldTopL
        leftArm.texOffs(81, 88).addBox(-3F, -4F, -7F, 14F, 6F, 14F);                            // pauldMidL
        leftArm.texOffs(138, 88).addBox(-3F, 2F, -7.5F, 14F, 2F, 15F);                          // pauldTrimL
        leftArm.texOffs(197, 88).addBox(2F, -5F, -7.4F, 5F, 4F, 1F);                            // pauldRuneL
        leftArm.texOffs(210, 88).addBox(6F, -12F, 0F, 3F, 6F, 4F);                              // pauldSpikeL
        leftArm.texOffs(225, 88).addBox(2F, -10F, 2F, 2F, 4F, 3F);                              // pauldSpike2L
        leftArm.texOffs(236, 88).addBox(-3F, 2F, -4F, 9F, 9F, 8F);                              // upperArmL
        leftArm.texOffs(271, 88).addBox(-4F, 10F, -5F, 11F, 3F, 10F);                           // elbowL
        leftArm.texOffs(314, 88).addBox(-3.5F, 12F, -5.5F, 11F, 9F, 11F);                       // forearmL
        leftArm.texOffs(359, 88).addBox(-4F, 15F, -6F, 12F, 2F, 12F);                           // forearmBandL
        leftArm.texOffs(408, 88).addBox(-4.5F, 17F, -6.5F, 13F, 3F, 13F);                       // gauntletL
        leftArm.texOffs(461, 88).addBox(-4.5F, 20F, -6F, 13F, 11F, 12F);                        // fistL
        leftArm.texOffs(0, 112).addBox(-0.5F, 21F, -6.6F, 5F, 3F, 1F);                          // fistRuneL
        leftArm.texOffs(13, 112).addBox(4.7F, 25F, -6.8F, 3F, 5F, 1F);                          // knuckle1L
        leftArm.texOffs(22, 112).addBox(1.2F, 25F, -6.8F, 3F, 5F, 1F);                          // knuckle2L
        leftArm.texOffs(31, 112).addBox(-2.3F, 25F, -6.8F, 3F, 5F, 1F);                         // knuckle3L
        leftArm.texOffs(40, 112).addBox(-5.5F, 25F, -6.8F, 2F, 5F, 1F);                         // knuckle4L
        body.addChild(leftArm);

        // ---- base ----
        base = new ModelRenderer(this);
        base.setPos(0F, 12F, 0F);
        base.texOffs(47, 112).addBox(-5F, 2F, -6.6F, 10F, 13F, 1F);                             // robeFrontCenter
        base.texOffs(70, 112).addBox(-8F, 2F, -6.3F, 3F, 9F, 1F);                               // robeFrontL
        base.texOffs(79, 112).addBox(5F, 2F, -6.3F, 3F, 8F, 1F);                                // robeFrontR
        base.texOffs(88, 112).addBox(-2F, 14F, -6.8F, 2F, 2F, 1F);                              // robeTatterC
        base.texOffs(95, 112).addBox(-7F, 10F, -6.5F, 2F, 3F, 1F);                              // robeTatterL
        base.texOffs(102, 112).addBox(4F, 9F, -6.5F, 2F, 4F, 1F);                               // robeTatterR
        base.texOffs(109, 112).addBox(-6F, 2F, 5.6F, 12F, 12F, 1F);                             // robeBackCenter
        base.texOffs(136, 112).addBox(-8F, 2F, 5.3F, 2F, 9F, 1F);                               // robeBackL
        base.texOffs(143, 112).addBox(6F, 2F, 5.3F, 2F, 8F, 1F);                                // robeBackR
        base.texOffs(150, 112).addBox(-9F, 2F, -5F, 1F, 10F, 10F);                              // robeSideL
        base.texOffs(173, 112).addBox(8F, 2F, -5F, 1F, 9F, 10F);                                // robeSideR
        base.texOffs(196, 112).addBox(-4F, 5F, -7F, 8F, 1F, 1F);                                // robeRuneFrontA
        base.texOffs(215, 112).addBox(-4F, 9F, -7F, 8F, 1F, 1F);                                // robeRuneFrontB
        base.texOffs(234, 112).addBox(-5F, 6F, 6.2F, 10F, 1F, 1F);                              // robeRuneBack
        base.texOffs(257, 112).addBox(-4F, 0F, -3F, 8F, 5F, 6F);                                // keel1
        base.texOffs(286, 112).addBox(-3F, 4F, -2.5F, 6F, 6F, 5F);                              // keel2
        base.texOffs(309, 112).addBox(-1.5F, 9F, -1.5F, 3F, 5F, 3F);                            // keel3
        base.texOffs(322, 112).addBox(-2F, 13F, -2F, 4F, 3F, 4F);                               // keelTip

        // ---- censL ----
        censL = new ModelRenderer(this);
        censL.setPos(-11F, 3F, -1F);
        censL.texOffs(339, 112).addBox(-0.75F, 0F, -0.75F, 2F, 2F, 2F);                         // linkL1
        censL.texOffs(348, 112).addBox(-0.75F, 2F, -0.75F, 2F, 2F, 2F);                         // linkL2
        censL.texOffs(357, 112).addBox(-2F, 4F, -2.5F, 4F, 2F, 5F);                             // capL
        censL.texOffs(376, 112).addBox(-2.5F, 5.5F, -3F, 5F, 5F, 6F);                           // bodyL
        censL.texOffs(399, 112).addBox(-1F, 6.5F, -3.6F, 2F, 2F, 1F);                           // gemL
        censL.texOffs(406, 112).addBox(-2F, 10.5F, -2.8F, 4F, 1F, 6F);                          // footL
        base.addChild(censL);

        // ---- censR ----
        censR = new ModelRenderer(this);
        censR.setPos(11F, 3F, -1F);
        censR.texOffs(427, 112).addBox(-0.75F, 0F, -0.75F, 2F, 2F, 2F);                         // linkR1
        censR.texOffs(436, 112).addBox(-0.75F, 2F, -0.75F, 2F, 2F, 2F);                         // linkR2
        censR.texOffs(445, 112).addBox(-2F, 4F, -2.5F, 4F, 2F, 5F);                             // capR
        censR.texOffs(464, 112).addBox(-2.5F, 5.5F, -3F, 5F, 5F, 6F);                           // bodyR
        censR.texOffs(487, 112).addBox(-1F, 6.5F, -3.6F, 2F, 2F, 1F);                           // gemR
        censR.texOffs(0, 133).addBox(-2F, 10.5F, -2.8F, 4F, 1F, 6F);                            // footR
        base.addChild(censR);

        // ---- censB ----
        censB = new ModelRenderer(this);
        censB.setPos(0F, 3F, 8F);
        censB.texOffs(21, 133).addBox(-0.75F, 0F, -0.75F, 2F, 2F, 2F);                          // linkB1
        censB.texOffs(30, 133).addBox(-0.75F, 2F, -0.75F, 2F, 2F, 2F);                          // linkB2
        censB.texOffs(39, 133).addBox(-3F, 4F, -2F, 6F, 2F, 6F);                                // capB
        censB.texOffs(64, 133).addBox(-2.5F, 5.5F, -1.5F, 5F, 5F, 5F);                          // bodyB
        censB.texOffs(85, 133).addBox(-1.5F, 6.5F, 3.6F, 3F, 2F, 1F);                           // gemB
        censB.texOffs(94, 133).addBox(-2F, 10.5F, -1F, 4F, 1F, 4F);                             // footB
        base.addChild(censB);
    }

    @Override
    public Iterable<ModelRenderer> parts() {
        return ImmutableList.of(body, base);
    }

    @Override
    public void setupAnim(T sentinel, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        float walk = MathHelper.cos(limbSwing * 0.5F) * Math.min(1.0F, limbSwingAmount);
        float drift = MathHelper.sin(age * 0.07F);
        float breath = MathHelper.sin(age * 0.045F);

        // the idol has no legs: it hangs in the air and banks gently as it glides after its target
        body.y = 12.0F + drift * 0.7F;
        body.xRot = 0.05F + breath * 0.018F + walk * 0.025F;
        body.zRot = walk * 0.045F;
        body.yRot = 0.0F;

        // the vestments and the keel trail a beat behind the torso
        base.y = 12.0F + MathHelper.sin(age * 0.07F - 0.7F) * 0.9F;
        base.xRot = breath * 0.035F + walk * 0.02F;
        base.zRot = -walk * 0.07F;

        head.yRot = headYaw * ((float) Math.PI / 180.0F) * 0.55F;
        head.xRot = headPitch * ((float) Math.PI / 180.0F) * 0.45F + breath * 0.015F;
        head.zRot = MathHelper.sin(age * 0.03F) * 0.02F;

        // the halo turns like a slow wheel behind the crown
        halo.zRot = age * 0.012F;
        halo.xRot = breath * 0.04F;
        halo.y = -30.0F + drift * 0.3F;

        // the three chained censers swing like pendulums under the belt
        censL.xRot = MathHelper.sin(age * 0.055F) * 0.14F + walk * 0.18F;
        censL.zRot = MathHelper.sin(age * 0.043F + 1.3F) * 0.09F;
        censR.xRot = MathHelper.sin(age * 0.055F + 2.0F) * 0.14F - walk * 0.18F;
        censR.zRot = MathHelper.sin(age * 0.043F + 0.4F) * 0.09F;
        censB.xRot = MathHelper.sin(age * 0.05F + 4.1F) * 0.12F + walk * 0.12F;
        censB.zRot = MathHelper.sin(age * 0.047F + 2.7F) * 0.10F;
        // idle: the huge fists sway at the ends of the long arms
        float sway = walk * 0.22F;
        rightArm.xRot = sway - 0.06F + breath * 0.03F;
        rightArm.zRot = 0.10F + breath * 0.025F + drift * 0.01F;
        rightArm.yRot = 0.12F;
        leftArm.xRot = -sway - 0.06F + breath * 0.03F;
        leftArm.zRot = -0.10F - breath * 0.025F - drift * 0.01F;
        leftArm.yRot = -0.12F;

        if (sentinel.getThrowTicks() > 0) {
            // both fists are hauled high overhead to gather the Old City's light
            float t = 1.0F - sentinel.getThrowTicks() / 20.0F;
            float raise = t < 0.5F ? -2.4F * (t / 0.5F) : -2.4F;
            rightArm.xRot = raise;
            rightArm.zRot = 0.10F - 0.3F * MathHelper.sin(t * (float) Math.PI);
            rightArm.yRot = 0.0F;
            leftArm.xRot = raise;
            leftArm.zRot = -0.10F + 0.3F * MathHelper.sin(t * (float) Math.PI);
            leftArm.yRot = 0.0F;
        } else if (sentinel.getAttackTicks() > 0) {
            // a hammer-fist blow: the right fist crashes down in front while the left guards
            float t = sentinel.getAttackTicks() / 14.0F;
            float swing = t > 0.35F ? -2.0F * (1.0F - t) / 0.65F : -2.0F * t / 0.35F;
            rightArm.xRot = swing;
            rightArm.zRot = 0.16F;
            rightArm.yRot = 0.0F;
            leftArm.xRot = -0.35F - 0.25F * t;
            leftArm.zRot = -0.16F;
            leftArm.yRot = -0.05F;
        }
    }
}