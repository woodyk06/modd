package com.example.adamantium.dragon;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.entity.LivingEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.DamageSource;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Purple dragon fire burning on a creature, used instead of vanilla setSecondsOnFire (whose overlay is orange).
 * The remaining burn time lives in the entity's Forge persistent data, so it survives save/load without
 * adding a custom effect or touching the entity's NBT layout. Every second the target takes one point of
 * fire damage, and purple flames keep licking around its bounding box while the burn lasts.
 */
@Mod.EventBusSubscriber(modid = AdamantiumMod.MOD_ID)
public final class PurpleFire {
    private static final String TAG = "AdamantiumPurpleFire";
    /** Five seconds, same as Ice and Fire's setSecondsOnFire(5) after a breath hit. */
    public static final int DURATION = 100;
    private static final DamageSource PURPLE_FIRE = new DamageSource("adamantiumPurpleFire").setIsFire();

    private PurpleFire() {
    }

    /** Applies (or refreshes) five seconds of purple fire. Fire immune creatures are left alone, like vanilla. */
    public static void ignite(LivingEntity entity) {
        if (entity.level.isClientSide || entity.isSpectator() || entity.fireImmune()) {
            return;
        }
        CompoundNBT data = entity.getPersistentData();
        if (data.getInt(TAG) < DURATION) {
            data.putInt(TAG, DURATION);
        }
        // Initial puff so the hit itself visibly turns the creature purple.
        emitFlames(entity, 10, 5);
    }

    /** Sends purple flame particles over the target's bounding box to every nearby client. */
    private static void emitFlames(LivingEntity living, int breath, int portal) {
        if (!(living.level instanceof ServerWorld)) {
            return;
        }
        ServerWorld world = (ServerWorld) living.level;
        double x = living.getX();
        double y = living.getY() + living.getBbHeight() * 0.5D;
        double z = living.getZ();
        double spreadXZ = living.getBbWidth() * 0.45D;
        double spreadY = living.getBbHeight() * 0.4D;
        if (breath > 0) {
            world.sendParticles(ParticleTypes.DRAGON_BREATH, x, y, z, breath,
                    spreadXZ, spreadY, spreadXZ, 0.015D);
        }
        if (portal > 0) {
            world.sendParticles(ParticleTypes.PORTAL, x, y, z, portal,
                    spreadXZ * 0.8D, spreadY * 0.8D, spreadXZ * 0.8D, 0.04D);
        }
    }

    @SubscribeEvent
    public static void onLivingUpdate(LivingUpdateEvent event) {
        LivingEntity living = event.getEntityLiving();
        if (living.level.isClientSide) {
            return;
        }
        CompoundNBT data = living.getPersistentData();
        int ticks = data.getInt(TAG);
        if (ticks <= 0) {
            return;
        }
        // Water or rain puts the purple fire out, just like vanilla fire.
        if (!living.isAlive() || living.isSpectator() || living.isInWaterRainOrBubble()) {
            data.remove(TAG);
            return;
        }
        if (ticks % 20 == 0) {
            living.hurt(PURPLE_FIRE, 1.0F);
        }
        // A steady column of purple flames envelops the burning creature.
        emitFlames(living, 2, (ticks & 1) == 0 ? 1 : 0);
        ticks--;
        if (!living.isAlive() || ticks <= 0) {
            data.remove(TAG);
        } else {
            data.putInt(TAG, ticks);
        }
    }
}
