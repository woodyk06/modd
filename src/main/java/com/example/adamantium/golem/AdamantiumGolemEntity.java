package com.example.adamantium.golem;

import net.minecraft.entity.EntityType;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.World;

public class AdamantiumGolemEntity extends GolemEntity {
    public AdamantiumGolemEntity(EntityType<? extends AdamantiumGolemEntity> type, World world) {
        super(type, world);
        xpReward = 60;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 200D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 18D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ARMOR, 10D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected SoundEvent sound(int kind) {
        return GolemRegistry.GOLEM_SOUNDS.get(kind).get();
    }

    // ---- ranged attack: a slow crystal bolt, used only when the fists cannot reach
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
        playSound(GolemRegistry.THROW.get(), 1.0F, 1.0F);
        Vector3d from = position().add(0.0D, 3.0D, 0.0D);
        Vector3d aim = target.position().add(0.0D, target.getBbHeight() * 0.6D, 0.0D);
        bolt = from;
        boltMotion = aim.subtract(from).normalize().scale(0.85D);
        boltAge = 0;
        cooldown = 80;
    }

    private void moveBolt(ServerWorld world) {
        // wait for the arm to swing before the bolt leaves
        if (++boltAge < 8) return;
        bolt = bolt.add(boltMotion);
        world.sendParticles(new RedstoneParticleData(1.0F, 0.45F, 0.05F, 2.0F), bolt.x, bolt.y, bolt.z,
                8, 0.15, 0.15, 0.15, 0.0);
        world.sendParticles(ParticleTypes.CRIT, bolt.x, bolt.y, bolt.z, 3, 0.1, 0.1, 0.1, 0.02);
        AxisAlignedBB area = new AxisAlignedBB(bolt.x - 0.6, bolt.y - 0.6, bolt.z - 0.6,
                bolt.x + 0.6, bolt.y + 0.6, bolt.z + 0.6);
        for (LivingEntity hit : world.getEntitiesOfClass(LivingEntity.class, area,
                e -> e != this && !(e instanceof GolemEntity) && e.isAlive())) {
            hit.hurt(DamageSource.mobAttack(this), 7.0F);
            burst(world);
            return;
        }
        if (boltAge > 50 || world.getBlockState(new BlockPos(bolt)).getMaterial().isSolid()) burst(world);
    }

    private void burst(ServerWorld world) {
        world.sendParticles(new RedstoneParticleData(1.0F, 0.7F, 0.2F, 1.5F), bolt.x, bolt.y, bolt.z,
                30, 0.5, 0.5, 0.5, 0.0);
        bolt = null;
    }
}
