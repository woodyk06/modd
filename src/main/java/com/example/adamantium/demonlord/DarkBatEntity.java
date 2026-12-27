package com.example.adamantium.demonlord;

import com.example.adamantium.AdamantiumMod;
import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.FlyingEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.controller.MovementController;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

/**
 * Small aggressive flying bat summoned by the Demon Lord. It circles the arena
 * and swoops at the player, biting with a short cooldown.
 */
public class DarkBatEntity extends FlyingEntity {
    private int attackCooldown;
    private int wanderDelay = 30;

    public DarkBatEntity(EntityType<? extends DarkBatEntity> type, World world) {
        super(type, world);
        xpReward = 5;
        moveControl = new BatMoveControl(this);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MobEntity.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 14.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.35D)
                .add(Attributes.ATTACK_DAMAGE, 3.5D)
                .add(Attributes.FOLLOW_RANGE, 28.0D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(3, new WanderGoal());
        goalSelector.addGoal(7, new LookAtGoal(this, PlayerEntity.class, 10.0F));
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, true));
    }

    /** Other bats within 16 blocks that already hunt the same prey. */
    private int packSize(LivingEntity target) {
        if (target == null) return 0;
        int pack = 0;
        for (DarkBatEntity other : level.getEntitiesOfClass(DarkBatEntity.class, getBoundingBox().inflate(16.0D))) {
            if (other != this && other.isAlive() && other.getTarget() == target) pack++;
        }
        return pack;
    }

    /** Calls idle neighbours onto the same prey so the flock dives together. */
    private void alertPack(LivingEntity target) {
        if (target == null || !target.isAlive()) return;
        LivingEntity own = getTarget();
        if (own == null || !own.isAlive()) setTarget(target);
        for (DarkBatEntity other : level.getEntitiesOfClass(DarkBatEntity.class, getBoundingBox().inflate(16.0D))) {
            if (other == this || !other.isAlive()) continue;
            LivingEntity current = other.getTarget();
            if (current == null || !current.isAlive()) {
                other.setTarget(target);
                other.wanderDelay = 0;
            }
        }
    }

    /** Chases the current target; also handles random wandering set by the goal. */
    private static class BatMoveControl extends MovementController {
        private final DarkBatEntity bat;

        BatMoveControl(DarkBatEntity bat) {
            super(bat);
            this.bat = bat;
        }

        @Override
        public void tick() {
            LivingEntity target = bat.getTarget();
            double tx;
            double ty;
            double tz;
            double speed;
            if (target != null && target.isAlive()) {
                tx = target.getX();
                ty = target.getY() + target.getBbHeight() * 0.55D + 0.35D;
                tz = target.getZ();
                speed = 1.0D + 0.14D * Math.min(3, bat.packSize(target));
                operation = Action.MOVE_TO;
            } else if (operation == Action.MOVE_TO) {
                tx = wantedX;
                ty = wantedY;
                tz = wantedZ;
                speed = speedModifier;
            } else {
                return;
            }
            double dx = tx - bat.getX();
            double dy = ty - bat.getY();
            double dz = tz - bat.getZ();
            double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (dist < 0.7D) {
                if (target == null) {
                    operation = Action.WAIT;
                    bat.setDeltaMovement(bat.getDeltaMovement().scale(0.55D));
                }
                return;
            }
            double accel = speed * 0.032D;
            Vector3d next = bat.getDeltaMovement().add(
                    (dx / dist) * accel, (dy / dist) * accel, (dz / dist) * accel);
            // a deliberately modest top speed: the bat must stay hittable in melee
            double max = 0.27D + 0.02D * Math.min(3, bat.packSize(target));
            if (next.lengthSqr() > max * max) {
                next = next.normalize().scale(max);
            }
            bat.setDeltaMovement(next);

            double flat = Math.sqrt(dx * dx + dz * dz);
            float yaw = (float) (MathHelper.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
            bat.yRot = rotlerp(bat.yRot, yaw, 14.0F);
            bat.yBodyRot = bat.yRot;
            bat.yHeadRot = bat.yRot;
            float pitch = (float) (-(MathHelper.atan2(dy, flat) * (180.0D / Math.PI)));
            bat.xRot = rotlerp(bat.xRot, pitch, 10.0F);
        }
    }

    /** Picks a random spot in the air nearby and lets the move control fly there. */
    private class WanderGoal extends Goal {
        WanderGoal() {
            setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return getTarget() == null && !getMoveControl().hasWanted() && wanderDelay <= 0;
        }

        @Override
        public boolean canContinueToUse() {
            return getTarget() == null && getMoveControl().hasWanted();
        }

        @Override
        public void start() {
            double x = getX() + (random.nextDouble() - 0.5D) * 14.0D;
            double z = getZ() + (random.nextDouble() - 0.5D) * 14.0D;
            double y = getY() + (random.nextDouble() - 0.4D) * 6.0D;
            if (level instanceof ServerWorld) {
                int ground = level.getHeight(net.minecraft.world.gen.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                        MathHelper.floor(x), MathHelper.floor(z));
                y = MathHelper.clamp(y, ground + 1.5D, ground + 10.0D);
            }
            getMoveControl().setWantedPosition(x, y, z, 0.8D);
            wanderDelay = 50 + random.nextInt(60);
        }

        @Override
        public void stop() {
            getMoveControl().setWantedPosition(getX(), getY(), getZ(), 1.0D);
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (wanderDelay > 0) wanderDelay--;
        if (level.isClientSide) return;
        if (attackCooldown > 0) attackCooldown--;

        // the whole flock turns on whoever hurts one of its members
        LivingEntity attacker = getLastHurtByMob();
        if (attacker != null && attacker.isAlive()) {
            LivingEntity own = getTarget();
            if (own == null || !own.isAlive()) alertPack(attacker);
        }

        LivingEntity target = getTarget();
        if (target == null || !target.isAlive()) return;
        if (tickCount % 20 == 0 && distanceToSqr(target) < 256.0D) alertPack(target);
        int pack = packSize(target);
        double reach = 2.1D + target.getBbWidth() * 0.5D;
        if (distanceToSqr(target) <= reach * reach && Math.abs(getY() - target.getY()) < 2.2D
                && attackCooldown <= 0) {
            // the more bats dive at the same prey, the faster each of them recovers
            attackCooldown = 22 - Math.min(10, pack * 2);
            swing(Hand.MAIN_HAND);
            if (doHurtTarget(target)) {
                playSound(DemonLordRegistry.BAT_SOUNDS.get(0).get(), 0.9F, 1.45F);
            }
        }
        // a small bite lunge every so often so bats visibly dart at the player
        if (attackCooldown == 12 && distanceToSqr(target) < 36.0D) {
            Vector3d lunge = target.position().add(0.0D, target.getBbHeight() * 0.55D, 0.0D)
                    .subtract(position()).normalize().scale(0.25D);
            setDeltaMovement(lunge);
            playSound(SoundEvents.BAT_TAKEOFF, 0.7F, 1.3F);
        }
    }

    /** A generous click box around the small flying body so melee swings and arrows land reliably. */
    @Override
    public float getPickRadius() {
        return 0.35F;
    }

    @Override
    public boolean doHurtTarget(net.minecraft.entity.Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit) {
            target.setDeltaMovement(target.getDeltaMovement().add(0.0D, 0.18D, 0.0D));
        }
        return hit;
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putInt("AttackCooldown", attackCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT nbt) {
        super.readAdditionalSaveData(nbt);
        attackCooldown = nbt.getInt("AttackCooldown");
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return DemonLordRegistry.BAT_SOUNDS.get(0).get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return DemonLordRegistry.BAT_SOUNDS.get(1).get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return DemonLordRegistry.BAT_SOUNDS.get(2).get();
    }

    @Override
    protected float getSoundVolume() {
        return 0.55F;
    }

    @Override
    public float getVoicePitch() {
        return 1.25F + random.nextFloat() * 0.25F;
    }

    @Override
    protected ResourceLocation getDefaultLootTable() {
        return new ResourceLocation(AdamantiumMod.MOD_ID, "entities/dark_bat");
    }

    @Nullable
    @Override
    public net.minecraft.entity.ILivingEntityData finalizeSpawn(net.minecraft.world.IServerWorld world,
            net.minecraft.world.DifficultyInstance difficulty, net.minecraft.entity.SpawnReason reason,
            @Nullable net.minecraft.entity.ILivingEntityData data, @Nullable CompoundNBT nbt) {
        setPersistenceRequired();
        return super.finalizeSpawn(world, difficulty, reason, data, nbt);
    }
}
