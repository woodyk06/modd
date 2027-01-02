package com.example.adamantium.dragon;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.ResourceLocation;

/**
 * Client-only texture sets for every dragon species. Variant 0 is the original texture, variants
 * 1..3 are the species' own rare colour breeds (species + "_" + variant id).
 */
public final class DragonMutationTextures {
    private DragonMutationTextures() {
    }

    public static ResourceLocation[] textures(String species) {
        ResourceLocation[] result = new ResourceLocation[DragonMutation.COUNT];
        for (int i = 0; i < DragonMutation.COUNT; i++) {
            String file = species + DragonMutation.fileSuffix(species, i);
            result[i] = new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/" + file + ".png");
        }
        return result;
    }

    public static RenderType[] glowTypes(String species) {
        RenderType[] result = new RenderType[DragonMutation.COUNT];
        for (int i = 0; i < DragonMutation.COUNT; i++) {
            String file = species + DragonMutation.fileSuffix(species, i) + "_glow";
            result[i] = RenderType.eyes(new ResourceLocation(AdamantiumMod.MOD_ID,
                    "textures/entity/" + file + ".png"));
        }
        return result;
    }
}
