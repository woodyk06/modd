package com.example.adamantium.demonlord;

import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;

/**
 * The Demon Lord: the hooded figure of a dark demon, but taller and crowned,
 * with huge curved horns, spiked shoulder guards and a long royal cloak.
 */
public class DemonLordModel extends BipedModel<DemonLordEntity> {
    private final ModelRenderer cloak;
    private final ModelRenderer[] tatters = new ModelRenderer[5];
    private final ModelRenderer hornRight;
    private final ModelRenderer hornLeft;
    private final ModelRenderer hornTipRight;
    private final ModelRenderer hornTipLeft;
    private final ModelRenderer crownBand;
    private final ModelRenderer[] crownSpikes = new ModelRenderer[5];

    public DemonLordModel() {
        super(0.0F, 0.0F, 64, 64);
        hat.visible = false;

        // hood, same silhouette as a dark demon
        head.addChild(part(0, 32, -5.0F, -9.0F, -5.5F, 10.0F, 1.0F, 11.0F));
        head.addChild(part(0, 32, -5.0F, -8.0F, 4.0F, 10.0F, 9.0F, 1.0F));
        head.addChild(part(0, 32, -5.0F, -8.0F, -5.5F, 1.0F, 9.0F, 10.0F));
        head.addChild(part(0, 32, 4.0F, -8.0F, -5.5F, 1.0F, 9.0F, 10.0F));

        // curved horns: a thick base and an outward-curving tip
        hornRight = part(48, 0, -1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F);
        hornRight.setPos(-4.6F, -8.4F, -1.2F);
        hornRight.zRot = -0.32F;
        hornTipRight = part(56, 0, -0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F);
        hornTipRight.setPos(0.0F, -5.0F, 0.0F);
        hornTipRight.zRot = -0.42F;
        hornRight.addChild(hornTipRight);
        head.addChild(hornRight);

        hornLeft = part(48, 0, -1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F);
        hornLeft.setPos(4.6F, -8.4F, -1.2F);
        hornLeft.zRot = 0.32F;
        hornTipLeft = part(56, 0, -0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F);
        hornTipLeft.setPos(0.0F, -5.0F, 0.0F);
        hornTipLeft.zRot = 0.42F;
        hornLeft.addChild(hornTipLeft);
        head.addChild(hornLeft);

        // crown band across the brow and five spikes
        crownBand = part(32, 8, -5.2F, -9.4F, -5.2F, 10.4F, 1.8F, 1.5F);
        head.addChild(crownBand);
        for (int i = 0; i < crownSpikes.length; i++) {
            float x = -4.0F + i * 2.0F;
            float h = i == 2 ? 4.2F : (i == 1 || i == 3 ? 3.2F : 2.4F);
            crownSpikes[i] = part(56, 8, -0.55F, -h, -0.55F, 1.1F, h, 1.1F);
            crownSpikes[i].setPos(x, -8.6F, -4.35F);
            head.addChild(crownSpikes[i]);
        }

        // broad shoulders and chest armor
        body.addChild(part(0, 32, -8.8F, -1.0F, -3.2F, 17.6F, 4.0F, 6.2F));
        body.addChild(part(0, 32, -4.6F, 10.0F, -2.6F, 9.2F, 3.0F, 5.2F));
        leftArm.addChild(part(0, 32, -2.0F, -3.4F, -4.0F, 6.5F, 4.0F, 8.0F));
        rightArm.addChild(part(0, 32, -4.5F, -3.4F, -4.0F, 6.5F, 4.0F, 8.0F));
        // pauldron spikes
        leftArm.addChild(part(56, 8, 1.5F, -6.2F, -1.0F, 1.4F, 3.0F, 1.4F));
        leftArm.addChild(part(56, 8, 1.5F, -5.6F, 2.2F, 1.2F, 2.6F, 1.2F));
        rightArm.addChild(part(56, 8, -2.9F, -6.2F, -1.0F, 1.4F, 3.0F, 1.4F));
        rightArm.addChild(part(56, 8, -2.7F, -5.6F, 2.2F, 1.2F, 2.6F, 1.2F));

        // claws
        rightArm.addChild(part(40, 52, -3.0F, 10.0F, -2.0F, 1.0F, 5.0F, 1.0F));
        rightArm.addChild(part(40, 52, -1.5F, 10.0F, -2.0F, 1.0F, 5.0F, 1.0F));
        rightArm.addChild(part(40, 52, 0.0F, 10.0F, -2.0F, 1.0F, 5.0F, 1.0F));
        leftArm.addChild(part(40, 52, -1.0F, 10.0F, -2.0F, 1.0F, 7.0F, 1.0F));
        leftArm.addChild(part(40, 52, 0.5F, 10.0F, -2.0F, 1.0F, 7.0F, 1.0F));
        leftArm.addChild(part(40, 52, 2.0F, 10.0F, -2.0F, 1.0F, 7.0F, 1.0F));

        // heavy legs with armored boots
        rightLeg.addChild(part(0, 52, -2.6F, 0.0F, -3.0F, 5.2F, 8.0F, 1.0F));
        rightLeg.addChild(part(0, 52, -2.6F, 0.0F, 2.0F, 5.2F, 9.0F, 1.0F));
        rightLeg.addChild(part(16, 16, -2.6F, 10.0F, -4.0F, 5.2F, 2.0F, 3.0F));
        rightLeg.addChild(part(40, 52, -1.6F, 11.0F, -6.0F, 1.0F, 1.0F, 2.0F));
        rightLeg.addChild(part(40, 52, 0.6F, 11.0F, -6.0F, 1.0F, 1.0F, 2.0F));
        leftLeg.addChild(part(0, 52, -2.6F, 0.0F, -3.0F, 5.2F, 8.0F, 1.0F));
        leftLeg.addChild(part(0, 52, -2.6F, 0.0F, 2.0F, 5.2F, 9.0F, 1.0F));
        leftLeg.addChild(part(16, 16, -2.6F, 10.0F, -4.0F, 5.2F, 2.0F, 3.0F));
        leftLeg.addChild(part(40, 52, -1.6F, 11.0F, -6.0F, 1.0F, 1.0F, 2.0F));
        leftLeg.addChild(part(40, 52, 0.6F, 11.0F, -6.0F, 1.0F, 1.0F, 2.0F));

        // long royal cloak with five ragged tails
        cloak = part(0, 32, -6.5F, 0.0F, 0.0F, 13.0F, 17.0F, 1.2F);
        cloak.setPos(0.0F, 2.0F, 3.5F);
        body.addChild(cloak);
        float[] widths = {2.6F, 2.6F, 2.4F, 2.6F, 2.8F};
        float[] lengths = {8.0F, 11.0F, 12.0F, 10.0F, 7.5F};
        float x = -6.5F;
        for (int i = 0; i < tatters.length; i++) {
            tatters[i] = part(0, 52, 0.0F, 0.0F, 0.0F, widths[i], lengths[i], 1.2F);
            tatters[i].setPos(x, 17.0F, 0.0F);
            cloak.addChild(tatters[i]);
            x += 2.6F;
        }
    }

    private ModelRenderer part(int u, int v, float x, float y, float z, float w, float h, float d) {
        ModelRenderer renderer = new ModelRenderer(this, u, v);
        renderer.addBox(x, y, z, w, h, d);
        return renderer;
    }

    @Override
    public void setupAnim(DemonLordEntity lord, float limbSwing, float limbSwingAmount, float age,
                          float headYaw, float headPitch) {
        super.setupAnim(lord, limbSwing, limbSwingAmount, age, headYaw, headPitch);
        float speed = Math.min(1.0F, limbSwingAmount);
        float step = MathHelper.cos(limbSwing * 0.6662F);

        // heavy stride
        rightLeg.xRot = step * 0.62F * speed;
        leftLeg.xRot = -step * 0.62F * speed;
        rightLeg.y = 12.0F - Math.max(0.0F, MathHelper.sin(limbSwing * 0.6662F)) * 1.3F * speed;
        leftLeg.y = 12.0F - Math.max(0.0F, -MathHelper.sin(limbSwing * 0.6662F)) * 1.3F * speed;
        body.yRot += step * 0.1F * speed;
        body.zRot = MathHelper.sin(limbSwing * 0.6662F) * 0.05F * speed;

        // regal idle breathing
        body.xRot = MathHelper.sin(age * 0.04F) * 0.025F;
        head.zRot = MathHelper.sin(age * 0.04F) * 0.06F;
        head.xRot += 0.1F;

        // cloak and tatters trail behind every movement
        cloak.xRot = 0.1F + speed * 0.4F + MathHelper.sin(age * 0.07F) * 0.05F;
        cloak.zRot = MathHelper.sin(age * 0.05F) * 0.03F - body.yRot * 0.3F;
        for (int i = 0; i < tatters.length; i++) {
            tatters[i].xRot = 0.04F + speed * 0.16F
                    + MathHelper.sin(age * 0.14F + i * 1.9F) * (0.08F + speed * 0.1F);
            tatters[i].zRot = MathHelper.sin(age * 0.09F + i * 1.3F) * 0.06F;
        }

        // horns and crown gently catch the light as the head moves
        float shimmer = MathHelper.sin(age * 0.11F) * 0.03F;
        hornRight.zRot = -0.32F + shimmer;
        hornLeft.zRot = 0.32F - shimmer;
        hornTipRight.zRot = -0.42F + shimmer * 2.0F;
        hornTipLeft.zRot = 0.42F - shimmer * 2.0F;
        crownBand.xRot = MathHelper.sin(age * 0.05F) * 0.02F;

        int emerge = lord.getEmerge();
        int summon = lord.getSummonTicks();
        int rain = lord.getRainTicks();
        int cast = lord.getCastTicks();

        if (emerge > 0) {
            // clawing his way out of the ground, arms thrown high
            float raise = Math.min(1.0F, emerge / 20.0F);
            float tremble = MathHelper.sin(age * 0.7F) * 0.14F * raise;
            rightArm.xRot = -2.85F * raise + tremble;
            leftArm.xRot = -2.85F * raise - tremble;
            rightArm.zRot = -0.3F * raise;
            leftArm.zRot = 0.3F * raise;
            head.xRot = 0.55F * raise;
            body.xRot = 0.12F * raise;
        } else if (summon > 0) {
            float up = Math.min(1.0F, summon / 12.0F);
            if (summon > DemonLordEntity.SUMMON_RELEASE + 6) {
                // arms raised high, purple energy gathers above the palms
                float pulse = MathHelper.sin(age * 0.55F) * 0.12F;
                rightArm.xRot = -3.0F + pulse;
                leftArm.xRot = -3.0F - pulse;
                rightArm.zRot = -0.28F - up * 0.12F;
                leftArm.zRot = 0.28F + up * 0.12F;
                rightArm.yRot = 0.0F;
                leftArm.yRot = 0.0F;
                head.xRot -= 0.3F - MathHelper.sin(age * 0.3F) * 0.04F;
                body.xRot = -0.08F;
            } else {
                // slam both arms down as the minions burst from the ground
                float slam = MathHelper.clamp((DemonLordEntity.SUMMON_RELEASE + 6 - summon) / 10.0F, 0.0F, 1.0F);
                float ease = slam * slam * (3.0F - 2.0F * slam);
                rightArm.xRot = -3.0F + ease * 1.55F;
                leftArm.xRot = -3.0F + ease * 1.55F;
                rightArm.zRot = -0.4F + ease * 0.3F;
                leftArm.zRot = 0.4F - ease * 0.3F;
                head.xRot += ease * 0.3F;
                body.xRot = -0.08F + ease * 0.22F;
            }
        } else if (rain > 0) {
            // both arms stretched to the sky, calling the dark rain
            float pulse = MathHelper.sin(age * 0.3F) * 0.06F;
            rightArm.xRot = -3.08F + pulse;
            leftArm.xRot = -3.08F - pulse;
            rightArm.zRot = -0.2F;
            leftArm.zRot = 0.2F;
            rightArm.yRot = 0.0F;
            leftArm.yRot = 0.0F;
            head.xRot -= 0.42F;
            body.xRot = -0.1F + MathHelper.sin(age * 0.45F) * 0.02F;
            body.zRot = MathHelper.sin(age * 0.5F) * 0.015F;
        } else if (cast > 0) {
            // right hand thrust forward, a bolt forming in the palm
            float charge = MathHelper.clamp(1.0F - cast / 24.0F, 0.0F, 1.0F);
            rightArm.xRot = -1.5F - charge * 0.12F + MathHelper.sin(age * 0.8F) * 0.04F;
            rightArm.yRot = -0.35F;
            rightArm.zRot = 0.12F;
            leftArm.xRot = -0.55F - MathHelper.sin(age * 0.15F) * 0.06F;
            leftArm.zRot = 0.1F;
            body.yRot -= 0.15F * charge;
            head.xRot -= 0.12F;
        } else if (lord.isAggressive()) {
            // battle stance: arms spread low, head lowered
            rightArm.xRot = -0.42F + MathHelper.sin(age * 0.2F) * 0.08F - attackTime * 0.8F;
            leftArm.xRot = -0.42F - MathHelper.sin(age * 0.2F) * 0.08F - attackTime * 0.8F;
            rightArm.zRot = -0.16F;
            leftArm.zRot = 0.16F;
            head.xRot -= 0.1F;
        } else {
            // calm stance: hands folded near the chest
            rightArm.xRot -= 0.35F + MathHelper.sin(age * 0.05F) * 0.05F;
            leftArm.xRot -= 0.35F - MathHelper.sin(age * 0.05F) * 0.05F;
            rightArm.zRot = 0.18F;
            leftArm.zRot = -0.18F;
        }
        // keep the arm swing from overriding the custom poses too abruptly
        if (attackTime > 0.0F && emerge <= 0 && summon <= 0 && rain <= 0 && cast <= 0) {
            rightArm.xRot -= attackTime * 0.6F;
            rightArm.zRot -= MathHelper.sin(MathHelper.sqrt(attackTime) * (float) Math.PI * 2.0F) * 0.2F;
        }
    }
}
