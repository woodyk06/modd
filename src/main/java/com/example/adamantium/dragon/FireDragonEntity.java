package com.example.adamantium.dragon;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

/**
 * Fire dragon: a full clone of the dark dragon (taming, growth, riding, armor, inventory,
 * elder stage) with a red fiery model and real fire breath instead of purple flames.
 */
public class FireDragonEntity extends InfectedDragonEntity {
    public FireDragonEntity(EntityType<? extends InfectedDragonEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected String elderNameKey() {
        return "entity.adamantium.fire_dragon_elder";
    }

    @Override
    public SoundEvent getRoarSound() {
        int set = soundSet();
        return set == 0 ? FireDragonRegistry.DRAGON_CHILD_ROAR.get()
                : (set == 1 ? FireDragonRegistry.DRAGON_TEEN_ROAR.get() : FireDragonRegistry.DRAGON_ADULT_ROAR.get());
    }

    @Override
    protected SoundEvent getAmbientSound() {
        int set = soundSet();
        return set == 0 ? FireDragonRegistry.DRAGON_CHILD_IDLE.get()
                : (set == 1 ? FireDragonRegistry.DRAGON_TEEN_IDLE.get() : FireDragonRegistry.DRAGON_ADULT_IDLE.get());
    }

    @Override
    protected SoundEvent getHurtSound(net.minecraft.util.DamageSource source) {
        int set = soundSet();
        return set == 0 ? FireDragonRegistry.DRAGON_CHILD_HURT.get()
                : (set == 1 ? FireDragonRegistry.DRAGON_TEEN_HURT.get() : FireDragonRegistry.DRAGON_ADULT_HURT.get());
    }

    @Override
    protected SoundEvent getDeathSound() {
        int set = soundSet();
        return set == 0 ? FireDragonRegistry.DRAGON_CHILD_DEATH.get()
                : (set == 1 ? FireDragonRegistry.DRAGON_TEEN_DEATH.get() : FireDragonRegistry.DRAGON_ADULT_DEATH.get());
    }

    @Override
    protected SoundEvent getBreathSound() {
        return FireDragonRegistry.DRAGON_BREATH.get();
    }

    /** Hot embers and smoke curling from the snout while idle. */
    @Override
    protected void spawnIdleWisp() {
        Vector3d look = getLookAngle();
        double x = getX() + look.x * (0.45D + getBbWidth());
        double y = getY() + getBbHeight() * 0.72D + look.y * 0.3D;
        double z = getZ() + look.z * (0.45D + getBbWidth());
        level.addParticle(random.nextBoolean() ? ParticleTypes.FLAME : ParticleTypes.SMOKE,
                x, y, z, look.x * 0.015D, 0.02D, look.z * 0.015D);
    }

    /** Sets the breath target on real fire and bursts orange flames around it. */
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
            world.sendParticles(ParticleTypes.FLAME, x, y, z, 14, spreadXZ, spreadY, spreadXZ, 0.03D);
            world.sendParticles(ParticleTypes.LAVA, x, y, z, 2, spreadXZ * 0.6D, spreadY * 0.6D, spreadXZ * 0.6D, 0.0D);
        }
    }

    /** Orange fire stream (flame, lava sparks and smoke) from the maw to the impact point. */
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
                server.sendParticles(ParticleTypes.LAVA, p.x, p.y, p.z, 1, 0.15D, 0.15D, 0.15D, 0.0D);
            }
            if (i % 3 == 0) {
                server.sendParticles(ParticleTypes.SMOKE, p.x, p.y, p.z, 1, 0.2D, 0.2D, 0.2D, 0.01D);
            }
        }
        server.sendParticles(ParticleTypes.FLAME, hitPos.x, hitPos.y, hitPos.z, 18, 0.35D, 0.35D, 0.35D, 0.05D);
        server.sendParticles(ParticleTypes.LAVA, hitPos.x, hitPos.y, hitPos.z, 4, 0.4D, 0.4D, 0.4D, 0.02D);
        server.sendParticles(ParticleTypes.SMOKE, hitPos.x, hitPos.y, hitPos.z, 6, 0.35D, 0.35D, 0.35D, 0.03D);
    }
}
