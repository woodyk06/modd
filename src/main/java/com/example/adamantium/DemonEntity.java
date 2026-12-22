package com.example.adamantium;

import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

public class DemonEntity extends MonsterEntity {
    public static final int EMERGE_TICKS = 60;
    private static final DataParameter<Integer> EMERGE =
            EntityDataManager.defineId(DemonEntity.class, DataSerializers.INT);

    public DemonEntity(EntityType<? extends DemonEntity> type, World world) {
        super(type, world);
        xpReward = 10;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, 7.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new SwimGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, false));
        goalSelector.addGoal(7, new WaterAvoidingRandomWalkingGoal(this, 1.0D));
        goalSelector.addGoal(8, new LookAtGoal(this, PlayerEntity.class, 8.0F));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(EMERGE, 0);
    }

    public int getEmerge() {
        return entityData.get(EMERGE);
    }

    @Nullable
    @Override
    public ILivingEntityData finalizeSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason,
                                           @Nullable ILivingEntityData data, @Nullable CompoundNBT nbt) {
        entityData.set(EMERGE, EMERGE_TICKS);
        return super.finalizeSpawn(world, difficulty, reason, data, nbt);
    }

    @Override
    public void tick() {
        super.tick();
        int emerge = getEmerge();
        if (level.isClientSide || emerge <= 0) return;
        ServerWorld world = (ServerWorld) level;
        if (emerge == EMERGE_TICKS) playSound(SoundEvents.ENDERMAN_STARE, 1.0F, 0.5F);
        BlockState ground = world.getBlockState(blockPosition().below());
        if (!ground.isAir()) {
            world.sendParticles(new BlockParticleData(ParticleTypes.BLOCK, ground),
                    getX(), getY() + 0.1, getZ(), 12, 0.4, 0.05, 0.4, 0.1);
        }
        world.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 0.2, getZ(), 3, 0.35, 0.1, 0.35, 0.01);
        world.sendParticles(ParticleTypes.PORTAL, getX(), getY() + 0.8, getZ(), 6, 0.3, 0.6, 0.3, 0.2);
        if (emerge % 8 == 0) playSound(SoundEvents.GRAVEL_BREAK, 1.0F, 0.6F);
        if (emerge == 1) {
            playSound(SoundEvents.WITHER_AMBIENT, 0.8F, 0.7F);
            world.sendParticles(ParticleTypes.SOUL, getX(), getY() + 1.0, getZ(), 30, 0.4, 0.8, 0.4, 0.05);
        }
        entityData.set(EMERGE, emerge - 1);
    }

    @Override
    protected boolean isImmobile() {
        return getEmerge() > 0 || super.isImmobile();
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return (getEmerge() > 0 && source != DamageSource.OUT_OF_WORLD) || super.isInvulnerableTo(source);
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putInt("Emerge", getEmerge());
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT nbt) {
        super.readAdditionalSaveData(nbt);
        entityData.set(EMERGE, nbt.getInt("Emerge"));
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENDERMAN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENDERMAN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENDERMAN_DEATH;
    }
}
