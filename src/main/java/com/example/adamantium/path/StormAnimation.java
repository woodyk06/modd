package com.example.adamantium.path;

import com.example.adamantium.AdamantiumMod;
import com.mojang.blaze3d.matrix.MatrixStack;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Leap, spin and strike: the whole body in third person, the sword in first person. */
@Mod.EventBusSubscriber(modid = AdamantiumMod.MOD_ID, value = Dist.CLIENT)
public class StormAnimation {
    private static final float LENGTH = 18.0F; // ticks
    private static final float STRIKE = SwordStorm.WINDUP / LENGTH;
    private static final Map<Integer, Long> STARTED = new HashMap<>();

    public static void start(int entity) {
        if (Minecraft.getInstance().level != null) STARTED.put(entity, Minecraft.getInstance().level.getGameTime());
    }

    /** 0..1 while the animation runs, -1 otherwise. */
    private static float progress(PlayerEntity player, float partialTicks) {
        Long start = STARTED.get(player.getId());
        if (start == null) return -1.0F;
        float time = (player.level.getGameTime() - start + partialTicks) / LENGTH;
        return time >= 0.0F && time < 1.0F ? time : -1.0F;
    }

    private static float smooth(float value) {
        float x = MathHelper.clamp(value, 0.0F, 1.0F);
        return x * x * (3.0F - 2.0F * x);
    }

    // lowest priority: nothing can cancel the event after the matrix is pushed
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void beforePlayer(RenderPlayerEvent.Pre event) {
        float time = progress(event.getPlayer(), event.getPartialRenderTick());
        MatrixStack stack = event.getMatrixStack();
        stack.pushPose();
        if (time < 0.0F) return;
        stack.translate(0.0D, 0.9D, 0.0D);
        // one full turn while rising
        stack.mulPose(Vector3f.YP.rotationDegrees(360.0F * smooth(time / STRIKE)));
        // lean into the strike, then straighten up
        float lean = time < STRIKE ? -15.0F * smooth(time / STRIKE)
                : 40.0F * (1.0F - smooth((time - STRIKE) / (1.0F - STRIKE)));
        float yaw = event.getPlayer().yBodyRot;
        stack.mulPose(Vector3f.YP.rotationDegrees(-yaw));
        stack.mulPose(Vector3f.XP.rotationDegrees(lean));
        stack.mulPose(Vector3f.YP.rotationDegrees(yaw));
        stack.translate(0.0D, -0.9D, 0.0D);
    }

    @SubscribeEvent
    public static void afterPlayer(RenderPlayerEvent.Post event) {
        event.getMatrixStack().popPose();
    }

    @SubscribeEvent
    public static void onHand(RenderHandEvent event) {
        if (event.getHand() != Hand.MAIN_HAND || Minecraft.getInstance().player == null) return;
        float time = progress(Minecraft.getInstance().player, event.getPartialTicks());
        if (time < 0.0F) return;
        MatrixStack stack = event.getMatrixStack();
        if (time < STRIKE) {
            // raise the sword over the head
            float up = smooth(time / STRIKE);
            stack.translate(-0.35D * up, 0.35D * up, 0.0D);
            stack.mulPose(Vector3f.XP.rotationDegrees(35.0F * up));
            stack.mulPose(Vector3f.ZP.rotationDegrees(25.0F * up));
        } else {
            // slam it down and bring it back
            float back = smooth((time - STRIKE) / (1.0F - STRIKE));
            float hit = 1.0F - back;
            stack.translate(-0.45D * hit, -0.25D * hit, -0.15D * hit);
            stack.mulPose(Vector3f.XP.rotationDegrees(-65.0F * hit));
            stack.mulPose(Vector3f.ZP.rotationDegrees(20.0F * hit));
        }
    }
}
