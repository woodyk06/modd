package com.example.adamantium.path;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.util.InputMappings;
import net.minecraft.util.Hand;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Controls of the ability. While the key is not assigned the ability is on the right mouse button;
 * assigning a key in the controls menu moves it there.
 */
@Mod.EventBusSubscriber(modid = AdamantiumMod.MOD_ID, value = Dist.CLIENT)
public class StormKeys {
    public static final KeyBinding STORM = new KeyBinding("key.adamantium.storm",
            InputMappings.Type.KEYSYM, -1, "key.categories.adamantium");

    @SubscribeEvent
    public static void onRightClick(PlayerInteractEvent.RightClickItem event) {
        if (event.getWorld().isClientSide && STORM.isUnbound() && event.getHand() == Hand.MAIN_HAND
                && SwordPath.isAdamantiumSword(event.getItemStack()) && SwordPath.stage(ClientPath.kills) >= 5) {
            PathNetwork.useStorm();
        }
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        while (STORM.consumeClick()) {
            if (Minecraft.getInstance().player != null) PathNetwork.useStorm();
        }
    }
}
