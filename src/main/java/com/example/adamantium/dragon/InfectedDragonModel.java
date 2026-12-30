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
    private final ModelRenderer tail1;
    private final ModelRenderer tail2;
    private final ModelRenderer tail3;
    private final ModelRenderer tail4;
    private final ModelRenderer legBackRight;
    private final ModelRenderer legBackLeft;

    /**
     * Wing kinematics copied from the Ice and Fire hatchling: each wing is one big upright hand-fan
     * (a sail) whose hub sits high on the flank just behind the shoulder, joined to the shoulder by
     * a short thick wing base. All fingers lie in a single plane tilted slightly outboard (yaw 0.75
     * from straight back): the leading support finger runs down to a broad paw and a claw planted
     * on the ground and steps like a front leg, while fingers 1..6 radiate upward and backward from
     * the hub, membrane panels fill every gap between neighbouring fingers, and the fan reads as a
     * solid sail with slightly protruding bone claw tips. In flight the fan spreads out sideways
     * almost horizontally and the whole fan flaps gently.
     */
    private static final float SHOULDER_X = 2.8F;
    private static final float SHOULDER_Y = -3.0F;
    private static final float SHOULDER_Z = -2.2F;
    private static final float HUB_X = 3.8F;
    private static final float HUB_Y = -1.8F;
    private static final float HUB_Z = -1.2F;

    /** Support finger (index 0) rest target on the ground, world coordinates of the right wing. */
    private static final float SUPPORT_X = 5.9F;
    private static final float SUPPORT_Y = 23.9F;
    private static final float SUPPORT_Z = 1.1F;
    /**
     * Fan fingers 1..6 (index 0 is the ground support): elevation (+ up), yaw (+X out), length.
     * All ribs have almost the same radius (about the hub-to-ground-claw distance), so the fan is a
     * round peacock hand-fan spread over ~140 degrees from the ground claw up to +64 degrees.
     */
    private static final float[] FINGER_ELEV = {0.0F, -0.83F, -0.47F, -0.09F, 0.31F, 0.72F, 1.12F};
    private static final float[] FINGER_YAW = {0.0F, 0.70F, 0.70F, 0.70F, 0.70F, 0.70F, 0.70F};
    private static final float[] FINGER_LEN = {12.6F, 12.8F, 13.2F, 13.6F, 13.8F, 13.5F, 12.8F};
    private static final float SIT_EFAC = 0.93F;
    /** Flight: the same fan flattened almost horizontally and spread to the side, flapping as a whole. */
    private static final float[] FLY_ELEV = {0.02F, 0.06F, 0.10F, 0.12F, 0.10F, 0.05F, 0.0F};
    private static final float[] FLY_YAW = {1.42F, 1.885F, 1.676F, 1.326F, 0.908F, 0.489F, 0.140F};
    /** Panel geometry (chord across the gap, length along the bisector) for ground and flight. */
    private static final float[] GROUND_PANEL_CHORD = new float[6];
    private static final float[] GROUND_PANEL_LEN = new float[6];
    private static final float[] FLY_PANEL_CHORD = new float[6];
    private static final float[] FLY_PANEL_LEN = new float[6];

    static {
        // Rest pose of the support finger (walking, stride 0, body at y = 14): hub -> ground target.
        float sdx = SUPPORT_X - HUB_X;
        float sdy = SUPPORT_Y - (14.0F + HUB_Y);
        float sdz = SUPPORT_Z - HUB_Z;
        float sl = MathHelper.sqrt(sdx * sdx + sdy * sdy + sdz * sdz);
        float se = -(float) Math.asin(sdy / sl);
        float sp = (float) Math.atan2(sdx, sdz);
        for (int i = 0; i < 6; i++) {
            float g0 = Math.min(FINGER_LEN[i], FINGER_LEN[i + 1]) * 0.88F;
            float e0 = i == 0 ? se : FINGER_ELEV[i];
            float p0 = i == 0 ? sp : FINGER_YAW[i];
            float gap = panelGap(e0, p0, FINGER_ELEV[i + 1], FINGER_YAW[i + 1]);
            GROUND_PANEL_CHORD[i] = gap * g0;
            GROUND_PANEL_LEN[i] = g0 * MathHelper.sqrt(Math.max(0.0F, 1.0F - gap * gap * 0.25F));
            float f0 = Math.min(FINGER_LEN[i], FINGER_LEN[i + 1]) * 0.88F;
            float fgap = panelGap(FLY_ELEV[i], FLY_YAW[i], FLY_ELEV[i + 1], FLY_YAW[i + 1]);
            FLY_PANEL_CHORD[i] = fgap * f0;
            FLY_PANEL_LEN[i] = f0 * MathHelper.sqrt(Math.max(0.0F, 1.0F - fgap * fgap * 0.25F));
        }
    }

    private ModelRenderer[] fanFingersRight;
    private ModelRenderer[] fanFingersLeft;
    private ModelRenderer[] groundPanelsRight;
    private ModelRenderer[] groundPanelsLeft;
    private ModelRenderer[] flyPanelsRight;
    private ModelRenderer[] flyPanelsLeft;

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
     * Builds one wing as body children: a thick wing base box spanning shoulder -> hub, seven fan
     * finger boxes (index 0 is the walking support finger with a foot pad and a larger claw, all
     * fingers carry a bone claw at the tip as children), plus two sets of membrane panels (ground
     * pose and flat flight pose) which are swapped by visibility in setupAnim.
     */
    private void buildWing(int side) {
        ModelRenderer base = new ModelRenderer(this, 0, 0);
        poseAxis(base, side * SHOULDER_X, SHOULDER_Y, SHOULDER_Z,
                HUB_X - SHOULDER_X, HUB_Y - SHOULDER_Y, HUB_Z - SHOULDER_Z, side);
        float bdx = HUB_X - SHOULDER_X;
        float bdy = HUB_Y - SHOULDER_Y;
        float bdz = HUB_Z - SHOULDER_Z;
        base.addBox(-1.15F, -1.0F, 0.0F, 2.3F, 2.0F,
                MathHelper.sqrt(bdx * bdx + bdy * bdy + bdz * bdz) + 0.4F);
        body.addChild(base);

        ModelRenderer[] fingers = new ModelRenderer[FINGER_LEN.length];
        for (int i = 0; i < FINGER_LEN.length; i++) {
            float len = FINGER_LEN[i];
            // Pale bone ribs like the Ice and Fire hatchling, standing out against the violet membrane.
            ModelRenderer finger = new ModelRenderer(this, 0, 64);
            float th = i == 0 ? 0.72F : 0.55F;
            finger.addBox(-th, -th, 0.0F, th * 2.0F, th * 2.0F, len);
            if (i == 0) {
                ModelRenderer pad = new ModelRenderer(this, 0, 0);
                pad.addBox(-1.05F, -0.8F, len - 1.2F, 2.1F, 1.6F, 1.5F);
                finger.addChild(pad);
            }
            ModelRenderer claw = new ModelRenderer(this, 0, 64);
            if (i == 0) {
                claw.setPos(0.0F, 0.0F, len - 0.25F);
                claw.addBox(-0.6F, -0.5F, 0.0F, 1.2F, 1.0F, 2.0F);
            } else {
                claw.setPos(0.0F, 0.0F, len - 0.2F);
                claw.addBox(-0.42F, -0.38F, 0.0F, 0.84F, 0.76F, 1.4F);
            }
            finger.addChild(claw);
            body.addChild(finger);
            fingers[i] = finger;
        }

        ModelRenderer[] ground = new ModelRenderer[6];
        ModelRenderer[] fly = new ModelRenderer[6];
        for (int i = 0; i < 6; i++) {
            ModelRenderer panel = new ModelRenderer(this, 64, 0);
            float c = GROUND_PANEL_CHORD[i];
            panel.addBox(-0.3F, -c * 0.5F, 0.3F, 0.6F, c, GROUND_PANEL_LEN[i]);
            body.addChild(panel);
            ground[i] = panel;

            ModelRenderer flat = new ModelRenderer(this, 64, 0);
            float fc = FLY_PANEL_CHORD[i];
            flat.addBox(-0.3F, -fc * 0.5F, 0.3F, 0.6F, fc, FLY_PANEL_LEN[i]);
            flat.visible = false;
            body.addChild(flat);
            fly[i] = flat;
        }

        if (side > 0) {
            fanFingersRight = fingers;
            groundPanelsRight = ground;
            flyPanelsRight = fly;
        } else {
            fanFingersLeft = fingers;
            groundPanelsLeft = ground;
            flyPanelsLeft = fly;
        }
    }

    /** Places a renderer at (x, y, z) with its local +Z pointing along the mirrored direction. */
    private static void poseAxis(ModelRenderer renderer, float x, float y, float z,
            float dx, float dy, float dz, int side) {
        float[] e = axisEuler(dx, dy, dz);
        renderer.setPos(x, y, z);
        renderer.xRot = e[0];
        renderer.yRot = side * e[1];
        renderer.zRot = side * e[2];
    }

    /** Euler angles (xRot, yRot, zRot) that make local +Z point along the given right-side vector. */
    private static float[] axisEuler(float dx, float dy, float dz) {
        float l = MathHelper.sqrt(dx * dx + dy * dy + dz * dz);
        float zx = dx / l;
        float zy = dy / l;
        float zz = dz / l;
        // x = normalize(cross(z, up)) with up = (0, -1, 0)
        float xx = zz;
        float xy = 0.0F;
        float xz = -zx;
        float xl = MathHelper.sqrt(xx * xx + xz * xz);
        if (xl < 1.0E-4F) {
            xx = 1.0F;
            xz = 0.0F;
        } else {
            xx /= xl;
            xz /= xl;
        }
        // y = cross(z, x)
        float yx = zy * xz - zz * xy;
        float yy = zz * xx - zx * xz;
        float yz = zx * xy - zy * xx;
        // R = [x y z]; euler for Rz(zRot) * Ry(yRot) * Rx(xRot)
        float ex = (float) Math.atan2(zy, zz);
        float ey = (float) Math.asin(Math.max(-1.0F, Math.min(1.0F, -zx)));
        float ez = (float) Math.atan2(yx, xx);
        return new float[] {ex, ey, ez};
    }

    /** Width of the angular gap between two fingers: |d1 - d0| perpendicular to the bisector. */
    private static float panelGap(float e0, float p0, float e1, float p1) {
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
        return MathHelper.sqrt(ox * ox + oy * oy + oz * oz);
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
        // Grounded: every wing is a fan hinged at the flank hub. Finger 0 is the support finger:
        // it is aimed from the hub at a paw target on the ground which slides forward/back and
        // lifts while stepping, so the wing walks like a front leg. Fingers 1..6 and the membrane
        // panels keep the Ice and Fire fan spread out/up/back. Flight: the fan is swept flat almost
        // in the horizontal plane and flaps as a whole around the hub.
        float stride = MathHelper.cos(walkPhase) * amp;
        float flapElev = airborne ? MathHelper.cos(ageInTicks * 0.85F) * 0.36F : 0.0F;
        float sitScale = sitting ? SIT_EFAC : 1.0F;
        float[] fanElev = new float[FINGER_LEN.length];
        float[] fanYaw = new float[FINGER_LEN.length];
        for (int s = 0; s < 2; s++) {
            int side = s == 0 ? 1 : -1;
            float hx = side * HUB_X;
            float hy = HUB_Y;
            float hz = HUB_Z;
            if (airborne) {
                for (int i = 0; i < FINGER_LEN.length; i++) {
                    fanElev[i] = FLY_ELEV[i] + flapElev;
                    fanYaw[i] = FLY_YAW[i];
                }
            } else {
                for (int i = 1; i < FINGER_LEN.length; i++) {
                    fanElev[i] = FINGER_ELEV[i] * sitScale;
                    fanYaw[i] = FINGER_YAW[i];
                }
                // Ground target of the support paw: swings with the diagonal stride, lifts when
                // moving forward; converted from world space into body-local space.
                float tx = side * SUPPORT_X;
                float ty = SUPPORT_Y - 1.4F * Math.max(0.0F, -side * stride);
                float tz = SUPPORT_Z + 2.4F * side * stride;
                float dy0 = ty - bodyY;
                float dz0 = tz - bodyZ;
                float cb = MathHelper.cos(bodyX);
                float sb = MathHelper.sin(bodyX);
                float ly = dy0 * cb + dz0 * sb;
                float lz = -dy0 * sb + dz0 * cb;
                float dx = tx - hx;
                float dy = ly - hy;
                float dz = lz - hz;
                float len = MathHelper.sqrt(dx * dx + dy * dy + dz * dz);
                float ratio = Math.max(-1.0F, Math.min(1.0F, dy / len));
                fanElev[0] = -(float) Math.asin(ratio);
                fanYaw[0] = (float) Math.atan2(dx, dz);
            }

            ModelRenderer[] fingers = side > 0 ? fanFingersRight : fanFingersLeft;
            for (int i = 0; i < FINGER_LEN.length; i++) {
                fingers[i].setPos(hx, hy, hz);
                fingers[i].xRot = fanElev[i];
                // Grounded support finger yaw is already computed with the side sign included.
                fingers[i].yRot = (!airborne && i == 0) ? fanYaw[0] : side * fanYaw[i];
                fingers[i].zRot = 0.0F;
            }

            ModelRenderer[] ground = side > 0 ? groundPanelsRight : groundPanelsLeft;
            ModelRenderer[] flat = side > 0 ? flyPanelsRight : flyPanelsLeft;
            for (int i = 0; i < 6; i++) {
                ground[i].visible = !airborne;
                flat[i].visible = airborne;
            }
            if (airborne) {
                for (int i = 0; i < 6; i++) {
                    posePanel(flat[i], side, hx, hy, hz,
                            fanElev[i], fanYaw[i], fanElev[i + 1], fanYaw[i + 1]);
                }
            } else {
                for (int i = 0; i < 6; i++) {
                    float p0 = i == 0 ? fanYaw[0] * side : fanYaw[i];
                    posePanel(ground[i], side, hx, hy, hz, fanElev[i], p0, fanElev[i + 1], fanYaw[i + 1]);
                }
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
