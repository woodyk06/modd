package com.example.adamantium.dragon;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

/**
 * Small dark dragon modelled after an Ice and Fire hatchling: the head is held slightly up on a
 * long raised neck, there are no front legs at all, and the folded wings double as forelimbs -
 * the wrists rest on the ground like front paws while the long wing fingers rise and sweep back
 * over the body. Only the two hind legs are real legs. Spines run from the neck to the tail tip.
 * UV atlas (128x128): scales 0..64 x 0..64, wing membrane 64..128 x 0..64,
 * bone (horns, claws, plates) 0..16 x 64..80, eyes 16..48 x 64..96, wing ribs 64..128 x 64..128.
 */
public class InfectedDragonModel extends EntityModel<InfectedDragonEntity> {
    private final ResourceLocation texture;

    private final ModelRenderer body;
    private final ModelRenderer chest;
    private final ModelRenderer hips;
    private final ModelRenderer neck;
    private final ModelRenderer head;
    private final ModelRenderer snout;
    private final ModelRenderer nose;
    private final ModelRenderer jaw;
    private final ModelRenderer eyeRight;
    private final ModelRenderer eyeLeft;
    private final ModelRenderer tail1;
    private final ModelRenderer tail2;
    private final ModelRenderer tail3;
    private final ModelRenderer tail4;
    private final ModelRenderer legBackRight;
    private final ModelRenderer legBackLeft;

    /**
     * Wing geometry ported from the Ice and Fire 1.16.5 icedragon_Ground model (Tabula file in the
     * iceandfire jar), scaled to this dragon's body and hung on the body as children. Each wing is:
     * an upper arm from the shoulder on the flank down/out/back to an elbow, a long forearm that
     * reaches far out to the side and forward/down to a wrist resting on the ground, a wrist claw,
     * and four long two-segment fingers fanning up and back from that wrist. Thin membrane panels
     * fill the gaps between the fingers and span the forearm and shoulder, so the open wing reads
     * as the tall sail of the reference. Flight sweeps the same wings out sideways and flaps them.
     */
    private static final float WING_SCALE = 0.8F;
    private static final float SHOULDER_X = 3.7F;
    private static final float SHOULDER_Y = -1.0F;
    private static final float SHOULDER_Z = -1.0F;

    /** Ice and Fire joint angles for the grounded rest pose (radians). */
    private static final float ARM_X_REST = 0.7156F;
    private static final float ARM_Y_REST = 0.6981F;
    private static final float ARM_Z_REST = -1.2217F;
    private static final float FORE_X_REST = -1.4835F;
    private static final float FORE_Z_REST = 0.5585F;
    /** Sitting: the wings fold a little higher off the ground. */
    private static final float ARM_X_SIT = 0.30F;
    private static final float ARM_Y_SIT = 0.45F;
    private static final float ARM_Z_SIT = -1.75F;
    private static final float FORE_X_SIT = -1.10F;
    private static final float FORE_Z_SIT = 1.05F;
    /** Flight: wings swept out sideways from the shoulder and flapped as a whole. */
    private static final float ARM_X_FLY = -0.20F;
    private static final float ARM_Z_FLY = -1.40F;
    private static final float FORE_Z_FLY = 0.90F;

    private ModelRenderer wingArmRight;
    private ModelRenderer wingForeRight;
    private ModelRenderer wingArmLeft;
    private ModelRenderer wingForeLeft;

    public InfectedDragonModel(ResourceLocation texture) {
        this.texture = texture;
        texWidth = 128;
        texHeight = 128;

        // ---- torso ----
        body = new ModelRenderer(this, 0, 0);
        body.addBox(-3.5F, -3.5F, -8.0F, 7.0F, 7.0F, 17.0F);
        body.setPos(0.0F, 14.0F, 0.0F);

        chest = new ModelRenderer(this, 0, 0);
        chest.addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F);
        chest.setPos(0.0F, 0.3F, -6.5F);
        body.addChild(chest);

        hips = new ModelRenderer(this, 0, 0);
        hips.addBox(-3.8F, -3.6F, -3.5F, 7.6F, 7.2F, 7.2F);
        hips.setPos(0.0F, 0.5F, 7.2F);
        body.addChild(hips);

        // ---- raised neck and slightly lifted head ----
        neck = new ModelRenderer(this, 0, 0);
        neck.addBox(-2.6F, -2.6F, -9.5F, 5.2F, 5.2F, 10.5F);
        neck.setPos(0.0F, -1.0F, -9.0F);
        neck.xRot = 0.72F;
        body.addChild(neck);

        head = new ModelRenderer(this, 0, 0);
        head.addBox(-3.1F, -2.8F, -4.5F, 6.2F, 5.6F, 7.6F);
        head.setPos(0.0F, 0.0F, -8.6F);
        head.xRot = -0.66F;
        neck.addChild(head);

        // Narrower boxy muzzle with a small raised nose bridge.
        snout = new ModelRenderer(this, 0, 0);
        snout.addBox(-2.3F, -1.5F, -4.4F, 4.6F, 2.9F, 4.6F);
        snout.setPos(0.0F, 0.9F, -4.0F);
        snout.xRot = 0.04F;
        head.addChild(snout);

        nose = new ModelRenderer(this, 0, 0);
        nose.addBox(-1.7F, -1.2F, -2.0F, 3.4F, 2.2F, 2.4F);
        nose.setPos(0.0F, 0.75F, -4.2F);
        head.addChild(nose);

        ModelRenderer nostrilRight = new ModelRenderer(this, 0, 64);
        nostrilRight.addBox(-0.3F, -0.3F, -0.4F, 0.7F, 0.7F, 0.9F);
        nostrilRight.setPos(0.95F, -0.45F, -5.7F);
        head.addChild(nostrilRight);

        ModelRenderer nostrilLeft = new ModelRenderer(this, 0, 64);
        nostrilLeft.addBox(-0.4F, -0.3F, -0.4F, 0.7F, 0.7F, 0.9F);
        nostrilLeft.setPos(-0.95F, -0.45F, -5.7F);
        head.addChild(nostrilLeft);

        jaw = new ModelRenderer(this, 0, 0);
        jaw.addBox(-2.1F, -0.4F, -3.4F, 4.2F, 1.0F, 4.4F);
        jaw.setPos(0.0F, 1.95F, -4.0F);
        jaw.xRot = 0.10F;
        head.addChild(jaw);

        // Upper fangs and small lower teeth.
        for (int side = -1; side <= 1; side += 2) {
            ModelRenderer fangFront = new ModelRenderer(this, 0, 64);
            fangFront.addBox(-0.35F, 0.0F, -0.35F, 0.7F, 1.5F, 0.7F);
            fangFront.setPos(side * 1.55F, 1.3F, -3.5F);
            snout.addChild(fangFront);

            ModelRenderer fangBack = new ModelRenderer(this, 0, 64);
            fangBack.addBox(-0.3F, 0.0F, -0.3F, 0.6F, 1.2F, 0.6F);
            fangBack.setPos(side * 1.9F, 1.25F, -1.7F);
            snout.addChild(fangBack);

            ModelRenderer toothLow = new ModelRenderer(this, 0, 64);
            toothLow.addBox(-0.28F, -0.9F, -0.28F, 0.56F, 0.9F, 0.56F);
            toothLow.setPos(side * 1.5F, -0.1F, -3.1F);
            jaw.addChild(toothLow);
        }

        // ---- horns: two long curved main horns, two medium horns, two cheek spikes ----
        for (int side = -1; side <= 1; side += 2) {
            ModelRenderer hornBase = new ModelRenderer(this, 0, 64);
            hornBase.addBox(-0.85F, -3.8F, -0.85F, 1.7F, 3.8F, 1.7F);
            hornBase.setPos(side * 1.95F, -2.2F, -0.6F);
            hornBase.xRot = -0.80F;
            hornBase.zRot = side * -0.28F;
            head.addChild(hornBase);

            ModelRenderer hornTip = new ModelRenderer(this, 0, 64);
            hornTip.addBox(-0.55F, -3.4F, -0.55F, 1.1F, 3.4F, 1.1F);
            hornTip.setPos(0.0F, -3.5F, 0.0F);
            hornTip.xRot = -0.38F;
            hornTip.zRot = side * -0.22F;
            hornBase.addChild(hornTip);

            ModelRenderer hornMid = new ModelRenderer(this, 0, 64);
            hornMid.addBox(-0.55F, -2.9F, -0.55F, 1.1F, 2.9F, 1.1F);
            hornMid.setPos(side * 2.35F, -1.8F, 1.4F);
            hornMid.xRot = -0.95F;
            hornMid.zRot = side * -0.42F;
            head.addChild(hornMid);

            ModelRenderer cheekSpike = new ModelRenderer(this, 0, 64);
            cheekSpike.addBox(side > 0 ? 0.0F : -2.6F, -0.4F, -0.45F, 2.6F, 0.8F, 0.9F);
            cheekSpike.setPos(side * 2.9F, 0.5F, 1.4F);
            cheekSpike.yRot = side * -0.65F;
            cheekSpike.zRot = side * 0.18F;
            head.addChild(cheekSpike);

            // Heavy brow ridge hanging over the eye for a fierce hatchling look.
            ModelRenderer brow = new ModelRenderer(this, 0, 0);
            brow.addBox(side > 0 ? 0.0F : -0.9F, 0.0F, -2.6F, 0.9F, 1.0F, 4.6F);
            brow.setPos(side * 3.05F, -2.1F, -3.4F);
            brow.zRot = side * 0.28F;
            head.addChild(brow);
        }

        // ---- large glowing eyes on the sides of the skull (see eye strip in the atlas) ----
        eyeRight = new ModelRenderer(this, 24, 64);
        eyeRight.addBox(0.0F, -1.25F, -1.6F, 0.55F, 2.5F, 3.2F);
        eyeRight.setPos(3.02F, -0.45F, -2.6F);
        eyeRight.zRot = 0.20F;
        head.addChild(eyeRight);

        eyeLeft = new ModelRenderer(this, 24, 64);
        eyeLeft.addBox(-0.55F, -1.25F, -1.6F, 0.55F, 2.5F, 3.2F);
        eyeLeft.setPos(-3.02F, -0.45F, -2.6F);
        eyeLeft.zRot = -0.20F;
        head.addChild(eyeLeft);

        // ---- dorsal spines: neck, back and tail ----
        float[] neckPlateZ = {-7.2F, -4.6F, -2.0F, 0.4F};
        for (int i = 0; i < neckPlateZ.length; i++) {
            float h = 2.0F + i * 0.25F;
            ModelRenderer plate = new ModelRenderer(this, 0, 64);
            plate.addBox(-0.6F, -h, -1.25F, 1.2F, h, 2.5F);
            plate.setPos(0.0F, -2.6F, neckPlateZ[i]);
            plate.xRot = -0.25F;
            neck.addChild(plate);
        }
        float[] backPlateZ = {-7.0F, -4.2F, -1.4F, 1.4F, 4.2F, 7.0F};
        for (int i = 0; i < backPlateZ.length; i++) {
            float h = 2.6F + (i == 2 || i == 3 ? 0.6F : 0.0F);
            ModelRenderer plate = new ModelRenderer(this, 0, 64);
            plate.addBox(-0.65F, -h, -1.35F, 1.3F, h, 2.7F);
            plate.setPos(0.0F, -3.5F, backPlateZ[i]);
            plate.xRot = -0.32F;
            body.addChild(plate);
        }

        // ---- wings: shoulder hub with a ground-planted support finger and an upright sail fan ----
        buildWing(1);
        buildWing(-1);

        // ---- tail: four chained segments with tall spines ----
        tail1 = new ModelRenderer(this, 0, 0);
        tail1.addBox(-2.3F, -2.3F, 0.0F, 4.6F, 4.6F, 8.0F);
        tail1.setPos(0.0F, 0.4F, 9.0F);
        tail1.xRot = 0.10F;
        body.addChild(tail1);
        addPlate(tail1, 0.0F, -2.3F, 2.6F, 1.3F, 2.8F, 2.4F);
        addPlate(tail1, 0.0F, -2.3F, 5.8F, 1.2F, 2.5F, 2.2F);

        tail2 = new ModelRenderer(this, 0, 0);
        tail2.addBox(-1.8F, -1.8F, 0.0F, 3.6F, 3.6F, 8.0F);
        tail2.setPos(0.0F, 0.0F, 7.6F);
        tail2.xRot = 0.12F;
        tail1.addChild(tail2);
        addPlate(tail2, 0.0F, -1.8F, 2.4F, 1.15F, 2.4F, 2.2F);
        addPlate(tail2, 0.0F, -1.8F, 5.4F, 1.05F, 2.1F, 2.0F);

        tail3 = new ModelRenderer(this, 0, 0);
        tail3.addBox(-1.3F, -1.3F, 0.0F, 2.6F, 2.6F, 8.0F);
        tail3.setPos(0.0F, 0.0F, 7.6F);
        tail3.xRot = -0.14F;
        tail2.addChild(tail3);
        addPlate(tail3, 0.0F, -1.3F, 2.4F, 0.95F, 1.9F, 1.9F);
        addPlate(tail3, 0.0F, -1.3F, 5.2F, 0.9F, 1.7F, 1.8F);

        tail4 = new ModelRenderer(this, 0, 0);
        tail4.addBox(-0.85F, -0.85F, 0.0F, 1.7F, 1.7F, 7.2F);
        tail4.setPos(0.0F, 0.0F, 7.6F);
        tail4.xRot = -0.20F;
        tail3.addChild(tail4);
        addPlate(tail4, 0.0F, -0.85F, 2.2F, 0.75F, 1.4F, 1.6F);

        ModelRenderer tailSpade = new ModelRenderer(this, 0, 64);
        tailSpade.addBox(-0.9F, -0.4F, 6.7F, 1.8F, 0.8F, 2.2F);
        tail4.addChild(tailSpade);

        // ---- only two hind legs; the wings act as the front limbs ----
        legBackRight = buildLeg(-3.3F, 3.2F, 5.0F, 3.3F, 7.0F, 3.6F, 3.4F);
        legBackLeft = buildLeg(3.3F, 3.2F, 5.0F, 3.3F, 7.0F, 3.6F, 3.4F);
    }

    /**
     * Builds one wing exactly as in the Ice and Fire ground pose: shoulder -> upper arm -> elbow ->
     * forearm -> wrist planted on the ground with a claw, four two-segment bone fingers fanning up
     * and back from the wrist (each first segment carries its membrane panel), a membrane panel on
     * the forearm and a shoulder membrane joining the arm to the flank. The left wing reuses the
     * Ice and Fire armR chain and the right wing the armL chain, so only the root position and the
     * animated joint angles need a side sign.
     */
    private void buildWing(int side) {
        float s = WING_SCALE;

        // ---- upper arm: shoulder -> elbow ----
        ModelRenderer arm = new ModelRenderer(this, 64, 64);
        arm.addBox(-1.0F * s, -1.5F * s, -2.0F * s, 2.0F * s, 13.0F * s, 4.0F * s);
        arm.setPos(side * SHOULDER_X, SHOULDER_Y, SHOULDER_Z);
        arm.xRot = ARM_X_REST;
        arm.yRot = side * ARM_Y_REST;
        arm.zRot = side * ARM_Z_REST;
        body.addChild(arm);

        // Shoulder membrane between the arm and the flank.
        ModelRenderer shoulderMembrane = new ModelRenderer(this, 64, 0);
        shoulderMembrane.addBox(side * 0.5F * s, -8.8F * s, 0.8F * s, 0.0F, 11.0F * s, 13.0F * s);
        shoulderMembrane.setPos(-side * 0.57F * s, -1.9F * s, 2.5F * s);
        shoulderMembrane.xRot = -1.5708F;
        shoulderMembrane.yRot = side * 0.1047F;
        shoulderMembrane.zRot = -side * 0.0349F;
        arm.addChild(shoulderMembrane);

        // ---- forearm: elbow -> wrist, reaching out, forward and down to the ground ----
        ModelRenderer fore = new ModelRenderer(this, 64, 64);
        fore.addBox(-1.0F * s, -1.5F * s, -1.4F * s, 2.0F * s, 21.0F * s, 3.0F * s);
        fore.setPos(-side * 0.1F * s, 11.3F * s, -0.1F * s);
        fore.xRot = FORE_X_REST;
        fore.zRot = side * FORE_Z_REST;
        arm.addChild(fore);

        // Membrane panel spanning the forearm and the first finger.
        ModelRenderer armMembrane = new ModelRenderer(this, 64, 0);
        armMembrane.addBox(side * 0.5F * s, -0.5F * s, 0.0F, 0.0F, 27.0F * s, 18.0F * s);
        armMembrane.setPos(side * 0.5F * s, 17.8F * s, 2.0F * s);
        armMembrane.xRot = 2.5043F;
        fore.addChild(armMembrane);

        // ---- four long two-segment wing fingers fanning up and back from the wrist ----
        float[] fingerX = {0.5F, 0.3F, 0.2F, 0.1F};
        float[] fingerY = {19.3F, 18.6F, 18.3F, 18.3F};
        float[] fingerRot = {2.0944F, 2.2689F, 2.5307F, 2.7925F};
        float[] fingerLen1 = {18.0F, 17.0F, 16.0F, 16.0F};
        float[] fingerTipY = {17.4F, 16.4F, 15.4F, 15.4F};
        float[] fingerLen2 = {17.0F, 16.0F, 15.0F, 15.0F};
        float[] membraneY = {0.4F, 0.4F, 0.2F, 0.2F};
        float[] membraneZ = {-0.5F, -0.9F, -1.1F, -1.1F};
        float[] membraneRot = {0.0911F, 0.0911F, -0.1745F, -0.3142F};
        float[] membraneLen = {33.0F, 32.0F, 30.0F, 30.0F};
        float[] membraneOffY = {-1.0F, -0.5F, -0.5F, -0.5F};
        for (int i = 0; i < 4; i++) {
            ModelRenderer finger = new ModelRenderer(this, 64, 64);
            finger.addBox(-0.5F * s, -0.5F * s, -1.0F * s, 1.0F * s, fingerLen1[i] * s, 2.0F * s);
            finger.setPos(-side * fingerX[i] * s, fingerY[i] * s, -0.1F * s);
            finger.xRot = fingerRot[i];
            fore.addChild(finger);

            ModelRenderer fingerTip = new ModelRenderer(this, 64, 64);
            fingerTip.addBox(-0.5F * s, -0.5F * s, -1.0F * s, 1.0F * s, fingerLen2[i] * s, 2.0F * s);
            fingerTip.setPos(0.0F, fingerTipY[i] * s, 0.1F * s);
            fingerTip.xRot = 0.1745F;
            finger.addChild(fingerTip);

            ModelRenderer membrane = new ModelRenderer(this, 64, 0);
            membrane.addBox(side * 0.5F * s, membraneOffY[i] * s, 0.0F, 0.0F, membraneLen[i] * s, 18.0F * s);
            membrane.setPos(side * 0.5F * s, membraneY[i] * s, membraneZ[i] * s);
            membrane.xRot = membraneRot[i];
            finger.addChild(membrane);
        }

        // ---- wrist claw resting on the ground ----
        ModelRenderer claw = new ModelRenderer(this, 64, 64);
        claw.addBox(-0.3F * s, -0.8F * s, -0.5F * s, 2.0F * s, 2.0F * s, 1.0F * s);
        claw.setPos(-side * 0.1F * s, 19.0F * s, -0.1F * s);
        if (side > 0) {
            claw.yRot = 0.7330F;
            claw.zRot = 0.8727F;
        } else {
            claw.xRot = 3.1416F;
            claw.yRot = 0.7330F;
            claw.zRot = 2.2689F;
        }
        fore.addChild(claw);

        ModelRenderer clawMid = new ModelRenderer(this, 64, 64);
        clawMid.addBox(-0.3F * s, -0.8F * s, -0.5F * s, 2.0F * s, 2.0F * s, 1.0F * s);
        clawMid.setPos(2.0F * s, 0.0F, 0.0F);
        claw.addChild(clawMid);

        ModelRenderer clawTip = new ModelRenderer(this, 64, 64);
        clawTip.addBox(-0.8F * s, 0.7F * s, -0.5F * s, 2.0F * s, 1.0F * s, 1.0F * s);
        clawMid.addChild(clawTip);

        if (side > 0) {
            wingArmRight = arm;
            wingForeRight = fore;
        } else {
            wingArmLeft = arm;
            wingForeLeft = fore;
        }
    }

    private void addPlate(ModelRenderer parent, float x, float y, float z, float w, float h, float d) {
        ModelRenderer plate = new ModelRenderer(this, 0, 64);
        plate.addBox(-w / 2.0F, -h, -d / 2.0F, w, h, d);
        plate.setPos(x, y, z);
        plate.xRot = -0.32F;
        parent.addChild(plate);
    }

    /** Hind leg with a hip pivot and a broad foot carrying three claws. */
    private ModelRenderer buildLeg(float x, float y, float z, float w, float h, float depth, float footLength) {
        ModelRenderer leg = new ModelRenderer(this, 0, 0);
        leg.addBox(-w / 2.0F, 0.0F, -depth / 2.0F, w, h, depth);
        leg.setPos(x, y, z);
        body.addChild(leg);

        ModelRenderer foot = new ModelRenderer(this, 0, 0);
        foot.addBox(-w / 2.0F - 0.2F, 0.0F, -footLength / 2.0F - 1.2F, w + 0.4F, 0.9F, footLength + 0.6F);
        foot.setPos(0.0F, h - 0.3F, -1.0F);
        leg.addChild(foot);

        for (int c = -1; c <= 1; c++) {
            ModelRenderer claw = new ModelRenderer(this, 0, 64);
            claw.addBox(-0.42F, 0.0F, -0.9F, 0.84F, 0.85F, 1.3F);
            claw.setPos(c * (w / 2.0F - 0.1F), 0.1F, -footLength / 2.0F - 1.5F);
            foot.addChild(claw);
        }
        return leg;
    }

    @Override
    public void setupAnim(InfectedDragonEntity entity, float limbSwing, float limbSwingAmount,
            float ageInTicks, float netHeadYaw, float headPitch) {
        boolean airborne = entity.isFlying();
        boolean sitting = entity.isInSittingPose();
        float amp = MathHelper.clamp(limbSwingAmount, 0.0F, 1.0F);
        float walkPhase = limbSwing * 0.6662F;
        float bodyY = (sitting ? 14.9F : 14.0F)
                + (airborne ? 0.0F : MathHelper.cos(walkPhase * 2.0F) * 0.12F * amp);
        float bodyZ = sitting ? 1.0F : 0.0F;
        float bodyX = sitting ? -0.14F : (airborne ? -0.05F : 0.0F);

        // ---- wings ----
        // Grounded: Ice and Fire ground pose - upper arm to the elbow, forearm down to the wrist
        // claw planted on the ground, four fingers fanning up and back with their membrane panels.
        // Walking swings both wing arms slightly and opposite to the hind legs; sitting folds the
        // wings a little higher; flight sweeps them out sideways and flaps around the shoulder.
        float stride = MathHelper.cos(walkPhase) * amp;
        float flap = MathHelper.cos(ageInTicks * 0.85F) * 0.28F;
        for (int s = 0; s < 2; s++) {
            int side = s == 0 ? 1 : -1;
            ModelRenderer arm = side > 0 ? wingArmRight : wingArmLeft;
            ModelRenderer fore = side > 0 ? wingForeRight : wingForeLeft;
            if (airborne) {
                arm.xRot = ARM_X_FLY + flap * 0.25F;
                arm.yRot = 0.0F;
                arm.zRot = side * (ARM_Z_FLY - flap);
                fore.xRot = 0.0F;
                fore.zRot = side * FORE_Z_FLY;
            } else if (sitting) {
                arm.xRot = ARM_X_SIT;
                arm.yRot = side * ARM_Y_SIT;
                arm.zRot = side * ARM_Z_SIT;
                fore.xRot = FORE_X_SIT;
                fore.zRot = side * FORE_Z_SIT;
            } else {
                arm.xRot = ARM_X_REST - side * stride * 0.09F;
                arm.yRot = side * ARM_Y_REST;
                arm.zRot = side * ARM_Z_REST;
                fore.xRot = FORE_X_REST + side * stride * 0.05F;
                fore.zRot = side * FORE_Z_REST;
            }
        }

        // ---- head and neck: neck raised, head held almost level and slightly up ----
        // Negative xRot raises the neck (-Z tilts towards -Y, which is up in model space).
        float yaw = netHeadYaw * ((float) Math.PI / 180F);
        neck.yRot = yaw * 0.55F;
        head.yRot = yaw * 0.45F;
        neck.xRot = (sitting ? -1.00F : -0.92F) - MathHelper.cos(ageInTicks * 0.07F) * 0.025F;
        head.xRot = (sitting ? 1.14F : 1.06F) + headPitch * ((float) Math.PI / 180F) * 0.6F;

        // Gentle jaw motion; panting a little while flying.
        jaw.xRot = 0.10F + MathHelper.sin(ageInTicks * 0.08F) * 0.035F + (airborne ? 0.10F : 0.0F);

        // ---- tail sway ----
        float tailSway = MathHelper.cos(ageInTicks * 0.09F) * 0.14F;
        tail1.yRot = tailSway * 0.5F;
        tail2.yRot = tailSway * 0.8F;
        tail3.yRot = tailSway * 1.1F;
        tail4.yRot = tailSway * 1.4F;
        float tailLift = airborne ? 0.12F : 0.0F;
        tail1.xRot = 0.10F + tailLift + MathHelper.cos(ageInTicks * 0.07F) * 0.03F;
        tail2.xRot = 0.12F + tailLift * 0.5F;
        tail3.xRot = -0.14F - tailLift * 0.4F;
        tail4.xRot = -0.20F - tailLift * 0.3F;

        // ---- hind legs ----
        if (airborne) {
            float dangle = MathHelper.cos(ageInTicks * 0.2F) * 0.12F;
            legBackRight.xRot = 0.42F - dangle;
            legBackLeft.xRot = 0.42F + dangle;
        } else if (sitting) {
            legBackRight.xRot = 0.72F;
            legBackLeft.xRot = 0.72F;
        } else {
            float swing = MathHelper.cos(walkPhase) * 0.95F * amp;
            // Positive xRot swings a hanging leg backwards; left hind goes forward with right wing.
            legBackLeft.xRot = -swing;
            legBackRight.xRot = swing;
        }

        // Lower the torso onto the haunches while sitting; small bob while walking on wings.
        body.y = bodyY;
        body.z = bodyZ;
        body.xRot = bodyX;
    }

    @Override
    public void renderToBuffer(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight,
            int packedOverlay, float red, float green, float blue, float alpha) {
        body.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
