package com.example.adamantium.creature;

import net.minecraft.block.BlockState;
import net.minecraft.entity.CreatureAttribute;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

/**
 * Neutral: like a spider in daylight, it only fights back. Once angered it now and then dives
 * into the ground, travels underneath the target and bursts out right beside him with a lunge.
 */
public class BeetleEntity extends MonsterEntity {
    private static final DataParameter<Byte> BURROWED =
            EntityDataManager.defineId(BeetleEntity.class, DataSerializers.BYTE);
    /** Ticks spent sinking into the ground. */
    private static final int DIG_TICKS = 20;
    /** Ticks spent hidden underground after the dig. */
    private static final int HIDE_TICKS = 34;
    private static final double SINK_PER_TICK = 0.11D;

    private int burrowTicks;
    private int burrowCooldown;

    public BeetleEntity(EntityType<? extends BeetleEntity> type, World world) {
        super(type, world);
        xpReward = 8;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 30D)
                .add(Attributes.MOVEMENT_SPEED, 0.24D)
                .add(Attributes.ATTACK_DAMAGE, 5D)
                .add(Attributes.ARMOR, 12D)
                .add(Attributes.FOLLOW_RANGE, 20.0D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new SwimGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15D, true));
        goalSelector.addGoal(6, new WaterAvoidingRandomWalkingGoal(this, 0.8D));
        goalSelector.addGoal(7, new LookAtGoal(this, PlayerEntity.class, 8.0F));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(BURROWED, (byte) 0);
    }

    private boolean isBurrowed() {
        return entityData.get(BURROWED) != 0;
    }

    /** While underground the goals stand still; the beetle moves itself. */
    @Override
    public boolean isEffectiveAi() {
        return super.isEffectiveAi() && !isBurrowed();
    }

    /** The earth it digs through is its element, not a wall: no suffocation damage while burrowed. */
    @Override
    public boolean isInWall() {
        return !isBurrowed() && super.isInWall();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level.isClientSide) return;
        if (burrowCooldown > 0) burrowCooldown--;
        if (isBurrowed()) {
            tickBurrow();
            return;
        }
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive() || !isOnGround() || burrowCooldown > 0) return;
        double dist = distanceToSqr(target);
        if (dist > 16.0D && dist < 196.0D) {
            burrowTicks = DIG_TICKS + HIDE_TICKS;
            entityData.set(BURROWED, (byte) 1);
            setDeltaMovement(Vector3d.ZERO);
            playSound(CreatureRegistry.BEETLE_SOUNDS.get(1).get(), 0.75F, 0.65F);
            dust(6);
        }
    }

    private void tickBurrow() {
        if (burrowTicks > HIDE_TICKS) {
            // sinking: slide straight down through the earth
            setDeltaMovement(Vector3d.ZERO);
            setPos(getX(), getY() - SINK_PER_TICK, getZ());
            burrowTicks--;
            return;
        }
        if (burrowTicks > 0) {
            setDeltaMovement(Vector3d.ZERO);
            burrowTicks--;
            return;
        }
        emerge();
    }

    private void emerge() {
        LivingEntity target = getTarget();
        Vector3d spot = findEmergeSpot(target);
        setPos(spot.x, spot.y, spot.z);
        entityData.set(BURROWED, (byte) 0);
        burrowCooldown = 150 + random.nextInt(50);
        playSound(CreatureRegistry.BEETLE_SOUNDS.get(1).get(), 0.85F, 1.15F);
        dust(12);
        if (target != null && target.isAlive()) {
            Vector3d aim = target.position().add(0.0D, target.getBbHeight() * 0.6D, 0.0D).subtract(position());
            if (aim.lengthSqr() > 1.0E-4D) {
                setDeltaMovement(aim.normalize().scale(0.52D).add(0.0D, 0.16D, 0.0D));
            }
        }
    }

    /** Prefers a free, solidly supported cell next to the target; falls back to the spot above us. */
    private Vector3d findEmergeSpot(LivingEntity target) {
        if (target != null) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            for (int i = 0; i < 10; i++) {
                double a = angle + i * (Math.PI * 2.0D / 10.0D);
                int x = MathHelper.floor(target.getX() + Math.cos(a) * 1.5D);
                int z = MathHelper.floor(target.getZ() + Math.sin(a) * 1.5D);
                int y = MathHelper.floor(target.getY() + 0.5D);
                for (int dy = 0; dy >= -2; dy--) {
                    BlockPos p = new BlockPos(x, y + dy, z);
                    if (isFreeSpot(p)) return new Vector3d(x + 0.5D, p.getY(), z + 0.5D);
                }
            }
        }
        BlockPos own = blockPosition();
        for (int dy = 0; dy <= 4; dy++) {
            BlockPos p = own.above(dy);
            if (isFreeSpot(p)) return new Vector3d(getX(), p.getY(), getZ());
        }
        return position();
    }

    private boolean isFreeSpot(BlockPos p) {
        return level.isEmptyBlock(p) && level.isEmptyBlock(p.above())
                && !level.isEmptyBlock(p.below());
    }

    private void dust(int count) {
        if (level instanceof ServerWorld) {
            ((ServerWorld) level).sendParticles(ParticleTypes.POOF, getX(), getY() + 0.15D, getZ(),
                    count, 0.35D, 0.1D, 0.35D, 0.02D);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putInt("BurrowTicks", burrowTicks);
        nbt.putInt("BurrowCooldown", burrowCooldown);
        nbt.putBoolean("Burrowed", isBurrowed());
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT nbt) {
        super.readAdditionalSaveData(nbt);
        burrowTicks = nbt.getInt("BurrowTicks");
        burrowCooldown = nbt.getInt("BurrowCooldown");
        entityData.set(BURROWED, (byte) (nbt.getBoolean("Burrowed") ? 1 : 0));
    }

    @Override
    public CreatureAttribute getMobType() {
        return CreatureAttribute.ARTHROPOD;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return CreatureRegistry.BEETLE_SOUNDS.get(0).get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(CreatureRegistry.BEETLE_SOUNDS.get(1).get(), 0.35F, 0.9F + random.nextFloat() * 0.2F);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return CreatureRegistry.BEETLE_SOUNDS.get(2).get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return CreatureRegistry.BEETLE_SOUNDS.get(3).get();
    }
}
