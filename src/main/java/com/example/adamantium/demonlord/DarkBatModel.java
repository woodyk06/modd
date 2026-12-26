package com.example.adamantium.demonlord;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

/** Dark bat: compact body, pointed ears, ragged leathery wings and a thin tail. */
public class DarkBatModel extends EntityModel<DarkBatEntity> {
    private final ResourceLocation texture;
    private final ModelRenderer body;
    private final ModelRenderer head;
    private final ModelRenderer earRight;
    private final ModelRenderer earLeft;
    private final ModelRenderer wingRight;
    private final ModelRenderer wingLeft;
    private final ModelRenderer tail;
    private final ModelRenderer legRight;
    private final ModelRenderer legLeft;

    public DarkBatModel(ResourceLocation texture) {
        this.texture = texture;
        texWidth = 64;
        texHeight = 32;

        body = new ModelRenderer(this, 0, 0);
        body.addBox(-2.5F, -2.5F, -3.5F, 5.0F, 5.0F, 8.0F);
        body.setPos(0.0F, 10.5F, 0.0F);

        head = new ModelRenderer(this, 0, 14);
        head.addBox(-2.5F, -2.5F, -3.5F, 5.0F, 5.0F, 5.0F);
        head.setPos(0.0F, -0.4F, -3.7F);
        body.addChild(head);

        earRight = new ModelRenderer(this, 22, 14);
        earRight.addBox(-0.8F, -3.4F, -0.8F, 1.6F, 3.4F, 1.6F);
        earRight.setPos(-1.8F, -2.4F, -0.4F);
        earRight.zRot = 0.22F;
        head.addChild(earRight);

        earLeft = new ModelRenderer(this, 22, 14);
        earLeft.addBox(-0.8F, -3.4F, -0.8F, 1.6F, 3.4F, 1.6F);
        earLeft.setPos(1.8F, -2.4F, -0.4F);
        earLeft.zRot = -0.22F;
        head.addChild(earLeft);

        wingRight = new ModelRenderer(this, 26, 0);
        wingRight.addBox(-11.5F, -0.5F, -3.0F, 11.5F, 1.0F, 7.0F);
        wingRight.setPos(-2.0F, 0.4F, 0.4F);
        body.addChild(wingRight);

        wingLeft = new ModelRenderer(this, 26, 0);
        wingLeft.addBox(0.0F, -0.5F, -3.0F, 11.5F, 1.0F, 7.0F);
        wingLeft.setPos(2.0F, 0.4F, 0.4F);
        body.addChild(wingLeft);

        tail = new ModelRenderer(this, 26, 10);
        tail.addBox(-1.5F, -1.0F, 0.0F, 3.0F, 2.0F, 5.0F);
        tail.setPos(0.0F, -0.4F, 4.5F);
        body.addChild(tail);

        legRight = new ModelRenderer(this, 42, 10);
        legRight.addBox(-0.7F, 0.0F, -0.7F, 1.4F, 3.2F, 1.4F);
        legRight.setPos(-1.3F, 2.3F, 1.4F);
        body.addChild(legRight);

        legLeft = new ModelRenderer(this, 42, 10);
        legLeft.addBox(-0.7F, 0.0F, -0.7F, 1.4F, 3.2F, 1.4F);
        legLeft.setPos(1.3F, 2.3F, 1.4F);
        body.addChild(legLeft);
    }

    @Override
    public void renderToBuffer(MatrixStack stack, IVertexBuilder buffer, int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        body.render(stack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }

    @Override
    public void setupAnim(DarkBatEntity bat, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        boolean chasing = bat.getTarget() != null && bat.getTarget().isAlive();
        float rate = chasing ? 1.05F : 0.55F;
        float flap = MathHelper.sin(ageInTicks * rate) * (chasing ? 0.85F : 0.62F);
        wingRight.zRot = flap;
        wingLeft.zRot = -flap;
        // wings sweep back and forward a little with every stroke
        float sweep = MathHelper.cos(ageInTicks * rate) * 0.12F;
        wingRight.yRot = -sweep + (chasing ? 0.2F : 0.0F);
        wingLeft.yRot = sweep - (chasing ? 0.2F : 0.0F);
        // membrane tips flex slightly out of phase
        wingRight.xRot = -0.08F + MathHelper.cos(ageInTicks * rate) * 0.08F;
        wingLeft.xRot = -0.08F + MathHelper.cos(ageInTicks * rate) * 0.08F;

        body.y = 10.5F + MathHelper.cos(ageInTicks * rate * 0.5F) * 0.45F;
        body.xRot = chasing ? 0.24F : 0.05F + MathHelper.sin(ageInTicks * 0.08F) * 0.04F;
        body.zRot = MathHelper.sin(ageInTicks * 0.11F) * 0.06F;

        head.xRot = headPitch * ((float) Math.PI / 180F) * 0.6F + 0.12F;
        head.yRot = netHeadYaw * ((float) Math.PI / 180F) * 0.5F;
        if (bat.swinging) {
            head.xRot += 0.32F;
            body.xRot += 0.12F;
        }
        float earWiggle = MathHelper.sin(ageInTicks * 0.35F) * 0.1F;
        earRight.zRot = 0.22F + earWiggle;
        earLeft.zRot = -0.22F - earWiggle;

        tail.xRot = 0.28F + MathHelper.sin(ageInTicks * 0.4F) * 0.16F;
        tail.yRot = MathHelper.sin(ageInTicks * 0.22F) * 0.16F;

        float dangle = chasing ? 0.75F : 0.35F;
        legRight.xRot = dangle + MathHelper.sin(ageInTicks * 0.45F) * 0.18F;
        legLeft.xRot = dangle + MathHelper.sin(ageInTicks * 0.45F + 1.4F) * 0.18F;
    }
}
