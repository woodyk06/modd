package com.example.adamantium;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

/** Shared AI for the four elemental shrine guardians. */
public class ElementalGuardianEntity extends MonsterEntity {
    private final int element;
    public ElementalGuardianEntity(EntityType<? extends ElementalGuardianEntity> type, World world, int element) {
        super(type, world); this.element = element; xpReward = 18;
    }
    public static AttributeModifierMap.MutableAttribute attributes(double hp, double damage) {
        return MonsterEntity.createMonsterAttributes().add(Attributes.MAX_HEALTH, hp)
            .add(Attributes.MOVEMENT_SPEED, 0.27D).add(Attributes.ATTACK_DAMAGE, damage)
            .add(Attributes.FOLLOW_RANGE, 28.0D).add(Attributes.KNOCKBACK_RESISTANCE, 0.35D);
    }
    @Override protected void registerGoals() {
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.05D, false));
        goalSelector.addGoal(7, new WaterAvoidingRandomWalkingGoal(this, 0.8D));
        goalSelector.addGoal(8, new LookAtGoal(this, PlayerEntity.class, 8.0F));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, true));
    }
    @Override public void aiStep() {
        super.aiStep();
        if (!level.isClientSide && tickCount % 30 == 0 && getTarget() != null) {
            if (element == 0) getTarget().setSecondsOnFire(2);
            else if (element == 1) getTarget().addEffect(new net.minecraft.potion.EffectInstance(net.minecraft.potion.Effects.MOVEMENT_SLOWDOWN, 80, 1));
            else if (element == 2 && random.nextFloat() < 0.25F) getTarget().hurt(net.minecraft.util.DamageSource.LIGHTNING_BOLT, 2.0F);
            else if (element == 3 && getHealth() < getMaxHealth()) heal(1.0F);
        }
    }
}
