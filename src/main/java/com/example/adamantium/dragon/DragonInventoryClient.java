package com.example.adamantium.dragon;

import com.example.adamantium.AdamantiumMod;
import com.example.adamantium.path.PathNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * While riding a tamed dragon, the inventory key (E by default) opens the dragon's armor window
 * instead of the player's own inventory, mirroring how vanilla handles horses.
 */
@Mod.EventBusSubscriber(modid = AdamantiumMod.MOD_ID, value = Dist.CLIENT)
public final class DragonInventoryClient {
    private DragonInventoryClient() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.screen != null) {
            return;
        }
        Entity vehicle = minecraft.player.getVehicle();
        if (!(vehicle instanceof InfectedDragonEntity)) {
            return;
        }
        InfectedDragonEntity dragon = (InfectedDragonEntity) vehicle;
        if (!dragon.isTame() || !dragon.isOwnedBy(minecraft.player)) {
            return;
        }
        boolean open = false;
        while (minecraft.options.keyInventory.consumeClick()) {
            open = true;
        }
        if (open) {
            PathNetwork.sendOpenDragonInventory();
        }
    }
}
