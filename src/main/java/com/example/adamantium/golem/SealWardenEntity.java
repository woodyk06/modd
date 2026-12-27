package com.example.adamantium.golem;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

/**
 * The Seal Warden: the first enemy of the new tier, standing watch in the sealed passage under the old city.
 * He is tougher than a cave guardian and, when a player comes close, plants himself in place and gathers
 * the seal's power for a moment before loosing it in a shockwave that hurls and slows everyone around him.
 */
public class SealWardenEntity extends GolemEntity {
    private static final int PULSE_WINDUP = 26;
    private static final double PULSE_RADIUS = 4.6D;
    private static final float PULSE_DAMAGE = 7.0F;

    private int pulseTicks;
    private int pulseCooldown = 60;
    private final Set<UUID> pulseHits = new HashSet<>();

    public SealWardenEntity(EntityType<? extends SealWardenEntity> type, World world) {
        super(type, world);
        xpReward = 30;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 80D)
                .add(Attributes.MOVEMENT_SPEED, 0.32D)
                .add(Attributes.ATTACK_DAMAGE, 12D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8D)
                .add(Attributes.ARMOR, 10D)
                .add(Attributes.FOLLOW_RANGE, 28.0D);
    }

    @Override
    protected SoundEvent sound(int kind) {
        return GolemRegistry.WARDEN_SOUNDS.get(kind).get();
    }

    public int getPulseTicks() {
        return pulseTicks;
    }

    @Override
    public float getVoicePitch() {
        return 0.8F + random.nextFloat() * 0.1F;
    }

    @Override
    public void aiStep() {
        int startPulse = pulseTicks;
        boolean rooted = !level.isClientSide && startPulse > 0;
        double holdX = getX();
        double holdZ = getZ();
        super.aiStep();
        if (rooted) {
            setPos(holdX, getY(), holdZ);
            Vector3d velocity = getDeltaMovement();
            setDeltaMovement(0.0D, velocity.y, 0.0D);
        }
        if (level.isClientSide || !isAlive()) return;
        ServerWorld world = (ServerWorld) level;

        if (pulseTicks > 0) {
            tickPulse(world);
            return;
        }
        if (pulseCooldown > 0) pulseCooldown--;
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive() || pulseCooldown > 0) return;
        double distanceSq = distanceToSqr(target);
        if (distanceSq > PULSE_RADIUS * PULSE_RADIUS || !canSee(target)) return;
        beginPulse(world);
    }

    private void beginPulse(ServerWorld world) {
        pulseTicks = PULSE_WINDUP;
        pulseHits.clear();
        throwTicks = 20;
        level.broadcastEntityEvent(this, (byte) 5); // reuse the raised-arms pose of the golems
        playSound(GolemRegistry.WARDEN_SOUNDS.get(4).get(), 0.9F, 0.7F);
        world.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_ACTIVATE, SoundCategory.HOSTILE, 0.7F, 0.6F);
        getNavigation().stop();
    }

    private void tickPulse(ServerWorld world) {
        pulseTicks--;
        double progress = 1.0D - pulseTicks / (double) PULSE_WINDUP;
        double radius = PULSE_RADIUS * (0.35D + 0.65D * progress);
        // the ring of amber sparks closes on the warden, showing exactly where the shockwave will land
        for (int i = 0; i < 10; i++) {
            double angle = Math.PI * 2.0D * i / 10.0D + progress * 1.2D;
            world.sendParticles(new RedstoneParticleData(1.0F, 0.72F, 0.25F, 1.4F),
                    getX() + Math.cos(angle) * radius, getY() + 0.25D + progress * 1.2D, getZ() + Math.sin(angle) * radius,
                    1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        if (pulseTicks % 6 == 0) {
            playSound(SoundEvents.BEACON_AMBIENT, 0.6F, (float) (0.6D + progress * 0.5D));
        }
        if (pulseTicks > 0) return;

        // release: everything around the warden is thrown back and slowed
        for (PlayerEntity hit : world.getEntitiesOfClass(PlayerEntity.class,
                getBoundingBox().inflate(PULSE_RADIUS, 3.0D, PULSE_RADIUS),
                e -> e.isAlive() && e.distanceToSqr(this) <= PULSE_RADIUS * PULSE_RADIUS)) {
            if (!pulseHits.add(hit.getUUID())) continue;
            Vector3d push = hit.position().subtract(position());
            push = new Vector3d(push.x, 0.0D, push.z);
            if (push.lengthSqr() < 0.01D) push = new Vector3d(MathHelper.sin(yRot * 0.017453292F), 0.0D,
                    -MathHelper.cos(yRot * 0.017453292F));
            push = push.normalize();
            if (hit.hurt(DamageSource.mobAttack(this), PULSE_DAMAGE)) {
                hit.setDeltaMovement(hit.getDeltaMovement().add(push.x * 0.8D, 0.42D, push.z * 0.8D));
                hit.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 60, 0));
            }
        }
        world.sendParticles(new RedstoneParticleData(1.0F, 0.72F, 0.25F, 1.6F),
                getX(), getY() + 0.8D, getZ(), 70, PULSE_RADIUS * 0.7D, 0.35D, PULSE_RADIUS * 0.7D, 0.06D);
        world.sendParticles(ParticleTypes.CRIT, getX(), getY() + 0.8D, getZ(),
                40, PULSE_RADIUS * 0.6D, 0.3D, PULSE_RADIUS * 0.6D, 0.25D);
        world.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE, SoundCategory.HOSTILE, 1.0F, 0.7F);
        playSound(GolemRegistry.WARDEN_SOUNDS.get(4).get(), 1.0F, 0.55F);
        pulseCooldown = 100;
    }

    @Override
    public boolean doHurtTarget(net.minecraft.entity.Entity target) {
        // the pulse is his whole attack while he is gathering it
        if (pulseTicks > 0) return false;
        return super.doHurtTarget(target);
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putInt("WardenPulseTicks", pulseTicks);
        nbt.putInt("WardenPulseCooldown", pulseCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT nbt) {
        super.readAdditionalSaveData(nbt);
        pulseCooldown = nbt.getInt("WardenPulseCooldown");
        // an interrupted pulse is dropped rather than resumed after loading
        pulseTicks = 0;
        pulseHits.clear();
    }
}
