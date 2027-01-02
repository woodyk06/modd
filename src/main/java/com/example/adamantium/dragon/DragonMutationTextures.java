package com.example.adamantium.dragon;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.ResourceLocation;

/** Client-only texture sets for every dragon species and colour mutation. */
public final class DragonMutationTextures {
    private DragonMutationTextures() {
    }

    public static ResourceLocation[] textures(String species) {
        ResourceLocation[] result = new ResourceLocation[DragonMutation.COUNT];
        for (int i = 0; i < DragonMutation.COUNT; i++) {
            String id = DragonMutation.id(i);
            String file = id.isEmpty() ? species : species + "_" + id;
            result[i] = new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/" + file + ".png");
        }
        return result;
    }

    public static RenderType[] glowTypes(String species) {
        RenderType[] result = new RenderType[DragonMutation.COUNT];
        for (int i = 0; i < DragonMutation.COUNT; i++) {
            String id = DragonMutation.id(i);
            String file = id.isEmpty() ? species + "_glow" : species + "_" + id + "_glow";
            result[i] = RenderType.eyes(new ResourceLocation(AdamantiumMod.MOD_ID,
                    "textures/entity/" + file + ".png"));
        }
        return result;
    }
}
