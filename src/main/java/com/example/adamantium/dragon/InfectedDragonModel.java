package com.example.adamantium.dragon;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

/**
 * Small dark dragon in the style of Ice and Fire hatchlings: long raised neck, narrow snout
 * with a separate jaw and teeth, swept-back horns, spine plates running from neck to tail tip,
 * four clawed legs, a long tapering tail and large bat-like wings with fanned membranes.
 * The whole model is built as a hierarchy of pivots so every part can be animated.
 * UV atlas (128x128): scales 0..64 x 0..64, wing membrane 64..128 x 0..32,
 * bone (horns, claws, plates) 0..16 x 64..80, glowing eyes 24..32 x 64..72.
 */
public class InfectedDragonModel extends EntityModel<InfectedDragonEntity> {
    private final ResourceLocation texture;

    private final ModelRenderer body;
    private final ModelRenderer chest;
    private final ModelRenderer hips;
    private final ModelRenderer neck;
    private final ModelRenderer head;
    private final ModelRenderer snout;
    private final ModelRenderer jaw;
    private final ModelRenderer hornRight;
    private final ModelRenderer hornLeft;
    private final ModelRenderer hornSmallRight;
    private final ModelRenderer hornSmallLeft;
    private final ModelRenderer cheekRight;
    private final ModelRenderer cheekLeft;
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
    private final ModelRenderer legFrontRight;
    private final ModelRenderer legFrontLeft;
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
        chest.addBox(-4.1F, -4.1F, -4.0F, 8.2F, 8.2F, 8.0F);
        chest.setPos(0.0F, 0.3F, -6.5F);
        body.addChild(chest);

        hips = new ModelRenderer(this, 0, 0);
        hips.addBox(-3.9F, -3.7F, -3.5F, 7.8F, 7.4F, 7.2F);
        hips.setPos(0.0F, 0.5F, 7.2F);
        body.addChild(hips);

        // ---- neck and head ----
        neck = new ModelRenderer(this, 0, 0);
        neck.addBox(-2.6F, -2.6F, -7.5F, 5.2F, 5.2F, 9.0F);
        neck.setPos(0.0F, -0.8F, -9.0F);
        neck.xRot = -0.6F;
        body.addChild(neck);

        head = new ModelRenderer(this, 0, 0);
        head.addBox(-3.0F, -2.8F, -4.5F, 6.0F, 5.4F, 7.5F);
        head.setPos(0.0F, 0.0F, -7.0F);
        head.xRot = 0.6F;
        neck.addChild(head);

        snout = new ModelRenderer(this, 0, 0);
        snout.addBox(-2.1F, -1.5F, -3.8F, 4.2F, 2.8F, 4.2F);
        snout.setPos(0.0F, 0.7F, -4.2F);
        snout.xRot = 0.06F;
        head.addChild(snout);

        jaw = new ModelRenderer(this, 0, 0);
        jaw.addBox(-1.9F, -0.4F, -3.2F, 3.8F, 0.9F, 4.0F);
        jaw.setPos(0.0F, 1.9F, -3.6F);
        jaw.xRot = 0.12F;
        head.addChild(jaw);

        for (int side = -1; side <= 1; side += 2) {
            ModelRenderer toothFront = new ModelRenderer(this, 0, 64);
            toothFront.addBox(-0.35F, 0.0F, -0.35F, 0.7F, 1.3F, 0.7F);
            toothFront.setPos(side * 1.35F, 1.05F, -3.3F);
            snout.addChild(toothFront);

            ModelRenderer toothSide = new ModelRenderer(this, 0, 64);
            toothSide.addBox(-0.3F, 0.0F, -0.3F, 0.6F, 1.1F, 0.6F);
            toothSide.setPos(side * 1.75F, 1.0F, -1.6F);
            snout.addChild(toothSide);
        }

        hornRight = new ModelRenderer(this, 0, 64);
        hornRight.addBox(-0.75F, -4.4F, -0.75F, 1.5F, 4.4F, 1.5F);
        hornRight.setPos(1.9F, -2.4F, -0.8F);
        hornRight.xRot = -0.85F;
        hornRight.zRot = -0.25F;
        head.addChild(hornRight);

        hornLeft = new ModelRenderer(this, 0, 64);
        hornLeft.addBox(-0.75F, -4.4F, -0.75F, 1.5F, 4.4F, 1.5F);
        hornLeft.setPos(-1.9F, -2.4F, -0.8F);
        hornLeft.xRot = -0.85F;
        hornLeft.zRot = 0.25F;
        head.addChild(hornLeft);

        hornSmallRight = new ModelRenderer(this, 0, 64);
        hornSmallRight.addBox(-0.5F, -2.8F, -0.5F, 1.0F, 2.8F, 1.0F);
        hornSmallRight.setPos(2.1F, -2.1F, 1.3F);
        hornSmallRight.xRot = -1.0F;
        hornSmallRight.zRot = -0.42F;
        head.addChild(hornSmallRight);

        hornSmallLeft = new ModelRenderer(this, 0, 64);
        hornSmallLeft.addBox(-0.5F, -2.8F, -0.5F, 1.0F, 2.8F, 1.0F);
        hornSmallLeft.setPos(-2.1F, -2.1F, 1.3F);
        hornSmallLeft.xRot = -1.0F;
        hornSmallLeft.zRot = 0.42F;
        head.addChild(hornSmallLeft);

        cheekRight = new ModelRenderer(this, 0, 64);
        cheekRight.addBox(0.0F, -0.45F, -0.45F, 2.8F, 0.9F, 0.9F);
        cheekRight.setPos(2.8F, 0.5F, 1.2F);
        cheekRight.yRot = -0.55F;
        cheekRight.zRot = 0.1F;
        head.addChild(cheekRight);

        cheekLeft = new ModelRenderer(this, 0, 64);
        cheekLeft.addBox(-2.8F, -0.45F, -0.45F, 2.8F, 0.9F, 0.9F);
        cheekLeft.setPos(-2.8F, 0.5F, 1.2F);
        cheekLeft.yRot = 0.55F;
        cheekLeft.zRot = -0.1F;
        head.addChild(cheekLeft);

        // Bright violet eyes sit on the sides of the skull; mapped to the glow region.
        eyeRight = new ModelRenderer(this, 24, 64);
        eyeRight.addBox(0.15F, -0.8F, -1.0F, 0.5F, 1.6F, 2.0F);
        eyeRight.setPos(2.95F, -1.1F, -3.6F);
        head.addChild(eyeRight);

        eyeLeft = new ModelRenderer(this, 24, 64);
        eyeLeft.addBox(-0.65F, -0.8F, -1.0F, 0.5F, 1.6F, 2.0F);
        eyeLeft.setPos(-2.95F, -1.1F, -3.6F);
        head.addChild(eyeLeft);

        // ---- spine plates: neck, back and tail ----
        float[] neckPlateZ = {-5.2F, -2.4F, 0.2F};
        for (float z : neckPlateZ) {
            ModelRenderer plate = new ModelRenderer(this, 0, 64);
            plate.addBox(-0.55F, -2.2F, -1.2F, 1.1F, 2.2F, 2.4F);
            plate.setPos(0.0F, -2.6F, z);
            plate.xRot = -0.2F;
            neck.addChild(plate);
        }
        float[] backPlateZ = {-5.8F, -2.6F, 0.6F, 3.8F, 6.8F};
        for (float z : backPlateZ) {
            ModelRenderer plate = new ModelRenderer(this, 0, 64);
            plate.addBox(-0.6F, -2.3F, -1.3F, 1.2F, 2.3F, 2.6F);
            plate.setPos(0.0F, -3.55F, z);
            plate.xRot = -0.28F;
            body.addChild(plate);
        }

        // ---- wings ----
        wingRight = new ModelRenderer(this, 0, 0);
        wingRight.setPos(3.2F, -3.2F, -4.0F);
        wristRight = buildWing(wingRight, 1);
        body.addChild(wingRight);

        wingLeft = new ModelRenderer(this, 0, 0);
        wingLeft.setPos(-3.2F, -3.2F, -4.0F);
        wristLeft = buildWing(wingLeft, -1);
        body.addChild(wingLeft);

        // ---- tail: four chained segments curving slightly down then up ----
        tail1 = new ModelRenderer(this, 0, 0);
        tail1.addBox(-2.2F, -2.2F, 0.0F, 4.4F, 4.4F, 8.0F);
        tail1.setPos(0.0F, 0.4F, 9.2F);
        tail1.xRot = 0.16F;
        body.addChild(tail1);
        addPlate(tail1, 0.0F, -2.2F, 2.5F, 1.2F, 2.0F, 2.2F);

        tail2 = new ModelRenderer(this, 0, 0);
        tail2.addBox(-1.7F, -1.7F, 0.0F, 3.4F, 3.4F, 8.0F);
        tail2.setPos(0.0F, 0.0F, 7.5F);
        tail2.xRot = 0.18F;
        tail1.addChild(tail2);
        addPlate(tail2, 0.0F, -1.7F, 3.0F, 1.0F, 1.7F, 2.0F);

        tail3 = new ModelRenderer(this, 0, 0);
        tail3.addBox(-1.2F, -1.2F, 0.0F, 2.4F, 2.4F, 8.0F);
        tail3.setPos(0.0F, 0.0F, 7.5F);
        tail3.xRot = -0.22F;
        tail2.addChild(tail3);
        addPlate(tail3, 0.0F, -1.2F, 3.2F, 0.9F, 1.4F, 1.8F);

        tail4 = new ModelRenderer(this, 0, 0);
        tail4.addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 7.0F);
        tail4.setPos(0.0F, 0.0F, 7.5F);
        tail4.xRot = -0.28F;
        tail3.addChild(tail4);

        ModelRenderer tailSpade = new ModelRenderer(this, 0, 64);
        tailSpade.addBox(-0.8F, -0.4F, 6.6F, 1.6F, 0.8F, 2.0F);
        tail4.addChild(tailSpade);

        // ---- legs ----
        legFrontRight = buildLeg(-3.2F, 3.2F, -5.5F, 2.6F, 6.2F, 2.9F, 2.9F);
        legFrontLeft = buildLeg(3.2F, 3.2F, -5.5F, 2.6F, 6.2F, 2.9F, 2.9F);
        legBackRight = buildLeg(-3.4F, 3.3F, 4.8F, 3.2F, 6.4F, 3.4F, 3.4F);
        legBackLeft = buildLeg(3.4F, 3.3F, 4.8F, 3.2F, 6.4F, 3.4F, 3.4F);
    }

    /**
     * Builds one wing lying in the horizontal plane (like a bat or Ice and Fire dragon at rest):
     * the root holds the upper arm bone going straight out sideways, the wrist node holds the
     * long leading finger and a flat fan of membrane panels that sweep backwards around the Y
     * axis, each with its own finger bone. sign = +1 for the right wing (+X), -1 for the left
     * wing (-X); boxes are written in local coordinates so the left wing is a true mirror.
     */
    private ModelRenderer buildWing(ModelRenderer root, int sign) {
        ModelRenderer arm = new ModelRenderer(this, 0, 0);
        arm.addBox(sign > 0 ? 0.0F : -11.0F, -0.9F, -1.4F, 11.0F, 1.8F, 2.8F);
        root.addChild(arm);

        ModelRenderer wrist = new ModelRenderer(this, 0, 0);
        wrist.setPos(sign * 10.5F, 0.0F, 0.0F);
        root.addChild(wrist);

        // Leading finger: almost straight out from the wrist, only slightly forward.
        ModelRenderer finger1 = new ModelRenderer(this, 0, 0);
        finger1.addBox(sign > 0 ? 0.0F : -21.0F, -0.7F, -0.9F, 21.0F, 1.4F, 1.8F);
        finger1.yRot = -sign * -0.10F;
        wrist.addChild(finger1);

        ModelRenderer wingClaw = new ModelRenderer(this, 0, 64);
        wingClaw.addBox(sign > 0 ? 0.0F : -2.6F, -0.6F, -0.9F, 2.6F, 1.2F, 1.8F);
        wingClaw.setPos(sign * 19.6F, 0.0F, 0.0F);
        finger1.addChild(wingClaw);

        // Flat membrane fan: panels and finger bones sweep back in the horizontal plane.
        float[] angles = {0.14F, 0.40F, 0.74F, 1.10F};
        float[] lengths = {19.0F, 16.5F, 13.5F, 10.5F};
        float[] widths = {8.0F, 9.5F, 9.5F, 8.5F};
        for (int i = 0; i < angles.length; i++) {
            float len = lengths[i];
            ModelRenderer panel = new ModelRenderer(this, 64, 0);
            panel.addBox(sign > 0 ? 0.0F : -len, 0.05F * i, -0.5F, len, 0.8F, widths[i]);
            panel.yRot = -sign * angles[i];
            wrist.addChild(panel);

            ModelRenderer finger = new ModelRenderer(this, 0, 0);
            finger.addBox(sign > 0 ? 0.0F : -len, -0.9F + 0.05F * i, -0.8F, len, 0.9F, 1.6F);
            finger.yRot = -sign * angles[i];
            wrist.addChild(finger);
        }
        // Short trailing finger closing the back edge of the fan.
        ModelRenderer finger5 = new ModelRenderer(this, 0, 0);
        finger5.addBox(sign > 0 ? 0.0F : -7.5F, -0.75F, -0.8F, 7.5F, 0.9F, 1.6F);
        finger5.yRot = -sign * 1.42F;
        wrist.addChild(finger5);

        // Inner membrane panel stretching from the body flank towards the fan.
        ModelRenderer inner = new ModelRenderer(this, 64, 0);
        inner.addBox(sign > 0 ? 0.0F : -11.0F, -0.9F, -0.5F, 11.0F, 0.8F, 10.0F);
        inner.setPos(sign * 1.0F, 1.4F, 0.4F);
        inner.yRot = -sign * 0.62F;
        root.addChild(inner);

        return wrist;
    }

    private void addPlate(ModelRenderer parent, float x, float y, float z, float w, float h, float d) {
        ModelRenderer plate = new ModelRenderer(this, 0, 64);
        plate.addBox(-w / 2.0F, -h, -d / 2.0F, w, h, d);
        plate.setPos(x, y, z);
        plate.xRot = -0.28F;
        parent.addChild(plate);
    }

    /** Leg with a hip pivot (added to the body) and a foot with three claws as children. */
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
            claw.addBox(-0.4F, 0.0F, -0.9F, 0.8F, 0.8F, 1.2F);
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

        // ---- wings: horizontal spread, gentle dihedral breathing, full flap in the air,
        //      swept back and lowered along the flanks when sitting ----
        float flapSpeed = airborne ? 0.85F : 0.16F;
        float flapAmp = airborne ? 0.45F : (sitting ? 0.03F : 0.06F + limbSwingAmount * 0.10F);
        float flap = MathHelper.cos(ageInTicks * flapSpeed) * flapAmp;
        float base = sitting ? -0.55F : (airborne ? 0.10F : 0.16F);
        float sweep = sitting ? 1.15F : (airborne ? 0.05F : 0.18F);
        float fold = sitting ? 0.35F : 0.0F;
        float swayWing = MathHelper.cos(ageInTicks * 0.09F) * 0.04F;
        wingRight.zRot = -(base + flap);
        wingLeft.zRot = base + flap;
        wingRight.yRot = -sweep + swayWing;
        wingLeft.yRot = sweep - swayWing;
        wristRight.yRot = -fold;
        wristLeft.yRot = fold;

        // ---- head and neck follow the look direction ----
        float yaw = netHeadYaw * ((float) Math.PI / 180F);
        neck.yRot = yaw * 0.6F;
        head.yRot = yaw * 0.4F;
        neck.xRot = sitting ? -0.42F : -0.6F + MathHelper.cos(ageInTicks * 0.07F) * 0.03F;
        head.xRot = (sitting ? 0.42F : 0.6F) + headPitch * ((float) Math.PI / 180F) * 0.65F;

        // Gentle jaw breathing and wing-claw fidgeting during flight.
        jaw.xRot = 0.12F + MathHelper.sin(ageInTicks * 0.08F) * 0.04F + (airborne ? 0.12F : 0.0F);

        // ---- tail sway ----
        float tailSway = MathHelper.cos(ageInTicks * 0.09F) * 0.16F;
        tail1.yRot = tailSway * 0.5F;
        tail2.yRot = tailSway * 0.8F;
        tail3.yRot = tailSway * 1.1F;
        tail4.yRot = tailSway * 1.4F;
        float tailLift = airborne ? -0.2F : 0.0F;
        tail1.xRot = 0.16F + tailLift + MathHelper.cos(ageInTicks * 0.07F) * 0.04F;
        tail2.xRot = 0.18F + tailLift * 0.5F;
        tail3.xRot = -0.22F - tailLift * 0.4F;
        tail4.xRot = -0.28F - tailLift * 0.3F;

        // ---- legs ----
        if (airborne) {
            float dangle = MathHelper.cos(ageInTicks * 0.2F) * 0.12F;
            legFrontRight.xRot = 0.35F + dangle;
            legFrontLeft.xRot = 0.35F - dangle;
            legBackRight.xRot = 0.45F - dangle;
            legBackLeft.xRot = 0.45F + dangle;
        } else if (sitting) {
            legFrontRight.xRot = -0.55F;
            legFrontLeft.xRot = -0.55F;
            legBackRight.xRot = 0.75F;
            legBackLeft.xRot = 0.75F;
        } else {
            float swing = MathHelper.cos(limbSwing * 0.6662F) * 1.1F * limbSwingAmount;
            legFrontRight.xRot = swing;
            legBackLeft.xRot = swing;
            legFrontLeft.xRot = -swing;
            legBackRight.xRot = -swing;
        }

        // Lower the whole torso onto the haunches while sitting.
        body.y = sitting ? 16.4F : 14.0F;
        body.z = sitting ? 1.0F : 0.0F;
        body.xRot = sitting ? -0.16F : 0.0F;
    }

    @Override
    public void renderToBuffer(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight,
            int packedOverlay, float red, float green, float blue, float alpha) {
        body.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
