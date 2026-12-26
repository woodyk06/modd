package com.example.adamantium.golem;

import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** Common behaviour of the big golem and the small cave guardians. */
public abstract class GolemEntity extends MonsterEntity {
    private int attackTicks;
    protected int throwTicks;

    protected GolemEntity(EntityType<? extends GolemEntity> type, World world) {
        super(type, world);
        maxUpStep = 1.0F;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new SwimGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true));
        goalSelector.addGoal(6, new WaterAvoidingRandomWalkingGoal(this, 0.6D));
        goalSelector.addGoal(7, new LookAtGoal(this, PlayerEntity.class, 10.0F));
        goalSelector.addGoal(8, new LookRandomlyGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, true));
    }

    public int getThrowTicks() {
        return throwTicks;
    }

    protected abstract SoundEvent sound(int kind);

    public int getAttackTicks() {
        return attackTicks;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (attackTicks > 0) attackTicks--;
        if (throwTicks > 0) throwTicks--;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        attackTicks = 14;
        level.broadcastEntityEvent(this, (byte) 4);
        playSound(sound(4), 1.0F, 1.0F);
        boolean hit = super.doHurtTarget(target);
        if (hit) target.setDeltaMovement(target.getDeltaMovement().add(0.0D, 0.4D, 0.0D));
        return hit;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void handleEntityEvent(byte id) {
        if (id == 4) attackTicks = 14;
        else if (id == 5) throwTicks = 20;
        else super.handleEntityEvent(id);
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(sound(1), 0.6F, 0.9F + random.nextFloat() * 0.2F);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return sound(0);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return sound(2);
    }

    @Override
    protected SoundEvent getDeathSound() {
        return sound(3);
    }

    @Override
    protected boolean shouldDespawnInPeaceful() {
        return false;
    }
}
