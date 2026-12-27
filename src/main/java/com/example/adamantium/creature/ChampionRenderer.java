package com.example.adamantium.creature;

import com.example.adamantium.AdamantiumMod;
import com.example.adamantium.demonlord.EntityGlowLayer;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

/**
 * The Fallen Champion: a tall armoured knight with a crimson cloak and his own greatsword.
 * The custom model and renderer replace the vanilla skeleton renderer, so neither the
 * oversized held iron sword nor the vanilla helmet layer is drawn on top of the armour.
 */
public class ChampionRenderer extends MobRenderer<FallenChampionEntity, ChampionModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/fallen_champion.png");
    private static final ResourceLocation GLOW =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/fallen_champion_glow.png");

    public ChampionRenderer(EntityRendererManager manager) {
        super(manager, new ChampionModel(), 0.55F);
        addLayer(new EntityGlowLayer<>(this, GLOW));
    }

    @Override
    protected void scale(FallenChampionEntity champion, MatrixStack stack, float partialTicks) {
        stack.scale(1.22F, 1.22F, 1.22F);
    }

    @Override
    public ResourceLocation getTextureLocation(FallenChampionEntity champion) {
        return TEXTURE;
    }
}
