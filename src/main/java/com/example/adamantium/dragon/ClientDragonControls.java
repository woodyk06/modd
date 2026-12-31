package com.example.adamantium.dragon;

import com.example.adamantium.path.PathNetwork;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Client-side half of Ice and Fire's EntityDragonBase#updateClientControls:
 * space = ascend, X = descend, shift = dismount. State changes are sent to the server.
 */
@OnlyIn(Dist.CLIENT)
public final class ClientDragonControls {
    private ClientDragonControls() {
    }

    public static void tick(InfectedDragonEntity dragon) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || !dragon.isRidingPlayer(minecraft.player)) {
            return;
        }
        boolean up = minecraft.options.keyJump.isDown();
        boolean down = DragonKeys.DOWN.isDown();
        boolean dismount = minecraft.options.keyShift.isDown();
        byte previous = dragon.getControlState();
        dragon.goUp(up);
        dragon.goDown(down);
        dragon.goDismount(dismount);
        if (dragon.getControlState() != previous) {
            PathNetwork.sendDragonControl(dragon.getId(), dragon.getControlState(),
                    dragon.getX(), dragon.getY(), dragon.getZ());
        }
    }
}
