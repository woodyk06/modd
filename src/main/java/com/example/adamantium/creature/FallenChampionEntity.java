package com.example.adamantium.creature;

import com.example.adamantium.AdamantiumMod;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.monster.AbstractSkeletonEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

/**
 * The fallen champion of the warriors: an armoured skeleton that guards the chronicle of the ruins.
 * He does not burn in daylight and fights with sword and shield of iron until he crumbles.
 *
 * His duel has three beats:
 * a raised shield that turns aside blows from the front, a telegraphed shield dash across the arena,
 * and a three-hit sword combination finished by a heavy blow that slows the victim.
 */
public class FallenChampionEntity extends AbstractSkeletonEntity {
    public static final int ACTION_NONE = 0;
    public static final int ACTION_GUARD = 1;
    public static final int ACTION_DASH_WINDUP = 2;
    public static final int ACTION_DASH = 3;
    public static final int ACTION_COMBO = 4;

    private static final DataParameter<Integer> ACTION =
            EntityDataManager.defineId(FallenChampionEntity.class, DataSerializers.INT);

    private static final int GUARD_TIME = 46;
    private static final int DASH_WINDUP_TIME = 16;
    private static final int DASH_TIME = 14;
    private static final int COMBO_TIME = 24;
    private static final double DASH_SPEED = 0.95D;

    private int guardTicks;
    private int guardCooldown = 30;
    private int dashWindup;
    private int dashTicks;
    private int dashCooldown = 30;
    private int comboTicks;
    private int comboStage;
    private int comboCooldown = 10;

    private Vector3d dashDir;
    private final Set<UUID> dashHits = new HashSet<>();

    public FallenChampionEntity(EntityType<? extends FallenChampionEntity> type, World world) {
        super(type, world);
        xpReward = 40;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 160D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, 9D)
                .add(Attributes.ARMOR, 8D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.4D)
                .add(Attributes.FOLLOW_RANGE, 28.0D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new SwimGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2D, true));
        goalSelector.addGoal(6, new WaterAvoidingRandomWalkingGoal(this, 0.7D));
        goalSelector.addGoal(7, new LookAtGoal(this, PlayerEntity.class, 10.0F));
        goalSelector.addGoal(8, new LookRandomlyGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, true));
    }

    /** The champion never switches to the vanilla bow goal: his own goals above are final. */
    @Override
    public void reassessWeaponGoal() {
    }

    /** Unlike ordinary skeletons the champion is not harmed by sunlight: the ruins stand under the open sky. */
    @Override
    protected boolean isSunBurnTick() {
        return false;
    }

    @Override
    protected void populateDefaultEquipmentSlots(DifficultyInstance difficulty) {
        setItemSlot(EquipmentSlotType.MAINHAND, new ItemStack(CreatureRegistry.CHAMPION_SWORD.get()));
        setItemSlot(EquipmentSlotType.OFFHAND, new ItemStack(Items.SHIELD));
        setItemSlot(EquipmentSlotType.HEAD, new ItemStack(Items.IRON_HELMET));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(ACTION, ACTION_NONE);
    }

    /** 0 = idle, 1 = shield guard, 2 = dash windup, 3 = dash, 4 = sword combination. */
    public int getAction() {
        return entityData.get(ACTION);
    }

    // ------------------------------------------------------------------ duel logic

    @Override
    public void aiStep() {
        int startAction = getAction();
        // guarding, winding up and the combination are rooted in place: the melee goal keeps walking otherwise
        boolean holdGround = !level.isClientSide
                && (startAction == ACTION_GUARD || startAction == ACTION_DASH_WINDUP || startAction == ACTION_COMBO);
        double holdX = getX();
        double holdZ = getZ();
        if (!level.isClientSide && startAction == ACTION_DASH && dashDir != null) {
            // set before super.aiStep so travel() uses the dash velocity in this very tick
            setDeltaMovement(dashDir.x * DASH_SPEED, getDeltaMovement().y, dashDir.z * DASH_SPEED);
        }
        super.aiStep();
        if (holdGround) {
            setPos(holdX, getY(), holdZ);
            Vector3d velocity = getDeltaMovement();
            setDeltaMovement(0.0D, velocity.y, 0.0D);
        }
        if (level.isClientSide || !isAlive()) return;
        ServerWorld world = (ServerWorld) level;

        int action = getAction();
        if (action == ACTION_GUARD) {
            tickGuard(world);
        } else if (action == ACTION_DASH_WINDUP) {
            tickDashWindup(world);
        } else if (action == ACTION_DASH) {
            tickDash(world);
        } else if (action == ACTION_COMBO) {
            tickCombo(world);
        }

        if (guardCooldown > 0) guardCooldown--;
        if (dashCooldown > 0) dashCooldown--;
        if (comboCooldown > 0) comboCooldown--;

        if (getAction() != ACTION_NONE) return;
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive()) return;
        double distanceSq = distanceToSqr(target);
        if (distanceSq > 576.0D || !canSee(target)) return;

        if (comboCooldown <= 0 && distanceSq <= 20.25D) {
            beginCombo(target);
        } else if (guardCooldown <= 0 && distanceSq <= 64.0D && distanceSq > 20.25D) {
            beginGuard(target);
        } else if (dashCooldown <= 0 && distanceSq >= 16.0D && distanceSq <= 256.0D) {
            beginDashWindup(world, target);
        }
    }

    /** A raised shield: the offhand shield blocks everything from a frontal arc for a little under three seconds. */
    private void beginGuard(LivingEntity target) {
        entityData.set(ACTION, ACTION_GUARD);
        guardTicks = GUARD_TIME;
        lockMovement(true);
        face(target.position().subtract(position()));
        if (getItemBySlot(EquipmentSlotType.OFFHAND).getItem() == Items.SHIELD && !isUsingItem()) {
            startUsingItem(Hand.OFF_HAND);
        }
        playSound(SoundEvents.SHIELD_BLOCK, 1.0F, 0.65F);
        level.broadcastEntityEvent(this, (byte) 30); // vanilla shield-block arm pose for tracking clients
    }

    private void tickGuard(ServerWorld world) {
        guardTicks--;
        LivingEntity target = getTarget();
        if (target != null && target.isAlive()) {
            // turn slowly to keep the player in the guarded arc, but never faster than a walking fighter can circle him
            face(target.position().subtract(position()));
        }
        Vector3d look = getLookAngle();
        double sx = getX() + look.x * 1.1D;
        double sz = getZ() + look.z * 1.1D;
        world.sendParticles(ParticleTypes.ENCHANT, sx, getY() + 1.25D, sz, 2, 0.35D, 0.35D, 0.35D, 0.0D);
        if (guardTicks <= 0 || !isUsingItem()) {
            boolean broken = !isUsingItem();
            endAction();
            guardCooldown = broken ? 120 : 90;
        }
    }

    /** Telegraphed charge: the direction is locked when the champion crouches behind the shield. */
    private void beginDashWindup(ServerWorld world, LivingEntity target) {
        Vector3d toTarget = target.position().subtract(position());
        Vector3d flat = new Vector3d(toTarget.x, 0.0D, toTarget.z);
        if (flat.lengthSqr() < 0.01D) return;
        dashDir = flat.normalize();
        entityData.set(ACTION, ACTION_DASH_WINDUP);
        dashWindup = DASH_WINDUP_TIME;
        lockMovement(true);
        face(dashDir);
        getNavigation().stop();
        playSound(SoundEvents.SHIELD_BLOCK, 0.9F, 0.55F);
        world.sendParticles(ParticleTypes.SMOKE, getX() + dashDir.x * 0.9D, getY() + 0.25D, getZ() + dashDir.z * 0.9D,
                8, 0.35D, 0.15D, 0.35D, 0.02D);
    }

    private void tickDashWindup(ServerWorld world) {
        dashWindup--;
        // sparks gathering at the champion's feet: the longer the windup, the denser the ring
        double progress = 1.0D - dashWindup / (double) DASH_WINDUP_TIME;
        double radius = 1.4D * (1.0D - progress * 0.6D);
        for (int i = 0; i < 8; i++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            world.sendParticles(ParticleTypes.CRIT,
                    getX() + Math.cos(angle) * radius, getY() + 0.2D + random.nextDouble() * 0.8D,
                    getZ() + Math.sin(angle) * radius, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        if (dashWindup % 5 == 0) playSound(SoundEvents.SHIELD_BLOCK, 0.6F, (float) (0.5D + progress * 0.4D));
        if (dashWindup > 0) return;

        entityData.set(ACTION, ACTION_DASH);
        dashTicks = DASH_TIME;
        dashHits.clear();
        setDeltaMovement(dashDir.x * DASH_SPEED, getDeltaMovement().y, dashDir.z * DASH_SPEED);
        swing(Hand.MAIN_HAND);
        playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 0.55F);
        playSound(CreatureRegistry.CHAMPION_SOUNDS.get(0).get(), 1.0F, 0.7F);
    }

    private void tickDash(ServerWorld world) {
        // impact check: the first player touched by the shield takes the blow once per dash
        float damage = (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.25F;
        for (PlayerEntity hit : world.getEntitiesOfClass(PlayerEntity.class, getBoundingBox().inflate(0.7D, 0.35D, 0.7D),
                e -> e.isAlive() && !dashHits.contains(e.getUUID()))) {
            dashHits.add(hit.getUUID());
            if (hit.hurt(DamageSource.mobAttack(this), damage)) {
                hit.setDeltaMovement(hit.getDeltaMovement().add(dashDir.x * 0.85D, 0.38D, dashDir.z * 0.85D));
                hit.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 40, 0));
            }
            world.sendParticles(ParticleTypes.CRIT, hit.getX(), hit.getY() + 1.0D, hit.getZ(),
                    18, 0.4D, 0.5D, 0.4D, 0.2D);
            playSound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.1F, 0.7F);
        }
        world.sendParticles(ParticleTypes.SMOKE, getX(), getY() + 0.2D, getZ(), 3, 0.25D, 0.1D, 0.25D, 0.01D);

        dashTicks--;
        // stop on a wall, on the arena edge, or when the charge runs out
        Vector3d ahead = position().add(dashDir.scale(0.7D));
        BlockPos feet = new BlockPos(ahead.x, getY() + 0.1D, ahead.z);
        BlockPos chest = new BlockPos(ahead.x, getY() + 1.2D, ahead.z);
        boolean blocked = world.getBlockState(feet).getMaterial().isSolid()
                || world.getBlockState(chest).getMaterial().isSolid();
        if (dashTicks <= 0 || blocked || horizontalCollision) {
            boolean hitWall = blocked || horizontalCollision;
            endAction();
            dashCooldown = hitWall ? 110 : 80;
            if (hitWall) {
                playSound(SoundEvents.SHIELD_BLOCK, 1.2F, 0.45F);
                world.sendParticles(ParticleTypes.CRIT, ahead.x, getY() + 0.9D, ahead.z, 14, 0.25D, 0.4D, 0.25D, 0.15D);
            }
        }
    }

    /** Three sword strokes: two quick cuts and a heavy overhead blow that slows and knocks back. */
    private void beginCombo(LivingEntity target) {
        entityData.set(ACTION, ACTION_COMBO);
        comboTicks = COMBO_TIME;
        comboStage = 0;
        lockMovement(true);
        face(target.position().subtract(position()));
        getNavigation().stop();
        playSound(CreatureRegistry.CHAMPION_SOUNDS.get(0).get(), 0.9F, 0.85F);
    }

    private void tickCombo(ServerWorld world) {
        comboTicks--;
        if (comboTicks == 20 || comboTicks == 12 || comboTicks == 4) {
            comboHit(world, comboStage++);
        }
        if (comboTicks <= 0) {
            endAction();
            comboCooldown = 55;
        }
    }

    private void comboHit(ServerWorld world, int stage) {
        LivingEntity target = getTarget();
        face(target != null ? target.position().subtract(position()) : getLookAngle());
        swing(Hand.MAIN_HAND);
        if (target == null || !target.isAlive() || distanceToSqr(target) > 30.25D || !canSee(target)) {
            playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.7F, 0.8F + stage * 0.12F);
            return;
        }
        float factor = stage == 2 ? 1.65F : 1.0F;
        float damage = (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * factor;
        boolean hit = target.hurt(DamageSource.mobAttack(this), damage);
        Vector3d push = target.position().subtract(position());
        push = new Vector3d(push.x, 0.0D, push.z);
        if (push.lengthSqr() > 0.001D) push = push.normalize();
        if (hit) {
            if (stage == 2) {
                target.setDeltaMovement(target.getDeltaMovement().add(push.x * 0.85D, 0.42D, push.z * 0.85D));
                target.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 60, 0));
                world.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY() + 1.0D, target.getZ(),
                        22, 0.45D, 0.55D, 0.45D, 0.22D);
                playSound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.1F, 0.72F);
                playSound(SoundEvents.PLAYER_ATTACK_STRONG, 1.0F, 0.55F);
            } else {
                target.setDeltaMovement(target.getDeltaMovement().add(0.0D, 0.16D, 0.0D));
                world.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY() + 1.0D, target.getZ(),
                        1, 0.0D, 0.0D, 0.0D, 0.0D);
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.65F + stage * 0.12F);
            }
        } else {
            playSound(SoundEvents.SHIELD_BLOCK, 0.9F, 0.8F);
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        // while guarding, charging or performing the scripted combination the ordinary melee goal must not strike
        if (getAction() != ACTION_NONE) return false;
        return super.doHurtTarget(target);
    }

    private void face(Vector3d direction) {
        if (direction.lengthSqr() < 1.0E-4D) return;
        float yaw = (float) (MathHelper.atan2(-direction.x, direction.z) * 180.0D / Math.PI);
        yRot = yaw;
        yRotO = yaw;
        yHeadRot = yaw;
        yBodyRot = yaw;
    }

    private void lockMovement(boolean locked) {
        getNavigation().stop();
        getNavigation().setSpeedModifier(locked ? 0.0D : 1.0D);
    }

    private void endAction() {
        if (getAction() == ACTION_GUARD && isUsingItem()) {
            stopUsingItem();
        }
        entityData.set(ACTION, ACTION_NONE);
        lockMovement(false);
    }

    // ------------------------------------------------------------------ saved data

    @Override
    public void addAdditionalSaveData(CompoundNBT nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putInt("DuelGuardTicks", guardTicks);
        nbt.putInt("DuelGuardCooldown", guardCooldown);
        nbt.putInt("DuelDashWindup", dashWindup);
        nbt.putInt("DuelDashTicks", dashTicks);
        nbt.putInt("DuelDashCooldown", dashCooldown);
        nbt.putInt("DuelComboTicks", comboTicks);
        nbt.putInt("DuelComboStage", comboStage);
        nbt.putInt("DuelComboCooldown", comboCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT nbt) {
        super.readAdditionalSaveData(nbt);
        guardTicks = nbt.getInt("DuelGuardTicks");
        guardCooldown = nbt.getInt("DuelGuardCooldown");
        dashWindup = nbt.getInt("DuelDashWindup");
        dashTicks = nbt.getInt("DuelDashTicks");
        dashCooldown = nbt.getInt("DuelDashCooldown");
        comboTicks = nbt.getInt("DuelComboTicks");
        comboStage = nbt.getInt("DuelComboStage");
        comboCooldown = nbt.getInt("DuelComboCooldown");
        // an interrupted special move is simply dropped; the champion is never saved mid-dash
        entityData.set(ACTION, ACTION_NONE);
        dashDir = null;
        dashHits.clear();
        lockMovement(false);
    }

    // ------------------------------------------------------------------ sounds and loot

    @Override
    protected SoundEvent getStepSound() {
        return CreatureRegistry.CHAMPION_SOUNDS.get(1).get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(getStepSound(), 0.45F, 0.85F + random.nextFloat() * 0.2F);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return CreatureRegistry.CHAMPION_SOUNDS.get(0).get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return CreatureRegistry.CHAMPION_SOUNDS.get(2).get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return CreatureRegistry.CHAMPION_SOUNDS.get(3).get();
    }

    @Override
    protected ResourceLocation getDefaultLootTable() {
        return new ResourceLocation(AdamantiumMod.MOD_ID, "entities/fallen_champion");
    }
}
