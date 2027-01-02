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
 * Poison dragon: a full clone of the dark dragon (taming, growth, riding, armor, inventory,
 * elder stage) with a toxic green model and venom breath instead of purple flames.
 */
public class PoisonDragonEntity extends InfectedDragonEntity {
    public PoisonDragonEntity(EntityType<? extends InfectedDragonEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected String elderNameKey() {
        return "entity.adamantium.poison_dragon_elder";
    }

    @Override
    public SoundEvent getRoarSound() {
        int set = soundSet();
        return set == 0 ? PoisonDragonRegistry.DRAGON_CHILD_ROAR.get()
                : (set == 1 ? PoisonDragonRegistry.DRAGON_TEEN_ROAR.get() : PoisonDragonRegistry.DRAGON_ADULT_ROAR.get());
    }

    @Override
    protected SoundEvent getAmbientSound() {
        int set = soundSet();
        return set == 0 ? PoisonDragonRegistry.DRAGON_CHILD_IDLE.get()
                : (set == 1 ? PoisonDragonRegistry.DRAGON_TEEN_IDLE.get() : PoisonDragonRegistry.DRAGON_ADULT_IDLE.get());
    }

    @Override
    protected SoundEvent getHurtSound(net.minecraft.util.DamageSource source) {
        int set = soundSet();
        return set == 0 ? PoisonDragonRegistry.DRAGON_CHILD_HURT.get()
                : (set == 1 ? PoisonDragonRegistry.DRAGON_TEEN_HURT.get() : PoisonDragonRegistry.DRAGON_ADULT_HURT.get());
    }

    @Override
    protected SoundEvent getDeathSound() {
        int set = soundSet();
        return set == 0 ? PoisonDragonRegistry.DRAGON_CHILD_DEATH.get()
                : (set == 1 ? PoisonDragonRegistry.DRAGON_TEEN_DEATH.get() : PoisonDragonRegistry.DRAGON_ADULT_DEATH.get());
    }

    @Override
    protected SoundEvent getBreathSound() {
        return PoisonDragonRegistry.DRAGON_BREATH.get();
    }

    /** Toxic green fumes and slime droplets oozing from the snout while idle. */
    @Override
    protected void spawnIdleWisp() {
        Vector3d look = getLookAngle();
        double x = getX() + look.x * (0.45D + getBbWidth());
        double y = getY() + getBbHeight() * 0.72D + look.y * 0.3D;
        double z = getZ() + look.z * (0.45D + getBbWidth());
        level.addParticle(random.nextBoolean() ? ParticleTypes.ITEM_SLIME : ParticleTypes.CLOUD,
                x, y, z, look.x * 0.015D, 0.01D, look.z * 0.015D);
    }

    /** Poisons the breath target with lingering venom, poison effect and a green particle burst. */
    @Override
    protected void igniteBreathTarget(LivingEntity living) {
        PoisonFire.ignite(living);
    }

    /** Toxic green stream (slime droplets, clouds and sparks) from the maw to the impact point. */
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
            server.sendParticles(ParticleTypes.CLOUD, p.x, p.y, p.z, 2, spread, spread, spread, 0.01D);
            if ((i & 1) == 0) {
                server.sendParticles(ParticleTypes.ITEM_SLIME, p.x, p.y, p.z, 1, 0.2D, 0.2D, 0.2D, 0.02D);
            }
            if (i % 3 == 0) {
                server.sendParticles(ParticleTypes.ENCHANT, p.x, p.y, p.z, 1, 0.15D, 0.15D, 0.15D, 0.005D);
            }
        }
        server.sendParticles(ParticleTypes.CLOUD, hitPos.x, hitPos.y, hitPos.z, 18, 0.35D, 0.35D, 0.35D, 0.03D);
        server.sendParticles(ParticleTypes.ITEM_SLIME, hitPos.x, hitPos.y, hitPos.z, 12, 0.4D, 0.4D, 0.4D, 0.05D);
        server.sendParticles(ParticleTypes.ENCHANT, hitPos.x, hitPos.y, hitPos.z, 6, 0.35D, 0.35D, 0.35D, 0.02D);
    }
}
