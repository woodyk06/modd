package com.example.adamantium.creature;

import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;

/**
 * The Fallen Champion: a tall knight in dark iron plate with bronze trim,
 * a crimson cloak and horsehair plume, burning embers in the visor and
 * a greatsword resting in his right hand. The armour, cloak, plume and sword
 * are built from their own boxes on top of the base biped skeleton.
 * The texture sheet is 128x256: rows 0..32 hold the vanilla biped boxes
 * (the vanilla skull stays transparent), everything below is packed armour,
 * cloth and sword.
 */
public class ChampionModel extends BipedModel<FallenChampionEntity> {
    private final ModelRenderer plume;
    private final ModelRenderer cloak;
    private final ModelRenderer[] cloakTails = new ModelRenderer[5];
    private final ModelRenderer tabard;
    private final ModelRenderer sword;

    public ChampionModel() {
        super(0.0F, 0.0F, 128, 256);
        hat.visible = false;
        leftArmPose = ArmPose.EMPTY;
        rightArmPose = ArmPose.EMPTY;

        // ---- helm: 7-wide close helm with bronze crest, brow band, protruding visor,
        //      narrow eye slit with two 1x1 embers, bronze nasal and breathing grille ----
        head.addChild(part(0, 33, -3.5F, -8.0F, -4.0F, 7.0F, 7.0F, 7.0F));        // helmShell
        head.addChild(part(29, 33, -3.5F, -9.0F, -4.0F, 7.0F, 1.0F, 7.0F));       // helmDome
        head.addChild(part(58, 33, -1.0F, -9.5F, -3.5F, 2.0F, 1.0F, 7.0F));       // helmCrest
        head.addChild(part(77, 33, -3.5F, -6.5F, -4.8F, 7.0F, 1.0F, 1.0F));       // helmBrow
        head.addChild(part(94, 33, -3.5F, -5.5F, -4.8F, 7.0F, 2.0F, 1.0F));       // helmVisor
        head.addChild(part(111, 33, -2.5F, -4.0F, -4.9F, 5.0F, 1.0F, 1.0F));      // helmSlit
        head.addChild(part(124, 33, -2.0F, -4.0F, -5.05F, 1.0F, 1.0F, 1.0F));     // eyeR
        head.addChild(part(124, 33, 1.0F, -4.0F, -5.05F, 1.0F, 1.0F, 1.0F));      // eyeL
        head.addChild(part(0, 48, -0.5F, -6.5F, -5.2F, 1.0F, 4.0F, 1.0F));        // helmNasal
        head.addChild(part(5, 48, -3.0F, -3.0F, -4.6F, 6.0F, 2.0F, 1.0F));        // helmBevor
        head.addChild(part(20, 48, -1.5F, -2.2F, -4.75F, 3.0F, 1.0F, 1.0F));      // helmBreath
        head.addChild(part(29, 48, -3.5F, -3.0F, -4.2F, 1.0F, 2.0F, 1.0F));       // helmCheekR
        head.addChild(part(29, 48, 2.5F, -3.0F, -4.2F, 1.0F, 2.0F, 1.0F));        // helmCheekL
        head.addChild(part(34, 48, -1.0F, -10.5F, -2.0F, 2.0F, 1.0F, 7.0F));      // plumeTop
        plume = part(53, 48, -1.0F, 0.0F, 0.0F, 2.0F, 4.0F, 1.0F);
        plume.setPos(0.0F, -9.5F, 5.0F);
        plume.addChild(part(60, 48, -1.0F, 4.0F, 0.0F, 2.0F, 3.0F, 1.0F));
        head.addChild(plume);

        // ---- gorget, 9-wide cuirass standing proud of the body, belt and tassets ----
        body.addChild(part(67, 48, -3.0F, -1.0F, -3.0F, 6.0F, 1.0F, 6.0F));       // gorget
        body.addChild(part(92, 48, -4.5F, 0.5F, -3.5F, 9.0F, 1.0F, 7.0F));        // cuirassTop
        body.addChild(part(0, 57, -4.5F, 1.5F, -4.5F, 9.0F, 6.0F, 1.0F));         // cuirassFront
        body.addChild(part(21, 57, -4.5F, 1.5F, 3.5F, 9.0F, 6.0F, 1.0F));         // cuirassBack
        body.addChild(part(42, 57, -4.5F, 1.5F, -3.0F, 1.0F, 6.0F, 6.0F));        // cuirassSideR
        body.addChild(part(42, 57, 3.5F, 1.5F, -3.0F, 1.0F, 6.0F, 6.0F));         // cuirassSideL
        body.addChild(part(57, 57, -0.5F, 2.5F, -4.7F, 1.0F, 4.0F, 1.0F));        // emblemV (bronze cross)
        body.addChild(part(62, 57, -1.5F, 4.0F, -4.7F, 3.0F, 1.0F, 1.0F));        // emblemH
        body.addChild(part(71, 57, -4.5F, 7.0F, -4.5F, 9.0F, 2.0F, 8.0F));        // belt
        body.addChild(part(106, 57, -1.0F, 7.2F, -4.9F, 2.0F, 1.5F, 1.0F));       // buckle
        body.addChild(part(113, 57, -4.5F, 9.0F, -4.4F, 3.0F, 4.0F, 1.0F));       // tassetFL
        body.addChild(part(113, 57, 1.5F, 9.0F, -4.4F, 3.0F, 4.0F, 1.0F));        // tassetFR
        body.addChild(part(0, 70, -4.5F, 9.0F, -3.0F, 1.0F, 4.0F, 6.0F));         // tassetSL
        body.addChild(part(0, 70, 3.5F, 9.0F, -3.0F, 1.0F, 4.0F, 6.0F));          // tassetSR

        // ---- short tabard hanging from the belt with two ragged ends ----
        tabard = part(15, 70, -1.0F, 0.0F, 0.0F, 2.0F, 6.0F, 1.0F);
        tabard.setPos(0.0F, 9.5F, -4.7F);
        tabard.addChild(part(22, 70, -1.0F, 6.0F, 0.0F, 1.0F, 3.0F, 1.0F));
        tabard.addChild(part(27, 70, 0.0F, 6.0F, 0.0F, 1.0F, 2.0F, 1.0F));
        body.addChild(tabard);

        // ---- long crimson cloak with five ragged tails ----
        cloak = part(32, 70, -5.0F, 0.0F, 0.0F, 10.0F, 13.0F, 1.0F);
        cloak.setPos(0.0F, 0.5F, 4.0F);
        body.addChild(cloak);
        int[] tailU = {55, 62, 69, 76, 83};
        float[] tailLen = {8.0F, 5.0F, 7.0F, 4.0F, 6.0F};
        for (int i = 0; i < cloakTails.length; i++) {
            cloakTails[i] = part(tailU[i], 70, 0.0F, 0.0F, 0.0F, 2.0F, tailLen[i], 1.0F);
            cloakTails[i].setPos(-5.0F + i * 2.0F, 13.0F, 0.0F);
            cloak.addChild(cloakTails[i]);
        }

        // ---- right arm: broad spiked pauldron, vambrace, gauntlet ----
        rightArm.addChild(part(90, 70, -4.0F, -4.0F, -3.5F, 6.0F, 3.0F, 7.0F));   // pauldronR
        rightArm.addChild(part(0, 85, -4.0F, -1.0F, -3.5F, 6.0F, 2.0F, 7.0F));     // pauldronLameR
        rightArm.addChild(part(27, 85, -1.0F, -5.5F, -0.5F, 2.0F, 1.0F, 1.0F));   // pauldronFinR
        rightArm.addChild(part(34, 85, -2.5F, 3.0F, -2.5F, 5.0F, 6.0F, 5.0F));     // vambraceR
        rightArm.addChild(part(55, 85, -2.5F, 2.0F, -2.5F, 5.0F, 1.0F, 5.0F));     // elbowR
        rightArm.addChild(part(76, 85, -2.5F, 9.0F, -2.5F, 5.0F, 2.0F, 5.0F));     // gauntletR

        // ---- left arm: mirrored ----
        leftArm.addChild(part(90, 70, -2.0F, -4.0F, -3.5F, 6.0F, 3.0F, 7.0F));    // pauldronL
        leftArm.addChild(part(0, 85, -2.0F, -1.0F, -3.5F, 6.0F, 2.0F, 7.0F));      // pauldronLameL
        leftArm.addChild(part(27, 85, -1.0F, -5.5F, -0.5F, 2.0F, 1.0F, 1.0F));    // pauldronFinL
        leftArm.addChild(part(34, 85, -2.5F, 3.0F, -2.5F, 5.0F, 6.0F, 5.0F));      // vambraceL
        leftArm.addChild(part(55, 85, -2.5F, 2.0F, -2.5F, 5.0F, 1.0F, 5.0F));      // elbowL
        leftArm.addChild(part(76, 85, -2.5F, 9.0F, -2.5F, 5.0F, 2.0F, 5.0F));      // gauntletL

        // ---- armoured legs: the boots end exactly at the ground line (y = 12) ----
        rightLeg.addChild(part(97, 85, -2.5F, -1.0F, -2.5F, 5.0F, 7.0F, 5.0F));   // cuisseR
        rightLeg.addChild(part(0, 98, -2.5F, 6.0F, -3.0F, 5.0F, 2.0F, 6.0F));      // kneeR
        rightLeg.addChild(part(23, 98, -2.5F, 8.0F, -2.5F, 5.0F, 4.0F, 5.0F));     // greaveR
        rightLeg.addChild(part(44, 98, -2.5F, 10.0F, -3.5F, 5.0F, 2.0F, 7.0F));    // bootR
        leftLeg.addChild(part(97, 85, -2.5F, -1.0F, -2.5F, 5.0F, 7.0F, 5.0F));     // cuisseL
        leftLeg.addChild(part(0, 98, -2.5F, 6.0F, -3.0F, 5.0F, 2.0F, 6.0F));       // kneeL
        leftLeg.addChild(part(23, 98, -2.5F, 8.0F, -2.5F, 5.0F, 4.0F, 5.0F));      // greaveL
        leftLeg.addChild(part(44, 98, -2.5F, 10.0F, -3.5F, 5.0F, 2.0F, 7.0F));     // bootL

        // ---- greatsword held upright in the right fist: its tip rises above the helm ----
        sword = part(69, 98, -1.5F, -27.0F, -0.5F, 3.0F, 24.0F, 1.0F);            // blade
        sword.addChild(part(78, 98, -0.5F, -29.0F, -0.5F, 1.0F, 2.0F, 1.0F));     // tip
        sword.addChild(part(83, 98, -0.5F, -26.0F, -0.8F, 1.0F, 21.0F, 1.0F));    // dim glowing fuller
        sword.addChild(part(88, 98, -4.0F, -3.0F, -1.5F, 8.0F, 1.0F, 2.0F));      // guard
        sword.addChild(part(109, 98, -1.0F, -2.0F, -0.5F, 2.0F, 5.0F, 1.0F));     // grip
        sword.addChild(part(116, 98, -1.5F, 3.0F, -1.0F, 3.0F, 1.0F, 2.0F));      // pommel
        sword.setPos(-1.5F, 11.0F, -4.0F);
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

        // left arm swings freely, right arm keeps the greatsword steady at his side;
        // both arms rest slightly away from the torso so the plate reads clearly
        leftArm.xRot = step * 0.5F * speed - 0.08F + breathe * 0.03F;
        leftArm.zRot = -0.10F - breathe * 0.02F;
        rightArm.xRot = -0.14F + breathe * 0.025F - speed * 0.1F;
        rightArm.zRot = 0.10F;
        rightArm.yRot = -0.04F;

        if (attackTime > 0.0F) {
            // two-handed style overhead chop: the greatsword rises above the helm, then falls
            float t = attackTime;
            float wind = MathHelper.clamp((t - 0.3F) / 0.7F, 0.0F, 1.0F);
            float chop = MathHelper.clamp((0.3F - t) / 0.3F, 0.0F, 1.0F);
            float up = wind * wind * (3.0F - 2.0F * wind);
            float down = chop * chop * (3.0F - 2.0F * chop);
            rightArm.xRot = -0.14F - up * 2.35F + down * 3.15F;
            rightArm.zRot = 0.10F - up * 0.05F;
            rightArm.yRot = -0.04F - up * 0.12F;
            leftArm.xRot = -0.08F - up * 1.1F + down * 0.5F;
            leftArm.zRot = -0.10F - up * 0.3F;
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
