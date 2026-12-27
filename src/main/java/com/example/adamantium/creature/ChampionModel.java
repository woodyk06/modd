package com.example.adamantium.creature;

import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;

/**
 * The Fallen Champion: a tall knight in dark iron plate with bronze trim,
 * a crimson cloak and horsehair plume, burning embers in the visor and
 * a greatsword resting in his right hand. The armour, cloak, plume and sword
 * are built from their own boxes on top of the base biped skeleton.
 */
public class ChampionModel extends BipedModel<FallenChampionEntity> {
    private final ModelRenderer plume;
    private final ModelRenderer cloak;
    private final ModelRenderer[] cloakTails = new ModelRenderer[5];
    private final ModelRenderer tabard;
    private final ModelRenderer sword;

    public ChampionModel() {
        super(0.0F, 0.0F, 128, 128);
        hat.visible = false;
        leftArmPose = ArmPose.EMPTY;
        rightArmPose = ArmPose.EMPTY;

        // ---- helm: dome, cheek plates, brow, barred visor, glowing eye slit and nasal ----
        head.addChild(part(0, 33, -5.0F, -9.0F, -5.0F, 10.0F, 2.0F, 10.0F));     // helmDome
        head.addChild(part(41, 33, -5.0F, -7.0F, -4.0F, 1.0F, 7.0F, 9.0F));     // helmSideR
        head.addChild(part(41, 33, 4.0F, -7.0F, -4.0F, 1.0F, 7.0F, 9.0F));      // helmSideL
        head.addChild(part(62, 33, -4.0F, -7.0F, 4.0F, 8.0F, 7.0F, 1.0F));      // helmBack
        head.addChild(part(81, 33, -4.0F, -7.0F, -5.0F, 8.0F, 3.0F, 1.0F));     // helmBrow
        head.addChild(part(100, 33, -4.0F, -2.0F, -5.0F, 8.0F, 2.0F, 1.0F));    // helmFace
        head.addChild(part(119, 33, -4.0F, -4.0F, -5.0F, 1.0F, 2.0F, 1.0F));    // helmCheekR
        head.addChild(part(119, 33, 3.0F, -4.0F, -5.0F, 1.0F, 2.0F, 1.0F));     // helmCheekL
        head.addChild(part(0, 50, -1.0F, -7.0F, -6.0F, 2.0F, 5.0F, 2.0F));      // helmNasal
        head.addChild(part(9, 50, -3.0F, -4.0F, -4.6F, 2.0F, 2.0F, 1.0F));      // eyeR
        head.addChild(part(9, 50, 1.0F, -4.0F, -4.6F, 2.0F, 2.0F, 1.0F));       // eyeL
        // crest ridge and plume along the top, trailing tails behind the helm
        head.addChild(part(16, 50, -1.0F, -10.0F, -4.0F, 2.0F, 1.0F, 9.0F));    // crest
        head.addChild(part(39, 50, -1.0F, -11.0F, -3.0F, 2.0F, 1.0F, 9.0F));    // plumeTop
        plume = part(62, 50, -1.0F, 0.0F, 0.0F, 2.0F, 4.0F, 1.0F);
        plume.setPos(0.0F, -10.0F, 5.0F);
        plume.addChild(part(69, 50, -1.0F, 4.0F, 0.0F, 2.0F, 3.0F, 1.0F));
        head.addChild(plume);

        // ---- cuirass, belt and tassets ----
        body.addChild(part(76, 50, -5.0F, -1.0F, -4.0F, 10.0F, 9.0F, 1.0F));    // cuirassFront
        body.addChild(part(99, 50, -5.0F, -1.0F, 3.0F, 10.0F, 10.0F, 1.0F));    // cuirassBack
        body.addChild(part(0, 62, -5.0F, -1.0F, -3.0F, 1.0F, 9.0F, 6.0F));      // cuirassSideR
        body.addChild(part(0, 62, 4.0F, -1.0F, -3.0F, 1.0F, 9.0F, 6.0F));       // cuirassSideL
        body.addChild(part(15, 62, -5.0F, -2.0F, -4.0F, 10.0F, 1.0F, 8.0F));    // cuirassTop
        body.addChild(part(52, 62, -5.0F, 8.0F, -4.0F, 10.0F, 2.0F, 8.0F));      // belt
        body.addChild(part(89, 62, -1.0F, 8.0F, -4.6F, 2.0F, 2.0F, 1.0F));      // buckle
        body.addChild(part(96, 62, -5.0F, 10.0F, -4.0F, 4.0F, 6.0F, 1.0F));     // tassetFL
        body.addChild(part(96, 62, 1.0F, 10.0F, -4.0F, 4.0F, 6.0F, 1.0F));      // tassetFR
        body.addChild(part(107, 62, -5.0F, 10.0F, -3.0F, 1.0F, 6.0F, 6.0F));     // tassetSL
        body.addChild(part(107, 62, 4.0F, 10.0F, -3.0F, 1.0F, 6.0F, 6.0F));      // tassetSR
        body.addChild(part(122, 62, -1.0F, 2.0F, -4.4F, 2.0F, 6.0F, 1.0F));      // emblemV (ember cross)
        body.addChild(part(0, 78, -3.0F, 4.0F, -4.4F, 6.0F, 2.0F, 1.0F));        // emblemH

        // ---- tabard hanging from the belt with two ragged ends ----
        tabard = part(15, 78, -1.0F, 0.0F, 0.0F, 2.0F, 9.0F, 1.0F);
        tabard.setPos(0.0F, 10.0F, -4.4F);
        tabard.addChild(part(22, 78, -1.0F, 9.0F, 0.0F, 1.0F, 5.0F, 1.0F));
        tabard.addChild(part(27, 78, 0.0F, 9.0F, 0.0F, 1.0F, 3.0F, 1.0F));
        body.addChild(tabard);

        // ---- long crimson cloak with five ragged tails ----
        cloak = part(32, 78, -5.0F, 0.0F, 0.0F, 10.0F, 14.0F, 1.0F);
        cloak.setPos(0.0F, -1.0F, 4.0F);
        body.addChild(cloak);
        int[] tailU = {55, 62, 69, 76, 83};
        float[] tailLen = {8.0F, 5.0F, 7.0F, 4.0F, 6.0F};
        for (int i = 0; i < cloakTails.length; i++) {
            cloakTails[i] = part(tailU[i], 78, 0.0F, 0.0F, 0.0F, 2.0F, tailLen[i], 1.0F);
            cloakTails[i].setPos(-5.0F + i * 2.0F, 14.0F, 0.0F);
            cloak.addChild(cloakTails[i]);
        }

        // ---- right arm: spiked pauldron, vambrace, gauntlet ----
        rightArm.addChild(part(90, 78, -4.0F, -4.0F, -3.0F, 7.0F, 3.0F, 6.0F));   // pauldronR
        rightArm.addChild(part(0, 94, -4.0F, -1.0F, -3.0F, 7.0F, 2.0F, 6.0F));    // pauldronLameR
        rightArm.addChild(part(27, 94, -2.0F, -6.0F, -1.0F, 2.0F, 2.0F, 2.0F));   // pauldronFinR
        rightArm.addChild(part(36, 94, -3.0F, 4.0F, -3.0F, 5.0F, 6.0F, 5.0F));    // vambraceR
        rightArm.addChild(part(57, 94, -3.0F, 3.0F, -3.0F, 5.0F, 1.0F, 5.0F));    // elbowR
        rightArm.addChild(part(78, 94, -3.0F, 10.0F, -3.0F, 5.0F, 2.0F, 5.0F));   // gauntletR

        // ---- left arm: mirrored ----
        leftArm.addChild(part(90, 78, -3.0F, -4.0F, -3.0F, 7.0F, 3.0F, 6.0F));    // pauldronL
        leftArm.addChild(part(0, 94, -3.0F, -1.0F, -3.0F, 7.0F, 2.0F, 6.0F));     // pauldronLameL
        leftArm.addChild(part(27, 94, 0.0F, -6.0F, -1.0F, 2.0F, 2.0F, 2.0F));     // pauldronFinL
        leftArm.addChild(part(36, 94, -2.0F, 4.0F, -3.0F, 5.0F, 6.0F, 5.0F));     // vambraceL
        leftArm.addChild(part(57, 94, -2.0F, 3.0F, -3.0F, 5.0F, 1.0F, 5.0F));     // elbowL
        leftArm.addChild(part(78, 94, -2.0F, 10.0F, -3.0F, 5.0F, 2.0F, 5.0F));    // gauntletL

        // ---- armoured legs ----
        rightLeg.addChild(part(99, 94, -3.0F, -1.0F, -3.0F, 6.0F, 7.0F, 6.0F));   // cuisseR
        rightLeg.addChild(part(0, 108, -3.0F, 6.0F, -3.0F, 6.0F, 2.0F, 6.0F));    // kneeR
        rightLeg.addChild(part(25, 108, -3.0F, 8.0F, -3.0F, 6.0F, 4.0F, 6.0F));    // greaveR
        rightLeg.addChild(part(50, 108, -3.0F, 12.0F, -4.0F, 6.0F, 2.0F, 7.0F));   // bootR
        leftLeg.addChild(part(99, 94, -3.0F, -1.0F, -3.0F, 6.0F, 7.0F, 6.0F));    // cuisseL
        leftLeg.addChild(part(0, 108, -3.0F, 6.0F, -3.0F, 6.0F, 2.0F, 6.0F));     // kneeL
        leftLeg.addChild(part(25, 108, -3.0F, 8.0F, -3.0F, 6.0F, 4.0F, 6.0F));     // greaveL
        leftLeg.addChild(part(50, 108, -3.0F, 12.0F, -4.0F, 6.0F, 2.0F, 7.0F));    // bootL

        // ---- greatsword held upright in the right fist, just in front of the gauntlet ----
        sword = part(77, 108, -1.0F, -16.0F, -1.0F, 2.0F, 14.0F, 1.0F);          // blade
        sword.addChild(part(84, 108, -1.0F, -18.0F, -1.0F, 1.0F, 2.0F, 1.0F));    // tip
        sword.addChild(part(89, 108, -1.0F, -14.0F, -1.4F, 1.0F, 10.0F, 1.0F));   // glowing fuller
        sword.addChild(part(94, 108, -3.0F, -2.0F, -1.0F, 7.0F, 1.0F, 2.0F));     // guard
        sword.addChild(part(113, 108, -1.0F, -1.0F, -1.0F, 2.0F, 3.0F, 1.0F));    // grip
        sword.addChild(part(0, 124, -2.0F, 2.0F, -1.0F, 4.0F, 1.0F, 2.0F));       // pommel
        sword.setPos(-1.0F, 11.0F, -4.0F);
        rightArm.addChild(sword);
    }

    private ModelRenderer part(int u, int v, float x, float y, float z, float w, float h, float d) {
        ModelRenderer renderer = new ModelRenderer(this, u, v);
        renderer.addBox(x, y, z, w, h, d);
        return renderer;
    }

    @Override
    public void setupAnim(FallenChampionEntity champion, float limbSwing, float limbSwingAmount, float age,
                          float headYaw, float headPitch) {
        super.setupAnim(champion, limbSwing, limbSwingAmount, age, headYaw, headPitch);
        float speed = Math.min(1.0F, limbSwingAmount);
        float step = MathHelper.cos(limbSwing * 0.6662F);
        float breathe = MathHelper.sin(age * 0.06F);

        // heavy, deliberate stride
        rightLeg.xRot = -step * 0.62F * speed;
        leftLeg.xRot = step * 0.62F * speed;
        rightLeg.y = 12.0F - Math.max(0.0F, -step) * 0.9F * speed;
        leftLeg.y = 12.0F - Math.max(0.0F, step) * 0.9F * speed;

        // torso leans into the stride
        body.zRot = -step * 0.035F * speed;
        head.xRot += 0.05F + breathe * 0.015F;
        head.zRot = MathHelper.sin(age * 0.035F) * 0.025F;

        // left arm swings freely, right arm keeps the greatsword steady at his side
        leftArm.xRot = step * 0.5F * speed - 0.08F + breathe * 0.03F;
        leftArm.zRot = 0.09F + breathe * 0.02F;
        rightArm.xRot = -0.16F + breathe * 0.025F - speed * 0.1F;
        rightArm.zRot = -0.07F;
        rightArm.yRot = -0.06F;

        if (attackTime > 0.0F) {
            // two-handed style overhead chop: the greatsword rises above the helm, then falls
            float t = attackTime;
            float wind = MathHelper.clamp((t - 0.3F) / 0.7F, 0.0F, 1.0F);
            float chop = MathHelper.clamp((0.3F - t) / 0.3F, 0.0F, 1.0F);
            float up = wind * wind * (3.0F - 2.0F * wind);
            float down = chop * chop * (3.0F - 2.0F * chop);
            rightArm.xRot = -0.16F - up * 2.35F + down * 3.15F;
            rightArm.zRot = -0.07F - up * 0.12F;
            rightArm.yRot = -0.06F - up * 0.12F;
            leftArm.xRot = -0.08F - up * 1.1F + down * 0.5F;
            leftArm.zRot = 0.09F - up * 0.3F;
            body.xRot = -up * 0.1F + down * 0.2F;
            body.yRot = -up * 0.18F + down * 0.26F;
            head.xRot -= up * 0.12F;
        } else {
            body.xRot = breathe * 0.018F + speed * 0.05F;
            body.yRot = step * 0.045F * speed;
        }

        // cloak, ragged tails, tabard and plume trail behind his movements
        cloak.xRot = 0.07F + speed * 0.32F + breathe * 0.025F;
        cloak.zRot = -body.yRot * 0.4F;
        for (int i = 0; i < cloakTails.length; i++) {
            cloakTails[i].xRot = 0.05F + speed * 0.2F + MathHelper.sin(age * 0.13F + i * 1.7F) * (0.06F + speed * 0.1F);
            cloakTails[i].zRot = MathHelper.sin(age * 0.09F + i * 1.1F) * 0.05F;
        }
        tabard.xRot = 0.03F + speed * 0.18F + MathHelper.sin(age * 0.11F) * (0.03F + speed * 0.05F);
        plume.xRot = 0.06F + speed * 0.24F + MathHelper.sin(age * 0.17F) * (0.07F + speed * 0.12F) + breathe * 0.03F;
        plume.zRot = MathHelper.sin(age * 0.1F) * 0.04F;
    }
}
