package com.example.adamantium.dragon;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

/**
 * Small dark dragon hatchling: compact quadruped body, long neck and snout, curved horns,
 * leathery wings and a tapering tail. The same model is ready for bigger growth stages,
 * which are rendered by simply scaling the entity.
 */
public class InfectedDragonModel extends EntityModel<InfectedDragonEntity> {
    private final ResourceLocation texture;
    private final ModelRenderer body;
    private final ModelRenderer neck;
    private final ModelRenderer head;
    private final ModelRenderer snout;
    private final ModelRenderer hornRight;
    private final ModelRenderer hornLeft;
    private final ModelRenderer eyeRight;
    private final ModelRenderer eyeLeft;
    private final ModelRenderer wingRight;
    private final ModelRenderer wingLeft;
    private final ModelRenderer tailBase;
    private final ModelRenderer tailTip;
    private final ModelRenderer legFrontRight;
    private final ModelRenderer legFrontLeft;
    private final ModelRenderer legBackRight;
    private final ModelRenderer legBackLeft;

    public InfectedDragonModel(ResourceLocation texture) {
        this.texture = texture;
        texWidth = 64;
        texHeight = 64;

        body = new ModelRenderer(this, 0, 0);
        body.addBox(-3.0F, -3.0F, -6.0F, 6.0F, 6.0F, 11.0F);
        body.setPos(0.0F, 16.0F, 0.0F);

        neck = new ModelRenderer(this, 0, 0);
        neck.addBox(-2.0F, -2.0F, -6.0F, 4.0F, 4.0F, 6.0F);
        neck.setPos(0.0F, 14.5F, -5.5F);
        neck.xRot = -0.45F;
        body.addChild(neck);

        head = new ModelRenderer(this, 0, 0);
        head.addBox(-3.0F, -3.5F, -5.0F, 6.0F, 5.0F, 6.0F);
        head.setPos(0.0F, -2.5F, -5.5F);
        head.xRot = 0.45F;
        neck.addChild(head);

        snout = new ModelRenderer(this, 0, 0);
        snout.addBox(-1.8F, -1.2F, -3.5F, 3.6F, 2.4F, 4.0F);
        snout.setPos(0.0F, 0.9F, -4.7F);
        head.addChild(snout);

        hornRight = new ModelRenderer(this, 0, 0);
        hornRight.addBox(0.0F, -4.0F, -0.8F, 1.4F, 4.0F, 1.6F);
        hornRight.setPos(1.7F, -3.0F, -1.0F);
        hornRight.xRot = 0.55F;
        hornRight.zRot = -0.25F;
        head.addChild(hornRight);

        hornLeft = new ModelRenderer(this, 0, 0);
        hornLeft.addBox(-1.4F, -4.0F, -0.8F, 1.4F, 4.0F, 1.6F);
        hornLeft.setPos(-1.7F, -3.0F, -1.0F);
        hornLeft.xRot = 0.55F;
        hornLeft.zRot = 0.25F;
        head.addChild(hornLeft);

        // Bright violet eyes: the only boxes mapped to the glow part of the texture atlas.
        eyeRight = new ModelRenderer(this, 56, 0);
        eyeRight.addBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        eyeRight.setPos(1.1F, 0.3F, -5.15F);
        head.addChild(eyeRight);

        eyeLeft = new ModelRenderer(this, 56, 8);
        eyeLeft.addBox(-1.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        eyeLeft.setPos(-1.1F, 0.3F, -5.15F);
        head.addChild(eyeLeft);

        wingRight = new ModelRenderer(this, 0, 32);
        wingRight.addBox(0.0F, -0.5F, -3.5F, 1.0F, 12.0F, 9.0F);
        wingRight.setPos(2.8F, 14.5F, -2.0F);
        wingRight.yRot = -0.25F;

        wingLeft = new ModelRenderer(this, 0, 32);
        wingLeft.addBox(-1.0F, -0.5F, -3.5F, 1.0F, 12.0F, 9.0F);
        wingLeft.setPos(-2.8F, 14.5F, -2.0F);
        wingLeft.yRot = 0.25F;

        tailBase = new ModelRenderer(this, 0, 0);
        tailBase.addBox(-1.6F, -1.6F, 0.0F, 3.2F, 3.2F, 7.0F);
        tailBase.setPos(0.0F, 16.5F, 5.0F);
        tailBase.xRot = 0.35F;

        tailTip = new ModelRenderer(this, 0, 0);
        tailTip.addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 6.0F);
        tailTip.setPos(0.0F, 0.0F, 6.5F);
        tailTip.xRot = 0.35F;
        tailBase.addChild(tailTip);

        legFrontRight = new ModelRenderer(this, 0, 0);
        legFrontRight.addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F);
        legFrontRight.setPos(2.2F, 18.5F, -3.5F);

        legFrontLeft = new ModelRenderer(this, 0, 0);
        legFrontLeft.addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F);
        legFrontLeft.setPos(-2.2F, 18.5F, -3.5F);

        legBackRight = new ModelRenderer(this, 0, 0);
        legBackRight.addBox(-1.2F, 0.0F, -1.2F, 2.4F, 6.0F, 2.4F);
        legBackRight.setPos(2.2F, 18.5F, 3.5F);

        legBackLeft = new ModelRenderer(this, 0, 0);
        legBackLeft.addBox(-1.2F, 0.0F, -1.2F, 2.4F, 6.0F, 2.4F);
        legBackLeft.setPos(-2.2F, 18.5F, 3.5F);
    }

    @Override
    public void setupAnim(InfectedDragonEntity entity, float limbSwing, float limbSwingAmount,
            float ageInTicks, float netHeadYaw, float headPitch) {
        // Wings: slow idle breathing plus a stronger flap while airborne or running.
        boolean airborne = !entity.isOnGround();
        float flapSpeed = airborne ? 0.9F : 0.16F;
        float flapAmp = airborne ? 0.95F : 0.22F + limbSwingAmount * 0.3F;
        float flap = MathHelper.cos(ageInTicks * flapSpeed) * flapAmp;
        wingRight.zRot = -0.55F - flap;
        wingLeft.zRot = 0.55F + flap;

        // Head and neck look where the entity looks.
        neck.yRot = netHeadYaw * ((float) Math.PI / 180F) * 0.5F;
        head.yRot = netHeadYaw * ((float) Math.PI / 180F) * 0.5F;
        head.xRot = 0.45F + headPitch * ((float) Math.PI / 180F) * 0.6F;

        // Tail sways gently; the tip curls opposite to the base.
        float tailSway = MathHelper.cos(ageInTicks * 0.11F) * 0.18F;
        tailBase.yRot = tailSway;
        tailTip.yRot = tailSway * 1.6F;
        tailBase.xRot = 0.35F + MathHelper.cos(ageInTicks * 0.08F) * 0.06F;

        // Walk cycle for all four legs.
        legFrontRight.xRot = MathHelper.cos(limbSwing * 0.6662F) * 1.2F * limbSwingAmount;
        legBackLeft.xRot = MathHelper.cos(limbSwing * 0.6662F) * 1.2F * limbSwingAmount;
        legFrontLeft.xRot = MathHelper.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.2F * limbSwingAmount;
        legBackRight.xRot = MathHelper.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.2F * limbSwingAmount;

        // Sitting pose: fold legs and tuck the wings a little.
        if (entity.isInSittingPose()) {
            legFrontRight.xRot = -0.9F;
            legFrontLeft.xRot = -0.9F;
            legBackRight.xRot = 0.9F;
            legBackLeft.xRot = 0.9F;
            body.y = 17.5F;
            wingRight.zRot = -0.25F;
            wingLeft.zRot = 0.25F;
        } else {
            body.y = 16.0F;
        }
        tailBase.y = body.y + 0.5F;
    }

    @Override
    public void renderToBuffer(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight,
            int packedOverlay, float red, float green, float blue, float alpha) {
        body.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        wingRight.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        wingLeft.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        tailBase.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        legFrontRight.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        legFrontLeft.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        legBackRight.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        legBackLeft.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
