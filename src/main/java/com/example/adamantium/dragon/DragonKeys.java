package com.example.adamantium.dragon;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.util.InputMappings;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;

/** Ice and Fire style keybinds for the ridden dragon (default X = descend). */
@Mod.EventBusSubscriber(modid = AdamantiumMod.MOD_ID, value = Dist.CLIENT)
public final class DragonKeys {
    public static final KeyBinding DOWN = new KeyBinding("key.adamantium.dragon_down",
            InputMappings.Type.KEYSYM, 88, "key.categories.adamantium");

    private DragonKeys() {
    }
}
