package com.example.adamantium.dragon;

import com.example.adamantium.AdamantiumMod;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.IEntityRenderer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ResourceLocation;

/** Renders the equipped dragon armor plates over the animated dragon model, one texture per tier. */
public class DragonArmorLayer extends LayerRenderer<InfectedDragonEntity, InfectedDragonModel> {
    private static final ResourceLocation[] TEXTURES = {
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/infected_dragon_armor_adamantium.png"),
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/infected_dragon_armor_reinforced.png"),
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/infected_dragon_armor_ancient.png")
    };

    public DragonArmorLayer(IEntityRenderer<InfectedDragonEntity, InfectedDragonModel> renderer) {
        super(renderer);
    }

    @Override
    public void render(MatrixStack stack, IRenderTypeBuffer buffer, int packedLight, InfectedDragonEntity dragon,
                       float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        for (DragonArmorSlot slot : DragonArmorSlot.values()) {
            int tier = dragon.getArmorTier(slot);
            if (tier < 0 || tier >= TEXTURES.length) continue;
            IVertexBuilder builder = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURES[tier]));
            getParentModel().renderArmorSlot(stack, builder, packedLight, OverlayTexture.NO_OVERLAY, slot.index);
        }
    }
}
