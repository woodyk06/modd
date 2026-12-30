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
 * UV atlas (128x128): scales 0..64 x 0..64, wing membrane 64..128 x 0..32,
 * bone (horns, claws, plates) 0..16 x 64..80, eyes 16..48 x 64..96.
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
    private ModelRenderer wingRight;
    private ModelRenderer wingLeft;
    private ModelRenderer elbowRight;
    private ModelRenderer elbowLeft;
    private ModelRenderer palmRight;
    private ModelRenderer palmLeft;
    private ModelRenderer clawRight;
    private ModelRenderer clawLeft;
    private final ModelRenderer tail1;
    private final ModelRenderer tail2;
    private final ModelRenderer tail3;
    private final ModelRenderer tail4;
    private final ModelRenderer legBackRight;
    private final ModelRenderer legBackLeft;

    /**
     * Wing kinematics (Ice and Fire style): the wing leaves the shoulder on top of the back, bends
     * at the middle elbow out to the side, and its forearm runs down to the wrist whose claw rests
     * on the ground and is used as a front paw when walking. From the elbow bend a fan of finger
     * bones spreads out horizontally to the side and back like an open wing; thin membrane panels
     * fill the gaps between neighbouring fingers.
     */
    private static final float ARM1 = 5.48F;  // shoulder -> elbow (bend out to the side)
    private static final float ARM2 = 15.41F; // elbow -> wrist (planted on the ground as support)
    private static final float SHOULDER_X = 3.2F;
    private static final float SHOULDER_Y = -3.5F;
    private static final float SHOULDER_Z = -2.5F;

    /** Fan finger elevation (negative = dipped down), sideways yaw from +Z towards +X, plus length. */
    private static final float[] FINGER_ELEV = {-0.22F, -0.08F, 0.04F, 0.12F, 0.18F, 0.24F};
    private static final float[] FINGER_YAW = {1.65F, 1.38F, 1.10F, 0.82F, 0.56F, 0.30F};
    private static final float[] FINGER_LEN = {14.0F, 16.0F, 16.5F, 15.5F, 12.5F, 8.5F};
    /** Flight: fingers lie flat in the horizontal plane, spread by yaw from leading edge back. */
    private static final float FLY_PHI0 = 1.18F;
    private static final float FLY_DPHI = 0.17F;
    /** Membrane panel length and gap (chord) between the neighbouring fingers. */
    private static final float[] PANEL_LEN = new float[5];
    private static final float[] PANEL_CHORD = new float[5];

    static {
        for (int i = 0; i < PANEL_LEN.length; i++) {
            PANEL_LEN[i] = Math.min(FINGER_LEN[i], FINGER_LEN[i + 1]) * 0.94F;
            float e0 = FINGER_ELEV[i];
            float p0 = FINGER_YAW[i];
            float e1 = FINGER_ELEV[i + 1];
            float p1 = FINGER_YAW[i + 1];
            float c0 = MathHelper.cos(e0);
            float c1 = MathHelper.cos(e1);
            float d0x = MathHelper.sin(p0) * c0;
            float d0y = -MathHelper.sin(e0);
            float d0z = MathHelper.cos(p0) * c0;
            float d1x = MathHelper.sin(p1) * c1;
            float d1y = -MathHelper.sin(e1);
            float d1z = MathHelper.cos(p1) * c1;
            float zx = d0x + d1x;
            float zy = d0y + d1y;
            float zz = d0z + d1z;
            float zl = MathHelper.sqrt(zx * zx + zy * zy + zz * zz);
            zx /= zl;
            zy /= zl;
            zz /= zl;
            float ox = d1x - d0x;
            float oy = d1y - d0y;
            float oz = d1z - d0z;
            float dot = ox * zx + oy * zy + oz * zz;
            ox -= dot * zx;
            oy -= dot * zy;
            oz -= dot * zz;
            PANEL_CHORD[i] = MathHelper.sqrt(ox * ox + oy * oy + oz * oz) * PANEL_LEN[i];
        }
    }

    private ModelRenderer[] fanFingersRight;
    private ModelRenderer[] fanFingersLeft;
    private ModelRenderer[] fanPanelsRight;
    private ModelRenderer[] fanPanelsLeft;

    /** Right-wing arm pose constants; the left wing mirrors them (negated yRot / zRot). */
    private static final float[] WALK_ROOT = {0.374F, 1.230F};
    private static final float[] WALK_ELBOW = {-1.647F, -0.169F, 0.067F};
    private static final float[] SIT_ROOT = {0.374F, 1.230F};
    private static final float[] SIT_ELBOW = {-1.647F, -0.169F, 0.067F};
    private static final float[] FLY_ROOT = {0.0F, 1.571F};
    private static final float[] FLY_ELBOW = {-0.046F, -0.390F, 0.033F};
    /** Orientation of the white walking claw pointing forward along the ground. */
    private static final float CLAW_PITCH = 2.981F;
    private static final float CLAW_YAW = 0.061F;
    private static final float CLAW_ROLL = -3.142F;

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

        // ---- wings: bent at the middle, the wrist claw walks on the ground, the fan lies along the flank ----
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
     * Builds one wing. The root bone at the shoulder and the elbow bone at (0,0,ARM1) carry the
     * arm boxes along their local +Z; their fixed Euler angles are chosen per state in setupAnim
     * so that the wrist (ARM2 further along the elbow) rests on the ground. The palm and the white
     * walking claw are body children moved to the computed wrist every frame; the fan of finger
     * bones / membrane panels are body children moved to the elbow bend (hub) every frame, so the
     * whole wing is posed freely: bones along +Z tilted by xRot (elevation) and yawed by yRot.
     */
    private void buildWing(int side) {
        ModelRenderer root = new ModelRenderer(this, 0, 0);
        root.setPos(side * SHOULDER_X, SHOULDER_Y, SHOULDER_Z);
        root.addBox(-0.9F, -0.9F, 0.0F, 1.8F, 1.8F, ARM1);
        body.addChild(root);

        ModelRenderer elbow = new ModelRenderer(this, 0, 0);
        elbow.setPos(0.0F, 0.0F, ARM1);
        elbow.addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, ARM2);
        root.addChild(elbow);

        // Wrist pad planted on the ground like a paw.
        ModelRenderer palm = new ModelRenderer(this, 0, 0);
        palm.addBox(-1.2F, -0.9F, -1.3F, 2.4F, 1.8F, 2.6F);
        body.addChild(palm);

        // White walking claw that points forward from the wrist and rests on the ground.
        ModelRenderer claw = new ModelRenderer(this, 0, 64);
        claw.addBox(-0.6F, -0.55F, 0.0F, 1.2F, 1.1F, 2.9F);
        body.addChild(claw);

        ModelRenderer[] fingers = new ModelRenderer[FINGER_ELEV.length];
        for (int i = 0; i < FINGER_ELEV.length; i++) {
            ModelRenderer finger = new ModelRenderer(this, 0, 0);
            finger.addBox(-0.55F, -0.55F, 0.0F, 1.1F, 1.1F, FINGER_LEN[i]);
            body.addChild(finger);
            fingers[i] = finger;
        }

        ModelRenderer[] panels = new ModelRenderer[PANEL_LEN.length];
        for (int i = 0; i < PANEL_LEN.length; i++) {
            float chord = PANEL_CHORD[i];
            ModelRenderer panel = new ModelRenderer(this, 64, 0);
            panel.addBox(-0.3F, -chord * 0.5F, 0.4F, 0.6F, chord, PANEL_LEN[i]);
            body.addChild(panel);
            panels[i] = panel;
        }

        if (side > 0) {
            wingRight = root;
            elbowRight = elbow;
            palmRight = palm;
            clawRight = claw;
            fanFingersRight = fingers;
            fanPanelsRight = panels;
        } else {
            wingLeft = root;
            elbowLeft = elbow;
            palmLeft = palm;
            clawLeft = claw;
            fanFingersLeft = fingers;
            fanPanelsLeft = panels;
        }
    }

    /** Rotates a vector by the Euler angles (xRot, then yRot, then zRot) like ModelRenderer does. */
    private static float[] rotate(float xr, float yr, float zr, float vx, float vy, float vz) {
        float cx = MathHelper.cos(xr);
        float sx = MathHelper.sin(xr);
        float y1 = vy * cx - vz * sx;
        float z1 = vy * sx + vz * cx;
        float cy = MathHelper.cos(yr);
        float sy = MathHelper.sin(yr);
        float x2 = vx * cy + z1 * sy;
        float z2 = -vx * sy + z1 * cy;
        float cz = MathHelper.cos(zr);
        float sz = MathHelper.sin(zr);
        return new float[] {x2 * cz - y1 * sz, x2 * sz + y1 * cz, z2};
    }

    /**
     * Places a membrane panel at the fan hub so that its length runs along the bisector of two
     * neighbouring fingers and its chord spans the gap between them (right-wing math, mirrored by
     * side for the left wing).
     */
    private static void posePanel(ModelRenderer panel, int side, float px, float py, float pz,
            float e0, float p0, float e1, float p1) {
        float c0 = MathHelper.cos(e0);
        float c1 = MathHelper.cos(e1);
        float d0x = MathHelper.sin(p0) * c0;
        float d0y = -MathHelper.sin(e0);
        float d0z = MathHelper.cos(p0) * c0;
        float d1x = MathHelper.sin(p1) * c1;
        float d1y = -MathHelper.sin(e1);
        float d1z = MathHelper.cos(p1) * c1;
        float zx = d0x + d1x;
        float zy = d0y + d1y;
        float zz = d0z + d1z;
        float zl = MathHelper.sqrt(zx * zx + zy * zy + zz * zz);
        zx /= zl;
        zy /= zl;
        zz /= zl;
        float ox = d1x - d0x;
        float oy = d1y - d0y;
        float oz = d1z - d0z;
        float dot = ox * zx + oy * zy + oz * zz;
        ox -= dot * zx;
        oy -= dot * zy;
        oz -= dot * zz;
        float ol = MathHelper.sqrt(ox * ox + oy * oy + oz * oz);
        if (ol < 1.0E-4F) {
            ox = 1.0F;
            oy = 0.0F;
            oz = 0.0F;
        } else {
            ox /= ol;
            oy /= ol;
            oz /= ol;
        }
        // panel local axes: Y = chord direction (finger to finger), Z = bisector, X = Y x Z
        float xx = oy * zz - oz * zy;
        float xy = oz * zx - ox * zz;
        float xz = ox * zy - oy * zx;
        float ex = (float) Math.atan2(oz, zz);
        float ey = (float) Math.asin(Math.max(-1.0F, Math.min(1.0F, -xz)));
        float ez = (float) Math.atan2(xy, xx);
        panel.setPos(px, py, pz);
        panel.xRot = ex;
        panel.yRot = side * ey;
        panel.zRot = side * ez;
    }

    /** Computes the elbow bend (hub) and the wrist in body-local space. */
    private static void wingJoints(float side, float rx, float ry, float rz, float ex, float ey, float ez,
            float[] hub, float[] wrist) {
        float[] a = rotate(rx, ry, rz, 0.0F, 0.0F, ARM1);
        hub[0] = side * SHOULDER_X + a[0];
        hub[1] = SHOULDER_Y + a[1];
        hub[2] = SHOULDER_Z + a[2];
        float[] b = rotate(ex, ey, ez, 0.0F, 0.0F, ARM2);
        float[] c = rotate(rx, ry, rz, b[0], b[1], b[2]);
        wrist[0] = hub[0] + c[0];
        wrist[1] = hub[1] + c[1];
        wrist[2] = hub[2] + c[2];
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
        boolean airborne = !entity.isOnGround();
        boolean sitting = entity.isInSittingPose();
        float amp = MathHelper.clamp(limbSwingAmount, 0.0F, 1.0F);
        float walkPhase = limbSwing * 0.6662F;

        // ---- wings ----
        // Grounded: shoulder on top of the back -> upper arm bent at the middle elbow -> forearm
        // running down to the wrist, whose claw rests on the ground and steps alternately with the
        // hind legs; the fan of fingers / membrane hangs from the elbow bend down along the flank
        // to the ground, sweeping towards the tail base. Flight: arms spread horizontally and flap,
        // fan flattened and swept outward.
        float breathe = MathHelper.cos(ageInTicks * 0.06F) * 0.02F;
        float stride = MathHelper.cos(walkPhase) * amp;
        float flap = MathHelper.cos(ageInTicks * 0.85F) * 0.45F;
        float efac;
        float[] hubPos = new float[3];
        float[] wristPos = new float[3];
        for (int s = 0; s < 2; s++) {
            int side = s == 0 ? 1 : -1;
            float rx;
            float ry;
            float rz;
            float ex;
            float ey;
            float ez;
            if (airborne) {
                rx = FLY_ROOT[0];
                ry = side * FLY_ROOT[1];
                rz = -side * (0.05F + flap);
                ex = FLY_ELBOW[0];
                ey = side * FLY_ELBOW[1];
                ez = side * FLY_ELBOW[2];
                efac = 1.0F;
            } else if (sitting) {
                rx = SIT_ROOT[0] + breathe;
                ry = side * SIT_ROOT[1];
                rz = 0.0F;
                ex = SIT_ELBOW[0];
                ey = side * SIT_ELBOW[1];
                ez = side * SIT_ELBOW[2];
                efac = 0.92F;
            } else {
                float step = side > 0 ? stride : -stride;
                rx = WALK_ROOT[0] + 0.10F * Math.max(0.0F, step) + breathe;
                ry = side * WALK_ROOT[1] + 0.18F * stride;
                rz = 0.0F;
                ex = WALK_ELBOW[0];
                ey = side * WALK_ELBOW[1];
                ez = side * WALK_ELBOW[2];
                efac = 1.0F;
            }
            ModelRenderer root = side > 0 ? wingRight : wingLeft;
            ModelRenderer fore = side > 0 ? elbowRight : elbowLeft;
            ModelRenderer palm = side > 0 ? palmRight : palmLeft;
            ModelRenderer claw = side > 0 ? clawRight : clawLeft;
            root.xRot = rx;
            root.yRot = ry;
            root.zRot = rz;
            fore.xRot = ex;
            fore.yRot = ey;
            fore.zRot = ez;

            wingJoints(side, rx, ry, rz, ex, ey, ez, hubPos, wristPos);
            float hx = hubPos[0];
            float hy = hubPos[1];
            float hz = hubPos[2];
            float wx = wristPos[0];
            float wy = wristPos[1];
            float wz = wristPos[2];
            palm.setPos(wx, wy, wz);
            claw.setPos(wx + 0.02F * side, wy + 0.26F, wz - 0.42F);
            claw.xRot = CLAW_PITCH;
            claw.yRot = side * CLAW_YAW;
            claw.zRot = side * CLAW_ROLL;

            ModelRenderer[] fingers = side > 0 ? fanFingersRight : fanFingersLeft;
            for (int i = 0; i < FINGER_ELEV.length; i++) {
                fingers[i].setPos(hx, hy, hz);
                fingers[i].zRot = 0.0F;
                if (airborne) {
                    fingers[i].xRot = 0.0F;
                    fingers[i].yRot = side * (FLY_PHI0 - i * FLY_DPHI);
                } else {
                    fingers[i].xRot = FINGER_ELEV[i] * efac;
                    fingers[i].yRot = side * FINGER_YAW[i];
                }
            }
            ModelRenderer[] panels = side > 0 ? fanPanelsRight : fanPanelsLeft;
            for (int i = 0; i < PANEL_LEN.length; i++) {
                float e0;
                float p0;
                float e1;
                float p1;
                if (airborne) {
                    e0 = 0.0F;
                    e1 = 0.0F;
                    p0 = FLY_PHI0 - i * FLY_DPHI;
                    p1 = FLY_PHI0 - (i + 1) * FLY_DPHI;
                } else {
                    e0 = FINGER_ELEV[i] * efac;
                    e1 = FINGER_ELEV[i + 1] * efac;
                    p0 = FINGER_YAW[i];
                    p1 = FINGER_YAW[i + 1];
                }
                posePanel(panels[i], side, hx, hy, hz, e0, p0, e1, p1);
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
        body.y = (sitting ? 14.9F : 14.0F) + (airborne ? 0.0F : MathHelper.cos(walkPhase * 2.0F) * 0.12F * amp);
        body.z = sitting ? 1.0F : 0.0F;
        body.xRot = sitting ? -0.14F : (airborne ? -0.05F : 0.0F);
    }

    @Override
    public void renderToBuffer(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight,
            int packedOverlay, float red, float green, float blue, float alpha) {
        body.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
