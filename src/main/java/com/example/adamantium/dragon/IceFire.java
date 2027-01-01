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
 * Ice dragon frost burning on a creature, the icy counterpart of {@link PurpleFire}.
 * The remaining frost time lives in the entity's Forge persistent data, so it survives save/load
 * without adding a custom effect or touching the entity's NBT layout. Every second the target takes
 * one point of damage and is slowed, while pale blue frost particles swirl around its bounding box.
 */
@Mod.EventBusSubscriber(modid = AdamantiumMod.MOD_ID)
public final class IceFire {
    private static final String TAG = "AdamantiumIceFire";
    /** Five seconds, same as Ice and Fire's setSecondsOnFire(5) after a breath hit. */
    public static final int DURATION = 100;
    private static final DamageSource ICE_FIRE = new DamageSource("adamantiumIceFire");

    private IceFire() {
    }

    /** Applies (or refreshes) five seconds of frost and chills the target with slowness. */
    public static void ignite(LivingEntity entity) {
        if (entity.level.isClientSide || entity.isSpectator()) {
            return;
        }
        CompoundNBT data = entity.getPersistentData();
        if (data.getInt(TAG) < DURATION) {
            data.putInt(TAG, DURATION);
        }
        entity.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 60, 1));
        // Initial burst so the hit itself visibly coats the creature in frost.
        emitFrost(entity, 12, 6);
    }

    /** Sends snowball flakes, cloud puffs and end-rod sparks over the target's bounding box. */
    private static void emitFrost(LivingEntity living, int flakes, int clouds) {
        if (!(living.level instanceof ServerWorld)) {
            return;
        }
        ServerWorld world = (ServerWorld) living.level;
        double x = living.getX();
        double y = living.getY() + living.getBbHeight() * 0.5D;
        double z = living.getZ();
        double spreadXZ = living.getBbWidth() * 0.45D;
        double spreadY = living.getBbHeight() * 0.4D;
        if (flakes > 0) {
            world.sendParticles(ParticleTypes.ITEM_SNOWBALL, x, y, z, flakes,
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
        // Lava melts the frost off, the icy mirror of water putting out purple fire.
        if (!living.isAlive() || living.isSpectator() || living.isInLava()) {
            data.remove(TAG);
            return;
        }
        if (ticks % 20 == 0) {
            living.hurt(ICE_FIRE, 1.0F);
            living.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 40, 0));
        }
        // A steady swirl of frost envelops the chilled creature.
        emitFrost(living, 2, (ticks & 1) == 0 ? 1 : 0);
        if ((ticks & 3) == 0) {
            if (living.level instanceof ServerWorld) {
                ServerWorld world = (ServerWorld) living.level;
                world.sendParticles(ParticleTypes.END_ROD, living.getX(),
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
