package com.example.adamantium.dragon;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.entity.LivingEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Poison dragon venom burning through a creature, the toxic counterpart of {@link PurpleFire}
 * and {@link IceFire}. The remaining venom time lives in the entity's Forge persistent data,
 * so it survives save/load without touching the entity's NBT layout. Every second the target
 * takes one point of poison damage and is poisoned, while green acid particles ooze around it.
 */
@Mod.EventBusSubscriber(modid = AdamantiumMod.MOD_ID)
public final class PoisonFire {
    private static final String TAG = "AdamantiumPoisonFire";
    /** Five seconds, same as Ice and Fire's setSecondsOnFire(5) after a breath hit. */
    public static final int DURATION = 100;
    private static final DamageSource POISON_FIRE = new DamageSource("adamantiumPoisonFire");

    private PoisonFire() {
    }

    /** Applies (or refreshes) five seconds of venom and poisons the target. */
    public static void ignite(LivingEntity entity) {
        if (entity.level.isClientSide || entity.isSpectator() || entity.isInvulnerable()) {
            return;
        }
        CompoundNBT data = entity.getPersistentData();
        if (data.getInt(TAG) < DURATION) {
            data.putInt(TAG, DURATION);
        }
        // Undead are immune to vanilla poison, so venom also deals its own damage over time.
        if (!entity.isInWaterRainOrBubble()) {
            entity.addEffect(new EffectInstance(Effects.POISON, 80, 0));
        }
        // Initial burst so the hit itself visibly coats the creature in venom.
        emitVenom(entity, 12, 6);
    }

    /** Sends slime droplets, toxic puffs and sparks over the target's bounding box. */
    private static void emitVenom(LivingEntity living, int droplets, int clouds) {
        if (!(living.level instanceof ServerWorld)) {
            return;
        }
        ServerWorld world = (ServerWorld) living.level;
        double x = living.getX();
        double y = living.getY() + living.getBbHeight() * 0.5D;
        double z = living.getZ();
        double spreadXZ = living.getBbWidth() * 0.45D;
        double spreadY = living.getBbHeight() * 0.4D;
        if (droplets > 0) {
            world.sendParticles(ParticleTypes.ITEM_SLIME, x, y, z, droplets,
                    spreadXZ, spreadY, spreadXZ, 0.02D);
        }
        if (clouds > 0) {
            world.sendParticles(ParticleTypes.CLOUD, x, y, z, clouds,
                    spreadXZ * 0.8D, spreadY * 0.8D, spreadXZ * 0.8D, 0.01D);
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
        // Water washes the venom off.
        if (!living.isAlive() || living.isSpectator() || living.isInWaterRainOrBubble()) {
            data.remove(TAG);
            return;
        }
        if (ticks % 20 == 0) {
            living.hurt(POISON_FIRE, 1.0F);
            living.addEffect(new EffectInstance(Effects.POISON, 40, 0));
        }
        // A steady ooze of venom envelops the poisoned creature.
        emitVenom(living, 2, (ticks & 1) == 0 ? 1 : 0);
        if ((ticks & 3) == 0) {
            if (living.level instanceof ServerWorld) {
                ServerWorld world = (ServerWorld) living.level;
                world.sendParticles(ParticleTypes.ENCHANT, living.getX(),
                        living.getY() + living.getBbHeight() * 0.6D, living.getZ(), 1,
                        living.getBbWidth() * 0.3D, living.getBbHeight() * 0.3D, living.getBbWidth() * 0.3D, 0.01D);
            }
        }
        ticks--;
        if (!living.isAlive() || ticks <= 0) {
            data.remove(TAG);
        } else {
            data.putInt(TAG, ticks);
        }
    }
}
