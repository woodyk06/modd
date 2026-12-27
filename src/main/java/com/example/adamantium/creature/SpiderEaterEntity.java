package com.example.adamantium.creature;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.CreatureAttribute;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.monster.SpiderEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

/**
 * A low stone predator that hunts players and spiders. It spits webs at a distant quarry to
 * pin it down and every bite carries a short creeping slowness.
 */
public class SpiderEaterEntity extends MonsterEntity {
    private static final int WEB_RANGE = 10;
    private int webCooldown;

    public SpiderEaterEntity(EntityType<? extends SpiderEaterEntity> type, World world) {
        super(type, world);
        xpReward = 20;
        webCooldown = 50 + random.nextInt(50);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 45D)
                .add(Attributes.MOVEMENT_SPEED, 0.31D)
                .add(Attributes.ATTACK_DAMAGE, 8D)
                .add(Attributes.ARMOR, 6D)
                .add(Attributes.FOLLOW_RANGE, 20.0D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new SwimGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15D, true));
        goalSelector.addGoal(6, new WaterAvoidingRandomWalkingGoal(this, 0.8D));
        goalSelector.addGoal(7, new LookAtGoal(this, PlayerEntity.class, 8.0F));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, true));
        targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, SpiderEntity.class, true));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level.isClientSide) return;
        if (webCooldown > 0) {
            webCooldown--;
            return;
        }
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive()) return;
        double dist = distanceToSqr(target);
        if (dist < 9.0D || dist > WEB_RANGE * WEB_RANGE) return;
        if (Math.abs(target.getY() - getY()) > 4.0D) return;
        webCooldown = 110 + random.nextInt(70);
        BlockPos feet = target.blockPosition();
        if (placeWeb(feet)) {
            playSound(SoundEvents.SNOWBALL_THROW, 0.8F, 0.55F);
            if (level instanceof ServerWorld) {
                ((ServerWorld) level).sendParticles(ParticleTypes.CRIT, feet.getX() + 0.5D, feet.getY() + 0.4D,
                        feet.getZ() + 0.5D, 10, 0.3D, 0.25D, 0.3D, 0.05D);
            }
        }
    }

    /** Spins a cobweb on the quarry's feet, or on the neighbouring block if they stand on a slab-like spot. */
    private boolean placeWeb(BlockPos feet) {
        if (canHoldWeb(feet)) {
            level.setBlockAndUpdate(feet, Blocks.COBWEB.defaultBlockState());
            return true;
        }
        int[][] sides = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int[] side : sides) {
            BlockPos p = feet.offset(side[0], 0, side[1]);
            if (canHoldWeb(p)) {
                level.setBlockAndUpdate(p, Blocks.COBWEB.defaultBlockState());
                return true;
            }
        }
        return false;
    }

    private boolean canHoldWeb(BlockPos pos) {
        return level.isEmptyBlock(pos) && !level.isEmptyBlock(pos.below())
                && level.getBlockState(pos).getFluidState().isEmpty();
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity) {
            ((LivingEntity) target).addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 70, 0));
        }
        return hit;
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putInt("WebCooldown", webCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT nbt) {
        super.readAdditionalSaveData(nbt);
        webCooldown = nbt.getInt("WebCooldown");
    }

    @Override
    public CreatureAttribute getMobType() {
        return CreatureAttribute.ARTHROPOD;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return CreatureRegistry.EATER_SOUNDS.get(0).get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(CreatureRegistry.EATER_SOUNDS.get(1).get(), 0.35F, 0.9F + random.nextFloat() * 0.2F);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return CreatureRegistry.EATER_SOUNDS.get(2).get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return CreatureRegistry.EATER_SOUNDS.get(3).get();
    }
}
