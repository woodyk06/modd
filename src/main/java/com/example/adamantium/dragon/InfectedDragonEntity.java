package com.example.adamantium.dragon;

import com.example.adamantium.AdamantiumMod;
import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.entity.AgeableEntity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.SitGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Food;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

/**
 * Small dark dragon hatchling. It is the first growth stage of a planned multi-stage dragon:
 * the stage is already stored and synced, while only the hatchling is produced for now.
 * Meat and fish tame it; a tamed dragon follows its owner, can be told to sit and is healed by feeding.
 */
public class InfectedDragonEntity extends TameableEntity {
    public static final int MAX_STAGE = 3;
    /** Visual/hitbox scale for each growth stage (stage 0 is the small dragon). */
    private static final float[] STAGE_SCALE = {0.55F, 0.80F, 1.05F, 1.30F};

    private static final DataParameter<Integer> DATA_STAGE =
            EntityDataManager.defineId(InfectedDragonEntity.class, DataSerializers.INT);
    /** Synced flight state: client-side onGround is unreliable for non-player mobs. */
    private static final DataParameter<Boolean> DATA_FLYING =
            EntityDataManager.defineId(InfectedDragonEntity.class, DataSerializers.BOOLEAN);

    private static final Ingredient TEMPTATION_ITEMS = Ingredient.of(
            Items.BEEF, Items.COOKED_BEEF, Items.PORKCHOP, Items.COOKED_PORKCHOP,
            Items.CHICKEN, Items.COOKED_CHICKEN, Items.MUTTON, Items.COOKED_MUTTON,
            Items.RABBIT, Items.COOKED_RABBIT, Items.ROTTEN_FLESH,
            Items.COD, Items.COOKED_COD, Items.SALMON, Items.COOKED_SALMON,
            Items.TROPICAL_FISH, Items.PUFFERFISH);

    private int stage;
    /** Ice and Fire animation progresses/cycles (client-side, mirrored by InfectedDragonModel). */
    public float sitProgress;
    public float prevSitProgress;
    public float flyProgress;
    public float prevFlyProgress;
    public int walkCycle;
    public int flightCycle;

    public InfectedDragonEntity(EntityType<? extends InfectedDragonEntity> type, World world) {
        super(type, world);
        this.xpReward = 10;
        setPersistenceRequired();
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MobEntityAttributes.create()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.FOLLOW_RANGE, 28.0D);
    }

    /** Small helper so the attribute list is built in one obvious place. */
    private static final class MobEntityAttributes {
        private static AttributeModifierMap.MutableAttribute create() {
            return net.minecraft.entity.MobEntity.createMobAttributes();
        }
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(DATA_STAGE, 0);
        entityData.define(DATA_FLYING, false);
    }

    public boolean isFlying() {
        return entityData.get(DATA_FLYING);
    }

    @Override
    public void onSyncedDataUpdated(DataParameter<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_STAGE.equals(key)) {
            stage = entityData.get(DATA_STAGE);
            refreshDimensions();
        }
    }

    public int getStage() {
        return stage;
    }

    public void setStage(int stage) {
        int clamped = Math.max(0, Math.min(MAX_STAGE, stage));
        this.stage = clamped;
        entityData.set(DATA_STAGE, clamped);
        refreshDimensions();
    }

    public static float scaleForStage(int stage) {
        return STAGE_SCALE[Math.max(0, Math.min(MAX_STAGE, stage))];
    }

    @Override
    public EntitySize getDimensions(Pose pose) {
        float scale = scaleForStage(stage) / STAGE_SCALE[0];
        return EntitySize.scalable(0.8F * scale, 0.85F * scale);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new SwimGoal(this));
        goalSelector.addGoal(1, new SitGoal(this));
        goalSelector.addGoal(2, new TemptGoal(this, 1.0D, TEMPTATION_ITEMS, false));
        goalSelector.addGoal(4, new FollowOwnerGoal(this, 1.0D, 5.0F, 2.0F, false));
        goalSelector.addGoal(5, new WaterAvoidingRandomWalkingGoal(this, 0.85D));
        goalSelector.addGoal(6, new LookAtGoal(this, PlayerEntity.class, 8.0F));
        goalSelector.addGoal(7, new LookRandomlyGoal(this));
    }

    /** All vanilla meats and fish, including cooked and rotten variants, are dragon food. */
    @Override
    public boolean isFood(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.getItem().is(ItemTags.FISHES)) {
            return true;
        }
        Food food = stack.getItem().getFoodProperties();
        return food != null && food.isMeat();
    }

    @Override
    public ActionResultType mobInteract(PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (isFood(stack)) {
            if (!level.isClientSide) {
                if (!isTame()) {
                    consume(player, stack);
                    tame(player);
                    setPersistenceRequired();
                    spawnTamingParticles(true);
                    level.broadcastEntityEvent(this, (byte) 7);
                    playSound(getRoarSound(), 0.4F, 0.95F + random.nextFloat() * 0.1F);
                } else if (isOwnedBy(player)) {
                    if (getHealth() < getMaxHealth()) {
                        consume(player, stack);
                        heal(5.0F);
                        spawnTamingParticles(true);
                        playSound(SoundEvents.GENERIC_EAT, 0.8F, 1.35F + random.nextFloat() * 0.1F);
                    } else if (player.isShiftKeyDown()) {
                        setOrderedToSit(!isOrderedToSit());
                    }
                }
            }
            return ActionResultType.sidedSuccess(level.isClientSide);
        }
        if (isTame() && isOwnedBy(player) && player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                setOrderedToSit(!isOrderedToSit());
            }
            return ActionResultType.sidedSuccess(level.isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    private static void consume(PlayerEntity player, ItemStack stack) {
        if (!player.abilities.instabuild) {
            stack.shrink(1);
        }
    }

    @Override
    public boolean canBreed() {
        return false;
    }

    @Nullable
    @Override
    public AgeableEntity getBreedOffspring(ServerWorld world, AgeableEntity other) {
        return null;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    protected boolean isMovementNoisy() {
        return false;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level.isClientSide) {
            boolean flying = !isOnGround() && !isPassenger();
            if (entityData.get(DATA_FLYING) != flying) {
                entityData.set(DATA_FLYING, flying);
            }
        }
        if (level.isClientSide) {
            prevSitProgress = sitProgress;
            prevFlyProgress = flyProgress;
            if (isFlying()) {
                if (flyProgress < 20.0F) {
                    flyProgress += 0.5F;
                }
            } else if (flyProgress > 0.0F) {
                flyProgress -= 2.0F;
            }
            boolean sitting = isOrderedToSit() && !isSleeping();
            if (sitting) {
                if (sitProgress < 20.0F) {
                    sitProgress += 0.5F;
                }
            } else if (sitProgress > 0.0F) {
                sitProgress -= 0.5F;
            }
            walkCycle += 1;
            if (walkCycle >= 39) {
                walkCycle = 0;
            }
            flightCycle += 2;
            if (flightCycle >= 58) {
                flightCycle = 0;
            }
            // A tiny wisp of violet breath curling from the snout while the dragon is awake.
            if (tickCount % 12 == 0 && !isInSittingPose() && random.nextFloat() < 0.35F) {
                Vector3d look = getLookAngle();
                double x = getX() + look.x * (0.45D + getBbWidth());
                double y = getY() + getBbHeight() * 0.72D + look.y * 0.3D;
                double z = getZ() + look.z * (0.45D + getBbWidth());
                level.addParticle(random.nextBoolean() ? ParticleTypes.DRAGON_BREATH : ParticleTypes.PORTAL,
                        x, y, z, look.x * 0.015D, 0.005D, look.z * 0.015D);
            }
        }
    }

    /** 0 = child (stage 0), 1 = teen (stage 1), 2 = adult (stage 2+), matching Ice and Fire's icedragon sound sets. */
    private int soundSet() {
        return stage <= 0 ? 0 : (stage == 1 ? 1 : 2);
    }

    public SoundEvent getRoarSound() {
        int set = soundSet();
        return set == 0 ? InfectedDragonRegistry.DRAGON_CHILD_ROAR.get()
                : (set == 1 ? InfectedDragonRegistry.DRAGON_TEEN_ROAR.get() : InfectedDragonRegistry.DRAGON_ADULT_ROAR.get());
    }

    @Override
    protected SoundEvent getAmbientSound() {
        int set = soundSet();
        return set == 0 ? InfectedDragonRegistry.DRAGON_CHILD_IDLE.get()
                : (set == 1 ? InfectedDragonRegistry.DRAGON_TEEN_IDLE.get() : InfectedDragonRegistry.DRAGON_ADULT_IDLE.get());
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        int set = soundSet();
        return set == 0 ? InfectedDragonRegistry.DRAGON_CHILD_HURT.get()
                : (set == 1 ? InfectedDragonRegistry.DRAGON_TEEN_HURT.get() : InfectedDragonRegistry.DRAGON_ADULT_HURT.get());
    }

    @Override
    protected SoundEvent getDeathSound() {
        int set = soundSet();
        return set == 0 ? InfectedDragonRegistry.DRAGON_CHILD_DEATH.get()
                : (set == 1 ? InfectedDragonRegistry.DRAGON_TEEN_DEATH.get() : InfectedDragonRegistry.DRAGON_ADULT_DEATH.get());
    }

    @Override
    protected float getSoundVolume() {
        return 0.4F;
    }

    @Override
    public float getVoicePitch() {
        return 0.95F + random.nextFloat() * 0.12F;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 170;
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putInt("DragonStage", stage);
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT nbt) {
        super.readAdditionalSaveData(nbt);
        setStage(nbt.getInt("DragonStage"));
    }

    @Override
    protected ResourceLocation getDefaultLootTable() {
        return new ResourceLocation(AdamantiumMod.MOD_ID, "entities/infected_dragon");
    }

    @Nullable
    @Override
    public net.minecraft.entity.ILivingEntityData finalizeSpawn(net.minecraft.world.IServerWorld world,
            net.minecraft.world.DifficultyInstance difficulty, net.minecraft.entity.SpawnReason reason,
            @Nullable net.minecraft.entity.ILivingEntityData data, @Nullable CompoundNBT nbt) {
        setPersistenceRequired();
        setStage(stage);
        return super.finalizeSpawn(world, difficulty, reason, data, nbt);
    }
}
