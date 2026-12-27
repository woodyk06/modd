package com.example.adamantium.golem;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

/**
 * The ancient golem of the keepers: the first and oldest guardian of the vault, bound to the chronicle
 * of its makers. Slower than the adamantium golem, but far stronger, and it hurls pale crystal bolts
 * when its fists cannot reach.
 */
public class AncientGolemEntity extends GolemEntity {
    public AncientGolemEntity(EntityType<? extends AncientGolemEntity> type, World world) {
        super(type, world);
        xpReward = 100;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 350D)
                .add(Attributes.MOVEMENT_SPEED, 0.22D)
                .add(Attributes.ATTACK_DAMAGE, 22D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ARMOR, 14D)
                .add(Attributes.FOLLOW_RANGE, 28.0D);
    }

    @Override
    protected SoundEvent sound(int kind) {
        return GolemRegistry.ANCIENT_SOUNDS.get(kind).get();
    }

    // ---- ranged attack: the crystal bolt pattern of the adamantium golem, in the pale colours of the old keepers
    private int cooldown = 60;
    private Vector3d bolt;
    private Vector3d boltMotion;
    private int boltAge;

    @Override
    public void aiStep() {
        super.aiStep();
        if (level.isClientSide || !isAlive()) return;
        ServerWorld world = (ServerWorld) level;
        if (bolt != null) moveBolt(world);
        LivingEntity target = getTarget();
        if (cooldown > 0) cooldown--;
        if (cooldown > 0 || bolt != null || target == null || !target.isAlive()) return;
        double distance = distanceToSqr(target);
        boolean outOfReach = distance > 20.0D || Math.abs(target.getY() - getY()) > 3.0D;
        if (!outOfReach || distance > 576.0D || !canSee(target)) return;
        throwTicks = 20;
        level.broadcastEntityEvent(this, (byte) 5);
        playSound(GolemRegistry.THROW.get(), 1.0F, 0.75F);
        Vector3d from = position().add(0.0D, 3.0D, 0.0D);
        Vector3d aim = target.position().add(0.0D, target.getBbHeight() * 0.6D, 0.0D);
        bolt = from;
        boltMotion = aim.subtract(from).normalize().scale(0.85D);
        boltAge = 0;
        cooldown = 70;
    }

    private void moveBolt(ServerWorld world) {
        // wait for the arm to swing before the bolt leaves
        if (++boltAge < 8) return;
        bolt = bolt.add(boltMotion);
        world.sendParticles(new RedstoneParticleData(0.45F, 0.95F, 1.0F, 2.0F), bolt.x, bolt.y, bolt.z,
                8, 0.15, 0.15, 0.15, 0.0);
        world.sendParticles(ParticleTypes.END_ROD, bolt.x, bolt.y, bolt.z, 2, 0.08, 0.08, 0.08, 0.01);
        AxisAlignedBB area = new AxisAlignedBB(bolt.x - 0.6, bolt.y - 0.6, bolt.z - 0.6,
                bolt.x + 0.6, bolt.y + 0.6, bolt.z + 0.6);
        for (LivingEntity hit : world.getEntitiesOfClass(LivingEntity.class, area,
                e -> e != this && !(e instanceof GolemEntity) && e.isAlive())) {
            hit.hurt(DamageSource.mobAttack(this), 9.0F);
            burst(world);
            return;
        }
        if (boltAge > 50 || world.getBlockState(new BlockPos(bolt)).getMaterial().isSolid()) burst(world);
    }

    private void burst(ServerWorld world) {
        world.sendParticles(new RedstoneParticleData(0.55F, 0.9F, 1.0F, 1.5F), bolt.x, bolt.y, bolt.z,
                30, 0.5, 0.5, 0.5, 0.0);
        bolt = null;
    }
}
