package com.example.adamantium.dragon;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

/**
 * Legendary dragon: a white-gold dragon that plays by the same rules as the dark dragon
 * (taming, growth, riding, armor, inventory, elder stage) but at every stage is 10% larger
 * and 10% stronger (health, damage, armor, speed) than the other dragons.
 */
public class LegendaryDragonEntity extends InfectedDragonEntity {
    /** +10% size at every growth stage. */
    public static final float SIZE_MULTIPLIER = 1.10F;
    /** +10% strength (health, damage, armor, speed, breath) at every growth stage. */
    public static final double STRENGTH_MULTIPLIER = 1.10D;

    public LegendaryDragonEntity(EntityType<? extends InfectedDragonEntity> type, World world) {
        super(type, world);
    }

    /** Base attributes at day 0 are also 10% above the dark dragon's hatchling values. */
    public static AttributeModifierMap.MutableAttribute createLegendaryAttributes() {
        return InfectedDragonEntity.createAttributes()
                .add(Attributes.MAX_HEALTH, 48.0D * STRENGTH_MULTIPLIER)
                .add(Attributes.MOVEMENT_SPEED, 0.30D * STRENGTH_MULTIPLIER)
                .add(Attributes.FOLLOW_RANGE, 30.8D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D * STRENGTH_MULTIPLIER)
                .add(Attributes.ARMOR, 0.0D);
    }

    @Override
    protected double strengthMultiplier() {
        return STRENGTH_MULTIPLIER;
    }

    @Override
    public float getAgeScale() {
        return super.getAgeScale() * SIZE_MULTIPLIER;
    }

    @Override
    protected String elderNameKey() {
        return "entity.adamantium.legendary_dragon_elder";
    }

    @Override
    public SoundEvent getRoarSound() {
        int set = soundSet();
        return set == 0 ? LegendaryDragonRegistry.DRAGON_CHILD_ROAR.get()
                : (set == 1 ? LegendaryDragonRegistry.DRAGON_TEEN_ROAR.get() : LegendaryDragonRegistry.DRAGON_ADULT_ROAR.get());
    }

    @Override
    protected SoundEvent getAmbientSound() {
        int set = soundSet();
        return set == 0 ? LegendaryDragonRegistry.DRAGON_CHILD_IDLE.get()
                : (set == 1 ? LegendaryDragonRegistry.DRAGON_TEEN_IDLE.get() : LegendaryDragonRegistry.DRAGON_ADULT_IDLE.get());
    }

    @Override
    protected SoundEvent getHurtSound(net.minecraft.util.DamageSource source) {
        int set = soundSet();
        return set == 0 ? LegendaryDragonRegistry.DRAGON_CHILD_HURT.get()
                : (set == 1 ? LegendaryDragonRegistry.DRAGON_TEEN_HURT.get() : LegendaryDragonRegistry.DRAGON_ADULT_HURT.get());
    }

    @Override
    protected SoundEvent getDeathSound() {
        int set = soundSet();
        return set == 0 ? LegendaryDragonRegistry.DRAGON_CHILD_DEATH.get()
                : (set == 1 ? LegendaryDragonRegistry.DRAGON_TEEN_DEATH.get() : LegendaryDragonRegistry.DRAGON_ADULT_DEATH.get());
    }

    @Override
    protected SoundEvent getBreathSound() {
        return LegendaryDragonRegistry.DRAGON_BREATH.get();
    }

    /** Golden sparks and pale flame curling from the snout while idle. */
    @Override
    protected void spawnIdleWisp() {
        Vector3d look = getLookAngle();
        double x = getX() + look.x * (0.45D + getBbWidth());
        double y = getY() + getBbHeight() * 0.72D + look.y * 0.3D;
        double z = getZ() + look.z * (0.45D + getBbWidth());
        level.addParticle(random.nextBoolean() ? ParticleTypes.END_ROD : ParticleTypes.FLAME,
                x, y, z, look.x * 0.015D, 0.01D, look.z * 0.015D);
    }

    /** Sets the breath target on golden flame: vanilla fire plus a burst of embers and sparks. */
    @Override
    protected void igniteBreathTarget(LivingEntity living) {
        living.setSecondsOnFire(5);
        if (living.level instanceof ServerWorld) {
            ServerWorld world = (ServerWorld) living.level;
            double x = living.getX();
            double y = living.getY() + living.getBbHeight() * 0.5D;
            double z = living.getZ();
            double spreadXZ = living.getBbWidth() * 0.45D;
            double spreadY = living.getBbHeight() * 0.4D;
            world.sendParticles(ParticleTypes.FLAME, x, y, z, 12, spreadXZ, spreadY, spreadXZ, 0.03D);
            world.sendParticles(ParticleTypes.END_ROD, x, y, z, 8, spreadXZ, spreadY, spreadXZ, 0.03D);
            world.sendParticles(ParticleTypes.ENCHANTED_HIT, x, y, z, 8, spreadXZ, spreadY, spreadXZ, 0.05D);
        }
    }

    /** Golden-white radiance stream (flame, end rods and enchanted sparks) from the maw to the impact point. */
    @Override
    protected void spawnBreathParticles(Vector3d hitPos) {
        if (!(level instanceof ServerWorld)) {
            return;
        }
        ServerWorld server = (ServerWorld) level;
        Vector3d head = getMouthPosition();
        Vector3d delta = hitPos.subtract(head);
        double dist = delta.length();
        if (dist < 0.05D) {
            return;
        }
        Vector3d dir = delta.scale(1.0D / dist);
        int steps = MathHelper.clamp((int) Math.ceil(dist / 1.2D), 1, 48);
        for (int i = 1; i <= steps; i++) {
            double along = dist * i / steps;
            Vector3d p = head.add(dir.scale(along));
            double spread = 0.06D + 0.10D * (along / dist);
            server.sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 2, spread, spread, spread, 0.02D);
            if ((i & 1) == 0) {
                server.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0.15D, 0.15D, 0.15D, 0.005D);
            }
            if (i % 3 == 0) {
                server.sendParticles(ParticleTypes.ENCHANTED_HIT, p.x, p.y, p.z, 1, 0.2D, 0.2D, 0.2D, 0.01D);
            }
        }
        server.sendParticles(ParticleTypes.FLAME, hitPos.x, hitPos.y, hitPos.z, 14, 0.35D, 0.35D, 0.35D, 0.05D);
        server.sendParticles(ParticleTypes.END_ROD, hitPos.x, hitPos.y, hitPos.z, 10, 0.4D, 0.4D, 0.4D, 0.03D);
        server.sendParticles(ParticleTypes.ENCHANTED_HIT, hitPos.x, hitPos.y, hitPos.z, 10, 0.4D, 0.4D, 0.4D, 0.06D);
    }
}
