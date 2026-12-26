package com.example.adamantium.demonlord;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class DarkBatRenderer extends MobRenderer<DarkBatEntity, DarkBatModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/dark_bat.png");
    private static final ResourceLocation GLOW =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/dark_bat_glow.png");

    public DarkBatRenderer(EntityRendererManager manager) {
        super(manager, new DarkBatModel(TEXTURE), 0.25F);
        addLayer(new EntityGlowLayer<>(this, GLOW));
    }

    @Override
    public ResourceLocation getTextureLocation(DarkBatEntity bat) {
        return TEXTURE;
    }
}
