package com.example.adamantium.creature;

import net.minecraft.block.BlockState;
import net.minecraft.entity.CreatureAttribute;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Neutral: like a spider in daylight, it only fights back. */
public class BeetleEntity extends MonsterEntity {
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
