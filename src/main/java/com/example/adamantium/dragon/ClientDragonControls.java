package com.example.adamantium.dragon;

import com.example.adamantium.path.PathNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Client-side half of Ice and Fire's EntityDragonBase#updateClientControls:
 * space = ascend, X = descend, G = fire breath (strike), shift = dismount. WASD movement input
 * is sent too so the dragon can fly horizontally and walk on the ground under the rider's control.
 */
@OnlyIn(Dist.CLIENT)
public final class ClientDragonControls {
    private static int lastDragonId = -1;
    private static byte lastState;
    private static float lastForward;
    private static float lastStrafe;

    private ClientDragonControls() {
    }

    public static void tick(InfectedDragonEntity dragon) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || !dragon.isRidingPlayer(minecraft.player)) {
            lastDragonId = -1;
            return;
        }
        boolean up = minecraft.options.keyJump.isDown();
        boolean down = DragonKeys.DOWN.isDown();
        boolean dismount = minecraft.options.keyShift.isDown();
        boolean breath = DragonKeys.BREATH.isDown();
        dragon.goUp(up);
        dragon.goDown(down);
        dragon.goStrike(breath);
        dragon.goDismount(dismount);
        float forward = 0.0F;
        float strafe = 0.0F;
        if (minecraft.screen == null) {
            forward = MathHelper.clamp(minecraft.player.zza, -1.0F, 1.0F);
            strafe = MathHelper.clamp(minecraft.player.xxa, -1.0F, 1.0F);
        }
        if (Math.abs(forward) < 0.01F) {
            forward = 0.0F;
        }
        if (Math.abs(strafe) < 0.01F) {
            strafe = 0.0F;
        }
        boolean changed = dragon.getId() != lastDragonId || dragon.getControlState() != lastState
                || Math.abs(forward - lastForward) > 0.001F || Math.abs(strafe - lastStrafe) > 0.001F;
        if (changed) {
            PathNetwork.sendDragonControl(dragon.getId(), dragon.getControlState(), forward, strafe,
                    dragon.getX(), dragon.getY(), dragon.getZ());
            lastDragonId = dragon.getId();
            lastState = dragon.getControlState();
            lastForward = forward;
            lastStrafe = strafe;
        }
    }
}
