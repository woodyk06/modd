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
    private final ModelRenderer wingRight;
    private final ModelRenderer wingLeft;
    private final ModelRenderer wristRight;
    private final ModelRenderer wristLeft;
    private final ModelRenderer tail1;
    private final ModelRenderer tail2;
    private final ModelRenderer tail3;
    private final ModelRenderer tail4;
    private final ModelRenderer legBackRight;
    private final ModelRenderer legBackLeft;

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
        eyeRight.addBox(0.0F, -1.05F, -1.4F, 0.5F, 2.1F, 2.8F);
        eyeRight.setPos(3.05F, -0.55F, -3.0F);
        eyeRight.zRot = 0.20F;
        head.addChild(eyeRight);

        eyeLeft = new ModelRenderer(this, 24, 64);
        eyeLeft.addBox(-0.5F, -1.05F, -1.4F, 0.5F, 2.1F, 2.8F);
        eyeLeft.setPos(-3.05F, -0.55F, -3.0F);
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

        // ---- wings ----
        wingRight = new ModelRenderer(this, 0, 0);
        wingRight.setPos(3.4F, -1.6F, -4.2F);
        wristRight = buildWing(wingRight, 1);
        body.addChild(wingRight);

        wingLeft = new ModelRenderer(this, 0, 0);
        wingLeft.setPos(-3.4F, -1.6F, -4.2F);
        wristLeft = buildWing(wingLeft, -1);
        body.addChild(wingLeft);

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
     * Builds one wing: a long upper arm bone reaching out from the shoulder, a wrist node and a
     * flat fan of membrane panels with finger bones. The arm is 12.5 units long so that, when
     * rotated down, the wrist reaches the ground and serves as the dragon's front paw.
     * sign = +1 for the right wing (+X), -1 for the left wing (-X); boxes are written in local
     * coordinates so the left wing is a true mirror of the right one.
     */
    private ModelRenderer buildWing(ModelRenderer root, int sign) {
        ModelRenderer arm = new ModelRenderer(this, 0, 0);
        arm.addBox(sign > 0 ? 0.0F : -12.5F, -1.1F, -1.5F, 12.5F, 2.2F, 3.0F);
        root.addChild(arm);

        ModelRenderer wrist = new ModelRenderer(this, 0, 0);
        wrist.setPos(sign * 12.5F, 0.0F, 0.0F);
        root.addChild(wrist);

        // Wrist pad / palm that plants on the ground like a paw.
        ModelRenderer palm = new ModelRenderer(this, 0, 0);
        palm.addBox(sign > 0 ? -1.6F : -1.0F, -1.3F, -1.4F, 2.6F, 2.6F, 2.8F);
        wrist.addChild(palm);

        // Leading finger: the long leading edge of the wing ending in a hooked claw.
        ModelRenderer finger1 = new ModelRenderer(this, 0, 0);
        finger1.addBox(sign > 0 ? 0.0F : -16.0F, -0.7F, -0.9F, 16.0F, 1.4F, 1.8F);
        finger1.yRot = sign * 0.0F;
        wrist.addChild(finger1);

        ModelRenderer wingClaw = new ModelRenderer(this, 0, 64);
        wingClaw.addBox(-1.0F, -0.6F, -0.9F, 2.5F, 1.2F, 1.8F);
        wingClaw.setPos(sign * 15.4F, 0.0F, 0.0F);
        wingClaw.xRot = 0.15F;
        finger1.addChild(wingClaw);

        // Flat membrane fan sweeping backwards around the vertical axis.
        float[] angles = {0.12F, 0.40F, 0.72F, 1.04F, 1.34F};
        float[] lengths = {15.0F, 13.0F, 11.0F, 9.0F, 6.5F};
        float[] widths = {7.5F, 8.5F, 8.5F, 7.5F, 6.0F};
        for (int i = 0; i < angles.length; i++) {
            float len = lengths[i];
            ModelRenderer panel = new ModelRenderer(this, 64, 0);
            panel.addBox(sign > 0 ? 0.0F : -len, 0.05F * i, -0.5F, len, 0.8F, widths[i]);
            panel.yRot = -sign * angles[i];
            wrist.addChild(panel);

            if (i > 0) {
                ModelRenderer finger = new ModelRenderer(this, 0, 0);
                finger.addBox(sign > 0 ? 0.0F : -len, -0.9F + 0.05F * i, -0.8F, len, 0.9F, 1.6F);
                finger.yRot = -sign * angles[i];
                wrist.addChild(finger);
            }
        }
        // Short trailing finger closing the back edge of the fan.
        ModelRenderer fingerEnd = new ModelRenderer(this, 0, 0);
        fingerEnd.addBox(sign > 0 ? 0.0F : -5.0F, -0.75F, -0.8F, 5.0F, 0.9F, 1.6F);
        fingerEnd.yRot = -sign * 1.60F;
        wrist.addChild(fingerEnd);

        return wrist;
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
        // Model space has +Y pointing DOWN, so positive zRot lowers the right wing (+X) and
        // negative zRot lowers the left wing (-X). Positive xRot swings a leg backwards.
        if (airborne) {
            // Spread wide, flap around the horizontal plane and trail the fingers slightly.
            float flap = MathHelper.cos(ageInTicks * 0.9F) * 0.52F;
            float base = 0.06F + flap;
            float sway = MathHelper.cos(ageInTicks * 0.11F) * 0.03F;
            wingRight.zRot = base;
            wingLeft.zRot = -base;
            wingRight.yRot = -0.08F + sway;
            wingLeft.yRot = 0.08F - sway;
            wristRight.zRot = -(0.16F + flap * 0.35F);
            wristLeft.zRot = 0.16F + flap * 0.35F;
            wristRight.yRot = -0.10F;
            wristLeft.yRot = 0.10F;
        } else {
            // Folded wing standing on its wrist like a front leg. The upper arm reaches down to
            // the ground; the wing finger and membrane sweep up and back over the flank.
            float breathe = MathHelper.cos(ageInTicks * 0.07F) * 0.02F;
            if (sitting) {
                // Sitting: wings tucked along the flanks, wrists still resting on the ground.
                wingRight.zRot = 0.88F + breathe;
                wingLeft.zRot = -(0.88F + breathe);
                wingRight.yRot = 0.06F;
                wingLeft.yRot = 0.06F;
                wristRight.zRot = -1.55F;
                wristLeft.zRot = 1.55F;
                wristRight.yRot = -1.08F;
                wristLeft.yRot = 1.08F;
            } else {
                // Standing / walking: the wings are spread wide open like in the hatchling photos.
                // The wrist stays planted on the ground as a forepaw, the wing fingers rise up and
                // fan out over the back, and the whole wing swings fore-aft with the hind legs.
                float stride = MathHelper.cos(walkPhase) * amp;
                float lift = MathHelper.cos(walkPhase) * amp;
                wingRight.zRot = 1.16F - 0.18F * Math.max(0.0F, lift) + breathe;
                wingLeft.zRot = -(1.16F - 0.18F * Math.max(0.0F, -lift) + breathe);
                wingRight.yRot = -0.35F + stride * 0.55F;
                wingLeft.yRot = 0.35F + stride * 0.55F;
                wristRight.zRot = -(2.0F - 0.22F * Math.max(0.0F, lift));
                wristLeft.zRot = 2.0F - 0.22F * Math.max(0.0F, -lift);
                wristRight.yRot = -0.15F + stride * 0.10F;
                wristLeft.yRot = 0.15F + stride * 0.10F;
            }
        }

        // ---- head and neck: neck raised, head held almost level and slightly up ----
        // Negative xRot raises the neck (-Z tilts towards -Y, which is up in model space).
        float yaw = netHeadYaw * ((float) Math.PI / 180F);
        neck.yRot = yaw * 0.55F;
        head.yRot = yaw * 0.45F;
        neck.xRot = (sitting ? -0.84F : -0.72F) - MathHelper.cos(ageInTicks * 0.07F) * 0.025F;
        head.xRot = (sitting ? 0.68F : 0.58F) + headPitch * ((float) Math.PI / 180F) * 0.6F;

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
        body.y = (sitting ? 16.2F : 14.0F) + (airborne ? 0.0F : MathHelper.cos(walkPhase * 2.0F) * 0.12F * amp);
        body.z = sitting ? 1.0F : 0.0F;
        body.xRot = sitting ? -0.14F : (airborne ? -0.05F : 0.0F);
    }

    @Override
    public void renderToBuffer(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight,
            int packedOverlay, float red, float green, float blue, float alpha) {
        body.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
