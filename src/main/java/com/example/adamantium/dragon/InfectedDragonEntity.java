package com.example.adamantium.dragon;

import com.example.adamantium.AdamantiumMod;
import java.util.EnumSet;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.entity.AgeableEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.SitGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.item.ItemEntity;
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
import net.minecraft.entity.projectile.ProjectileHelper;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

/**
 * Dark dragon hatchling with Ice and Fire's growth system. Age is stored in ticks (1 day = 24000 ticks);
 * every 25 days a dragon reaches the next of five stages. The single dragon spawned in the tower is
 * always a hatchling: only a dragon tamed by a player starts ageing and growing.
 */
public class InfectedDragonEntity extends TameableEntity {
    public static final int MAX_STAGE = 4;
    /** Stage 4 is the Elder Dragon: 40% larger than stage 3 and the strongest stage. */
    public static final int ELDER_STAGE = 4;
    /** Ice and Fire: 24000 ticks per day and a new stage every 25 days (stage 5 at 100 days). */
    public static final int TICKS_PER_DAY = 24000;
    public static final int DAYS_PER_STAGE = 25;
    /** Ice and Fire caps full growth (size and attributes) at 125 days. */
    public static final int FULL_GROWTH_DAYS = 125;
    /** Visual/hitbox scale at the start of each growth stage (stage 0 is the small dragon). */
    private static final float[] STAGE_SCALE = {0.55F, 0.80F, 1.05F, 1.30F, 1.82F};
    /**
     * Ice and Fire growth_stages: [start, end] render size for every 25-day stage; size grows smoothly inside it.
     * Like I&F, the final Elder stage keeps growing from day 100 up to the full-growth cap at day 125 too.
     */
    private static final float[][] GROWTH_STAGES = {
            {0.55F, 0.80F},
            {0.80F, 1.05F},
            {1.05F, 1.30F},
            {1.30F, 1.82F},
            {1.82F, 2.55F}
    };
    /** Ice and Fire linearly scales attributes from these day-0 minimums to the day-125 maximums. */
    private static final double MIN_HEALTH = 48.0D, MAX_HEALTH = 320.0D;
    private static final double MIN_SPEED = 0.30D, MAX_SPEED = 0.42D;
    private static final double MIN_FOLLOW_RANGE = 28.0D, MAX_FOLLOW_RANGE = 48.0D;
    private static final double MIN_ATTACK_DAMAGE = 4.0D, MAX_ATTACK_DAMAGE = 20.0D;
    private static final double MIN_ARMOR = 0.0D, MAX_ARMOR = 8.0D;
    private static final int[] STAGE_XP = {10, 20, 50, 100, 250};
    /** Flight speed multiplier on top of Ice and Fire's base 0.9 blocks/tick (stage 4 is fastest). */
    private static final float[] STAGE_FLIGHT_SPEED = {0.85F, 0.90F, 0.95F, 1.00F, 1.25F};

    /** Ice and Fire AGE_TICKS: synced, so the client derives stage, size and sounds from the same age. */
    private static final DataParameter<Integer> DATA_AGE_TICKS =
            EntityDataManager.defineId(InfectedDragonEntity.class, DataSerializers.INT);
    /** Ice and Fire AGINGDISABLED: stops ageing and growth. */
    private static final DataParameter<Boolean> DATA_AGING_DISABLED =
            EntityDataManager.defineId(InfectedDragonEntity.class, DataSerializers.BOOLEAN);
    /** Synced flight state: client-side onGround is unreliable for non-player mobs. */
    private static final DataParameter<Boolean> DATA_FLYING =
            EntityDataManager.defineId(InfectedDragonEntity.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> DATA_HOVERING =
            EntityDataManager.defineId(InfectedDragonEntity.class, DataSerializers.BOOLEAN);
    /** Equipped dragon armor: 2 bits per DragonArmorSlot, 0 = empty, otherwise tier index + 1. */
    private static final DataParameter<Integer> DATA_ARMOR =
            EntityDataManager.defineId(InfectedDragonEntity.class, DataSerializers.INT);
    /** Rare colour mutation (see DragonMutation); synced so every renderer picks the matching texture set. */
    private static final DataParameter<Integer> DATA_MUTATION =
            EntityDataManager.defineId(InfectedDragonEntity.class, DataSerializers.INT);
    private static final UUID ARMOR_BONUS_UUID = UUID.fromString("7c9e2a64-3b1d-4f5e-9a10-6d8c4b2f1a01");
    private static final UUID HEALTH_BONUS_UUID = UUID.fromString("7c9e2a64-3b1d-4f5e-9a10-6d8c4b2f1a02");
    /** Ice and Fire control bits: 0 = ascend, 1 = descend, 3 = strike (fire breath), 4 = dismounting. */
    private static final DataParameter<Byte> DATA_CONTROL_STATE =
            EntityDataManager.defineId(InfectedDragonEntity.class, DataSerializers.BYTE);
    /** Ice and Fire FIREBREATHING: synced so the client can open the jaw while the dragon breathes. */
    private static final DataParameter<Boolean> DATA_BREATHING =
            EntityDataManager.defineId(InfectedDragonEntity.class, DataSerializers.BOOLEAN);
    /** Ice and Fire warmup before the breath actually starts (isActuallyBreathingFire: fireTicks > 20). */
    private static final int BREATH_WARMUP_TICKS = 20;
    /** Breeding unlocks at the second growth stage (age 25+ days, internal stage 1). */
    public static final int BREED_MIN_STAGE = 1;
    /** Seven in-game days of breeding cooldown on both parents after a successful breeding. */
    public static final int BREED_COOLDOWN_TICKS = 7 * TICKS_PER_DAY;
    /** Vanilla love window (600 ticks = 30 seconds) to find and reach a partner after being fed meat. */
    public static final int BREED_LOVE_TICKS = 600;

    private static final Ingredient TEMPTATION_ITEMS = Ingredient.of(
            Items.BEEF, Items.COOKED_BEEF, Items.PORKCHOP, Items.COOKED_PORKCHOP,
            Items.CHICKEN, Items.COOKED_CHICKEN, Items.MUTTON, Items.COOKED_MUTTON,
            Items.RABBIT, Items.COOKED_RABBIT, Items.ROTTEN_FLESH,
            Items.COD, Items.COOKED_COD, Items.SALMON, Items.COOKED_SALMON,
            Items.TROPICAL_FISH, Items.PUFFERFISH);

    /** Sync-safe local copies of DATA_AGE_TICKS and the stage derived from it. */
    private int ageTicks;
    private int stage;
    /** Ticks the rider has held the ascend key while still grounded (takeoff charge). */
    private int spacebarTicks;
    /** Rider WASD input, synced from the client through the dragon control packet (server-side). */
    private float riderForward;
    private float riderStrafe;
    /** Server-side breath timers ported from Ice and Fire (fireTicks / fireStopTicks). */
    private int breathTicks;
    private int fireStopTicks;
    /** Ticks left before this dragon may breed again (7 in-game days after breeding). */
    private int breedCooldown;
    /** Courtship timer: above zero after being fed meat until a partner is found or it expires. */
    private int loveTicks;
    /** Client-side jaw-open progress, mirrors the synced breathing state for the model. */
    public float breathProgress;
    public float prevBreathProgress;
    /** Ice and Fire animation progresses/cycles (client-side, mirrored by InfectedDragonModel). */
    public float sitProgress;
    public float prevSitProgress;
    public float flyProgress;
    public float prevFlyProgress;
    /** Ice and Fire air pose progress: covers both flying and hovering so hovering keeps flapping. */
    public float hoverProgress;
    public float prevHoverProgress;
    public int walkCycle;
    public int flightCycle;

    public InfectedDragonEntity(EntityType<? extends InfectedDragonEntity> type, World world) {
        super(type, world);
        this.xpReward = 10;
        setPersistenceRequired();
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MobEntityAttributes.create()
                .add(Attributes.MAX_HEALTH, 48.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.FOLLOW_RANGE, 28.0D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.ARMOR, 0.0D);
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
        entityData.define(DATA_AGE_TICKS, 0);
        entityData.define(DATA_AGING_DISABLED, false);
        entityData.define(DATA_FLYING, false);
        entityData.define(DATA_HOVERING, false);
        entityData.define(DATA_CONTROL_STATE, (byte) 0);
        entityData.define(DATA_BREATHING, false);
        entityData.define(DATA_ARMOR, 0);
        entityData.define(DATA_MUTATION, DragonMutation.NONE);
    }

    /** Rare colour mutation index, 0 = normal colours. */
    public int getMutation() {
        return DragonMutation.clamp(entityData.get(DATA_MUTATION));
    }

    public void setMutation(int mutation) {
        entityData.set(DATA_MUTATION, DragonMutation.clamp(mutation));
    }

    /** Equipped armor tier of the slot, or -1 when the slot is empty. */
    public int getArmorTier(DragonArmorSlot slot) {
        return ((entityData.get(DATA_ARMOR) >> (slot.index * 2)) & 3) - 1;
    }

    public void setArmorTier(DragonArmorSlot slot, int tier) {
        int shift = slot.index * 2;
        int mask = 3 << shift;
        int value = (Math.max(0, Math.min(tier + 1, 3))) << shift;
        entityData.set(DATA_ARMOR, (entityData.get(DATA_ARMOR) & ~mask) | value);
        applyArmorAttributes();
    }

    public boolean hasAnyArmor() {
        return entityData.get(DATA_ARMOR) != 0;
    }

    /** Recomputes the flat armor and maximum health bonuses from all equipped pieces. */
    private void applyArmorAttributes() {
        ModifiableAttributeInstance armorAttribute = getAttribute(Attributes.ARMOR);
        ModifiableAttributeInstance healthAttribute = getAttribute(Attributes.MAX_HEALTH);
        if (armorAttribute == null || healthAttribute == null) {
            return;
        }
        armorAttribute.removeModifier(ARMOR_BONUS_UUID);
        healthAttribute.removeModifier(HEALTH_BONUS_UUID);
        double bonusArmor = 0.0D;
        double bonusHealth = 0.0D;
        for (DragonArmorSlot slot : DragonArmorSlot.values()) {
            int tierIndex = getArmorTier(slot);
            if (tierIndex >= 0) {
                DragonArmorTier tier = DragonArmorTier.byIndex(tierIndex);
                if (tier != null) {
                    bonusArmor += tier.armor(slot);
                    bonusHealth += tier.health;
                }
            }
        }
        if (bonusArmor > 0.0D) {
            armorAttribute.addPermanentModifier(new AttributeModifier(ARMOR_BONUS_UUID,
                    "Dragon armor bonus", bonusArmor, AttributeModifier.Operation.ADDITION));
        }
        if (bonusHealth > 0.0D) {
            healthAttribute.addPermanentModifier(new AttributeModifier(HEALTH_BONUS_UUID,
                    "Dragon armor health bonus", bonusHealth, AttributeModifier.Operation.ADDITION));
        }
        if (getHealth() > getMaxHealth()) {
            setHealth(getMaxHealth());
        }
    }

    private static int clampStage(int value) {
        return Math.max(0, Math.min(MAX_STAGE, value));
    }

    /** Ice and Fire stage thresholds by age in days: stage 1 at 0, 2 at 25, 3 at 50, 4 at 75, 5 at 100. */
    public static int stageForDays(int ageInDays) {
        if (ageInDays >= 100) {
            return 4;
        } else if (ageInDays >= 75) {
            return 3;
        } else if (ageInDays >= 50) {
            return 2;
        } else if (ageInDays >= 25) {
            return 1;
        }
        return 0;
    }

    public int getAgeInTicks() {
        return ageTicks;
    }

    public int getAgeInDays() {
        return ageTicks / TICKS_PER_DAY;
    }

    public boolean isAgingDisabled() {
        return entityData.get(DATA_AGING_DISABLED);
    }

    /** Ice and Fire AGINGDISABLED: an ageing-disabled dragon keeps its current size forever. */
    public void setAgingDisabled(boolean disabled) {
        entityData.set(DATA_AGING_DISABLED, disabled);
    }

    public void setAgeInTicks(int age) {
        this.ageTicks = Math.max(0, age);
        entityData.set(DATA_AGE_TICKS, this.ageTicks);
        applyGrowthState();
    }

    public void setAgeInDays(int ageInDays) {
        setAgeInTicks(Math.max(0, ageInDays) * TICKS_PER_DAY);
    }

    /**
     * Ice and Fire growDragon(int ageInDays): adds days to the age and immediately recomputes stage,
     * hitbox, attributes and size. Blocked while ageing is disabled.
     */
    public void growDragon(int ageInDays) {
        if (isAgingDisabled()) {
            return;
        }
        setAgeInTicks(getAgeInTicks() + Math.max(0, ageInDays) * TICKS_PER_DAY);
        if (level != null && level.isClientSide && getAgeInDays() % DAYS_PER_STAGE == 0) {
            spawnGrowthParticles();
        }
    }

    /** Recomputes the derived stage and all age-dependent state after the age changed or was synced. */
    private void applyGrowthState() {
        int previousStage = this.stage;
        int newStage = stageForDays(getAgeInDays());
        this.stage = newStage;
        refreshDimensions();
        if (level != null && !level.isClientSide) {
            applyStageAttributes();
            if (newStage > previousStage) {
                // Growing into a stronger stage also fills the new health pool.
                setHealth(getMaxHealth());
            } else if (getHealth() > getMaxHealth()) {
                setHealth(getMaxHealth());
            }
        }
    }

    /** Ice and Fire updateAttributes: linear interpolation from day 0 to day 125, then capped. */
    private void applyStageAttributes() {
        double age = Math.min(FULL_GROWTH_DAYS, getAgeInDays());
        double boost = strengthMultiplier();
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(Math.round(lerp(MIN_HEALTH, MAX_HEALTH, age) * boost));
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(lerp(MIN_SPEED, MAX_SPEED, age) * boost);
        getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(lerp(MIN_FOLLOW_RANGE, MAX_FOLLOW_RANGE, age));
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(Math.round(lerp(MIN_ATTACK_DAMAGE, MAX_ATTACK_DAMAGE, age) * boost));
        getAttribute(Attributes.ARMOR).setBaseValue(lerp(MIN_ARMOR, MAX_ARMOR, age) * boost);
        applyArmorAttributes();
        xpReward = STAGE_XP[clampStage(stage)];
    }

    /** Strength multiplier for all stage attributes; the legendary dragon is 10% stronger than the rest. */
    protected double strengthMultiplier() {
        return 1.0D;
    }

    /** Ice and Fire: minimum + (maximum - minimum) / 125 * ageInDays. */
    private static double lerp(double minimum, double maximum, double ageInDays) {
        return minimum + (maximum - minimum) / (double) FULL_GROWTH_DAYS * ageInDays;
    }

    /** Ice and Fire getAgeFactor: days already spent in the current 25-day stage. */
    private int getAgeFactor() {
        return getAgeInDays() - DAYS_PER_STAGE * clampStage(stage);
    }

    /** Ice and Fire getRenderSize: smooth [start, end] interpolation inside the current stage, capped at 125 days. */
    public float getAgeScale() {
        int i = clampStage(stage);
        float start = GROWTH_STAGES[i][0];
        float end = GROWTH_STAGES[i][1];
        float step = (end - start) / DAYS_PER_STAGE;
        int factor = Math.min(getAgeFactor(), DAYS_PER_STAGE);
        return start + step * factor;
    }

    /** Ice and Fire client particles on every 25th day of age. */
    private void spawnGrowthParticles() {
        float renderSize = getAgeScale() / 0.35F;
        for (int i = 0; i < renderSize * 4; i++) {
            AxisAlignedBB box = getBoundingBox();
            double x = box.minX + random.nextFloat() * (box.maxX - box.minX);
            double y = box.minY + random.nextFloat() * (box.maxY - box.minY);
            double z = box.minZ + random.nextFloat() * (box.maxZ - box.minZ);
            level.addParticle(ParticleTypes.HAPPY_VILLAGER, x, y, z,
                    random.nextGaussian() * 0.07D, random.nextGaussian() * 0.07D, random.nextGaussian() * 0.07D);
        }
    }

    /** Flight speed factor of the current stage (1.0 at stage 3, 1.25 for the Elder Dragon). */
    public float getFlightSpeedMultiplier() {
        return STAGE_FLIGHT_SPEED[clampStage(stage)];
    }

    @Override
    public ITextComponent getName() {
        if (stage >= ELDER_STAGE) {
            return new TranslationTextComponent(elderNameKey());
        }
        return super.getName();
    }

    /** Translation key of the stage-4 name; the fire dragon overrides this with its own name. */
    protected String elderNameKey() {
        return "entity.adamantium.infected_dragon_elder";
    }

    public boolean isFlying() {
        return entityData.get(DATA_FLYING);
    }

    public void setFlying(boolean flying) {
        entityData.set(DATA_FLYING, flying);
    }

    public boolean isHovering() {
        return entityData.get(DATA_HOVERING);
    }

    public void setHovering(boolean hovering) {
        entityData.set(DATA_HOVERING, hovering);
    }

    public byte getControlState() {
        return entityData.get(DATA_CONTROL_STATE);
    }

    public void setControlState(byte state) {
        entityData.set(DATA_CONTROL_STATE, state);
    }

    public boolean isGoingUp() {
        return (getControlState() & 1) != 0;
    }

    public boolean isGoingDown() {
        return (getControlState() & 2) != 0;
    }

    public boolean isDismounting() {
        return (getControlState() & 16) != 0;
    }

    public boolean isStriking() {
        return (getControlState() & 8) != 0;
    }

    public void goUp(boolean flag) {
        setStateField(0, flag);
    }

    public void goDown(boolean flag) {
        setStateField(1, flag);
    }

    /** Ice and Fire's "strike" control bit (key G): holding it while riding breathes fire. */
    public void goStrike(boolean flag) {
        setStateField(3, flag);
    }

    public void goDismount(boolean flag) {
        setStateField(4, flag);
    }

    public boolean isBreathingFire() {
        return entityData.get(DATA_BREATHING);
    }

    public void setBreathingFire(boolean breathing) {
        entityData.set(DATA_BREATHING, breathing);
    }

    /** Ice and Fire: fireTicks > 20 while breathing (one second of warmup before fire comes out). */
    public boolean isActuallyBreathingFire() {
        return breathTicks > BREATH_WARMUP_TICKS && isBreathingFire();
    }

    /** Stores the rider's forward/strafe input received from the client. */
    public void setRiderInput(float forward, float strafe) {
        this.riderForward = MathHelper.clamp(forward, -1.0F, 1.0F);
        this.riderStrafe = MathHelper.clamp(strafe, -1.0F, 1.0F);
    }

    private void setStateField(int bit, boolean flag) {
        byte previous = getControlState();
        setControlState(flag ? (byte) (previous | (1 << bit)) : (byte) (previous & ~(1 << bit)));
    }

    @Override
    public void onSyncedDataUpdated(DataParameter<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_AGE_TICKS.equals(key)) {
            int oldDays = getAgeInDays();
            ageTicks = entityData.get(DATA_AGE_TICKS);
            int newDays = getAgeInDays();
            applyGrowthState();
            if (level != null && level.isClientSide && newDays > oldDays && newDays % DAYS_PER_STAGE == 0) {
                spawnGrowthParticles();
            }
        }
    }

    public int getStage() {
        return stage;
    }

    /** Ice and Fire equivalent of jumping straight to a stage: sets the age to the start of that stage. */
    public void setStage(int stage) {
        setAgeInDays(clampStage(stage) * DAYS_PER_STAGE);
    }

    public static float scaleForStage(int stage) {
        return STAGE_SCALE[clampStage(stage)];
    }

    /** Same value the renderer applies to the model stack (0.8 at hatchling stage, 1.89 at stage 3 start). */
    public float getRenderScale() {
        return 0.8F * (getAgeScale() / STAGE_SCALE[0]);
    }

    /** Ice and Fire: only the tamed owner controls the dragon. */
    @Nullable
    @Override
    public Entity getControllingPassenger() {
        if (!isTame()) {
            return null;
        }
        for (Entity passenger : getPassengers()) {
            if (passenger instanceof PlayerEntity && isOwnedBy((PlayerEntity) passenger)) {
                return passenger;
            }
        }
        return null;
    }

    /**
     * The server simulates a ridden dragon's walking and flight. On the client this must be false,
     * otherwise the client predicts movement (with zero input) and its CMoveVehiclePacket keeps
     * resetting the server-side dragon to the client position, so it never moves.
     */
    @Override
    public boolean isControlledByLocalInstance() {
        if (getControllingPassenger() != null) {
            return false;
        }
        return super.isControlledByLocalInstance();
    }

    @Nullable
    public PlayerEntity getRidingPlayer() {
        Entity controlling = getControllingPassenger();
        return controlling instanceof PlayerEntity ? (PlayerEntity) controlling : null;
    }

    public boolean isRidingPlayer(PlayerEntity player) {
        return player != null && getRidingPlayer() == player;
    }

    /**
     * Dragon rider seat, ported from Ice and Fire's EntityDragonBase#getRiderPosition:
     * the seat sits on the shoulders in front of the body centre and scales with the dragon.
     */
    public Vector3d getRiderPosition() {
        float renderScale = getRenderScale();
        float renderSize = renderScale / 0.35F;
        float sitProg = sitProgress * 0.015F;
        float flyProg = flyProgress * 0.01F;
        float extraAgeScale = renderScale * 0.2F;
        float xzMod = 0.15F * renderSize + extraAgeScale;
        double angle = Math.toRadians(yRot + 90.0F);
        double x = getX() + xzMod * Math.cos(angle);
        // Extra seat lift in flight, scaled for large dragons: the animated neck/back otherwise covers the camera.
        double sizeLiftFactor = MathHelper.clamp((renderScale - 1.0F) / 2.0F, 0.0F, 1.0F);
        double flightLift = flyProg * 2.0F * sizeLiftFactor;
        double y = getY() + (0.7F + sitProg + flyProg) * renderSize * 0.3F + extraAgeScale + flightLift;
        double z = getZ() + xzMod * Math.sin(angle);
        return new Vector3d(x, y, z);
    }

    @Override
    public void positionRider(Entity passenger) {
        if (passenger == getControllingPassenger()) {
            yBodyRot = yRot;
            yRot = passenger.yRot;
            Vector3d riderPos = getRiderPosition();
            passenger.setPos(riderPos.x, riderPos.y, riderPos.z);
        } else {
            super.positionRider(passenger);
        }
    }

    @Override
    public EntitySize getDimensions(Pose pose) {
        float scale = getAgeScale() / STAGE_SCALE[0];
        return EntitySize.scalable(0.8F * scale, 0.85F * scale);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new SwimGoal(this));
        goalSelector.addGoal(1, new SitGoal(this));
        // A tamed dragon that is not sitting defends its owner when the owner is attacked or attacks someone.
        goalSelector.addGoal(2, new DragonDefendOwnerGoal(this, true));
        goalSelector.addGoal(3, new DragonDefendOwnerGoal(this, false));
        goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.2D, true));
        goalSelector.addGoal(5, new TemptGoal(this, 1.0D, TEMPTATION_ITEMS, false));
        goalSelector.addGoal(6, new FollowOwnerGoal(this, 1.0D, 5.0F, 2.0F, false));
        goalSelector.addGoal(7, new WaterAvoidingRandomWalkingGoal(this, 0.85D));
        goalSelector.addGoal(8, new LookAtGoal(this, PlayerEntity.class, 8.0F));
        goalSelector.addGoal(9, new LookRandomlyGoal(this));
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
        // Ice and Fire: an adult dragon is mounted with an empty hand (unless sneaking, which toggles sitting).
        // Both adult stages (2 and 3) can be ridden and flown.
        if (stack.isEmpty() && isTame() && isOwnedBy(player) && !player.isShiftKeyDown()
                && !player.isPassenger() && stage >= 2) {
            if (!level.isClientSide) {
                player.setShiftKeyDown(false);
                player.startRiding(this, true);
                setOrderedToSit(false);
                setInSittingPose(false);
                setControlState((byte) 0);
                spacebarTicks = 0;
                stopBreathing();
            }
            return ActionResultType.sidedSuccess(level.isClientSide);
        }
        // Dragon armor is no longer equipped by right-click: it is managed through the riding inventory window (E).
        if (isFood(stack)) {
            if (!level.isClientSide) {
                if (!isTame()) {
                    consume(player, stack);
                    tame(player);
                    DragonPedigree.onTamed(this);
                    setPersistenceRequired();
                    spawnTamingParticles(true);
                    level.broadcastEntityEvent(this, (byte) 7);
                    playSound(getRoarSound(), 0.4F, 0.95F + random.nextFloat() * 0.1F);
                } else if (isOwnedBy(player)) {
                    if (isBreedingTired()) {
                        // Feeding meat during the 7-day cooldown is an attempted breeding: tell the owner why it fails.
                        player.displayClientMessage(
                                new TranslationTextComponent("message.adamantium.dragons_tired"), false);
                    } else if (stage >= BREED_MIN_STAGE && !player.isShiftKeyDown()) {
                        // A grown dragon fed meat enters the vanilla-like love window; feed a second one to pair them.
                        if (loveTicks <= 0) {
                            consume(player, stack);
                            if (getHealth() < getMaxHealth()) {
                                heal(5.0F);
                            }
                            startBreedingLove();
                            playSound(SoundEvents.GENERIC_EAT, 0.8F, 1.35F + random.nextFloat() * 0.1F);
                        }
                    } else if (getHealth() < getMaxHealth()) {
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

    /** True while the 7-day breeding cooldown is still running. */
    public boolean isBreedingTired() {
        return breedCooldown > 0;
    }

    public int getBreedCooldownTicks() {
        return breedCooldown;
    }

    /** A tamed dragon at the second stage or older with no active cooldown. */
    public boolean isReadyToBreed() {
        return isTame() && stage >= BREED_MIN_STAGE && breedCooldown <= 0;
    }

    /** Starts the 30-second courtship window after the owner feeds a grown dragon meat. */
    public void startBreedingLove() {
        this.loveTicks = BREED_LOVE_TICKS;
        setOrderedToSit(false);
        setInSittingPose(false);
        if (!level.isClientSide) {
            spawnLoveHearts(8);
        }
    }

    private void spawnLoveHearts(int count) {
        if (level instanceof ServerWorld) {
            ServerWorld world = (ServerWorld) level;
            world.sendParticles(ParticleTypes.HEART, getX(), getY() + getBbHeight() * 0.75D, getZ(), count,
                    getBbWidth() * 0.5D, getBbHeight() * 0.25D, getBbWidth() * 0.5D, 0.02D);
        }
    }

    /** Server-side breeding: cooldown ticks down, hearts pulse, and two fed dragons seek each other. */
    private void updateBreeding() {
        if (breedCooldown > 0) {
            breedCooldown--;
        }
        if (loveTicks <= 0) {
            return;
        }
        loveTicks--;
        if (loveTicks % 20 == 0) {
            spawnLoveHearts(2);
        }
        if (loveTicks <= 0) {
            return;
        }
        InfectedDragonEntity partner = findBreedingPartner();
        if (partner == null) {
            return;
        }
        getLookControl().setLookAt(partner, 30.0F, 30.0F);
        if (distanceToSqr(partner) > 25.0D) {
            if (tickCount % 10 == 0) {
                getNavigation().moveTo(partner, 1.0D);
            }
        } else if (getId() < partner.getId()) {
            // The lower entity id initiates, so both dragons never spawn a baby for the same pairing.
            breedWith(partner);
        }
    }

    @Nullable
    private InfectedDragonEntity findBreedingPartner() {
        if (getOwnerUUID() == null) {
            return null;
        }
        InfectedDragonEntity best = null;
        double bestDistance = Double.MAX_VALUE;
        for (InfectedDragonEntity candidate : level.getEntitiesOfClass(InfectedDragonEntity.class,
                getBoundingBox().inflate(16.0D), other -> other != this
                        && other.isAlive() && other.isTame()
                        && other.getOwnerUUID() != null && getOwnerUUID().equals(other.getOwnerUUID())
                        && other.stage >= BREED_MIN_STAGE && other.breedCooldown <= 0 && other.loveTicks > 0)) {
            double distance = distanceToSqr(candidate);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = candidate;
            }
        }
        return best;
    }

    /**
     * Lays one dragon egg with the chosen hatchling, puts both parents on a 7-day cooldown and resets
     * their love. The dragon itself only appears later, when the egg is hatched in an incubator.
     */
    private void breedWith(InfectedDragonEntity partner) {
        if (!(level instanceof ServerWorld)) {
            return;
        }
        ServerWorld world = (ServerWorld) level;
        EntityType<? extends InfectedDragonEntity> type = chooseOffspringType(partner);
        this.loveTicks = 0;
        partner.loveTicks = 0;
        this.breedCooldown = BREED_COOLDOWN_TICKS;
        partner.breedCooldown = BREED_COOLDOWN_TICKS;
        spawnLoveHearts(10);
        partner.spawnLoveHearts(10);
        playSound(getRoarSound(), 0.6F, 1.2F);
        double x = (this.getX() + partner.getX()) * 0.5D + (random.nextDouble() - 0.5D) * 1.5D;
        double y = Math.max(this.getY(), partner.getY());
        double z = (this.getZ() + partner.getZ()) * 0.5D + (random.nextDouble() - 0.5D) * 1.5D;
        int mutation = DragonMutation.inherit(random, getMutation(), partner.getMutation());
        ItemStack egg = DragonEggItem.create(type, getOwnerUUID(), getUUID(), partner.getUUID(), mutation);
        ItemEntity drop = new ItemEntity(world, x, y + 0.4D, z, egg);
        drop.setDefaultPickUpDelay();
        world.addFreshEntity(drop);
    }

    /** All non-legendary dragon species, used for the 25% "some other kind" roll. */
    private static EntityType<? extends InfectedDragonEntity>[] commonDragonTypes() {
        @SuppressWarnings("unchecked")
        EntityType<? extends InfectedDragonEntity>[] types = new EntityType[] {
                InfectedDragonRegistry.DRAGON.get(),
                FireDragonRegistry.DRAGON.get(),
                IceDragonRegistry.DRAGON.get(),
                PoisonDragonRegistry.DRAGON.get()
        };
        return types;
    }

    private static EntityType<? extends InfectedDragonEntity> speciesOf(InfectedDragonEntity dragon) {
        if (dragon instanceof LegendaryDragonEntity) {
            return LegendaryDragonRegistry.DRAGON.get();
        }
        if (dragon instanceof PoisonDragonEntity) {
            return PoisonDragonRegistry.DRAGON.get();
        }
        if (dragon instanceof IceDragonEntity) {
            return IceDragonRegistry.DRAGON.get();
        }
        if (dragon instanceof FireDragonEntity) {
            return FireDragonRegistry.DRAGON.get();
        }
        return InfectedDragonRegistry.DRAGON.get();
    }

    /**
     * Breeding table. Same species: 70% parent species, 25% another common species, 5% legendary.
     * Different species: 35% each parent species, 25% another common species, 5% legendary.
     * "Another species" is split evenly among the remaining non-legendary dragon species.
     */
    private EntityType<? extends InfectedDragonEntity> chooseOffspringType(InfectedDragonEntity partner) {
        EntityType<? extends InfectedDragonEntity> first = speciesOf(this);
        EntityType<? extends InfectedDragonEntity> second = speciesOf(partner);
        EntityType<? extends InfectedDragonEntity> legendary = LegendaryDragonRegistry.DRAGON.get();
        float roll = random.nextFloat();
        if (first == second) {
            if (roll < 0.70F) {
                return first;
            }
            if (roll < 0.95F) {
                return randomOtherSpecies(first, null);
            }
            return legendary;
        }
        if (roll < 0.35F) {
            return first;
        }
        if (roll < 0.70F) {
            return second;
        }
        if (roll < 0.95F) {
            return randomOtherSpecies(first, second);
        }
        return legendary;
    }

    private EntityType<? extends InfectedDragonEntity> randomOtherSpecies(
            EntityType<? extends InfectedDragonEntity> excludedA,
            @Nullable EntityType<? extends InfectedDragonEntity> excludedB) {
        EntityType<? extends InfectedDragonEntity>[] all = commonDragonTypes();
        int count = 0;
        for (EntityType<? extends InfectedDragonEntity> type : all) {
            if (type != excludedA && type != excludedB) {
                count++;
            }
        }
        if (count == 0) {
            return all[0];
        }
        int pick = random.nextInt(count);
        for (EntityType<? extends InfectedDragonEntity> type : all) {
            if (type != excludedA && type != excludedB) {
                if (pick == 0) {
                    return type;
                }
                pick--;
            }
        }
        return all[0];
    }

    @Override
    public boolean canBreed() {
        return isReadyToBreed();
    }

    @Nullable
    @Override
    public AgeableEntity getBreedOffspring(ServerWorld world, AgeableEntity other) {
        if (!(other instanceof InfectedDragonEntity)) {
            return null;
        }
        EntityType<? extends InfectedDragonEntity> type = chooseOffspringType((InfectedDragonEntity) other);
        InfectedDragonEntity baby = type.create(world);
        if (baby == null) {
            return null;
        }
        baby.setTame(true);
        baby.setOwnerUUID(getOwnerUUID());
        baby.setAgeInTicks(0);
        baby.setMutation(DragonMutation.inherit(random, getMutation(),
                ((InfectedDragonEntity) other).getMutation()));
        baby.setPersistenceRequired();
        return baby;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    protected boolean isMovementNoisy() {
        return false;
    }

    /** Ice and Fire dragons ignore fall damage so dismounting in the air is harmless for the dragon. */
    @Override
    public boolean causeFallDamage(float distance, float damageMultiplier) {
        return false;
    }

    /**
     * While airborne with a rider in control, vanilla movement/gravity is skipped and the flight helper
     * moves the dragon. Once landed, vanilla walking/gravity run again so the rider steers a normal walk.
     */
    @Override
    public void travel(Vector3d travelVector) {
        if (getControllingPassenger() != null && (isFlying() || isHovering())) {
            return;
        }
        if (getControllingPassenger() != null) {
            // Grounded rider control. MobEntity's MovementController runs before travel every tick and
            // resets zza to 0, so the vanilla input vector has to be replaced here, right before movement.
            this.zza = riderForward;
            this.xxa = riderStrafe;
            setSpeed((float) getAttributeValue(Attributes.MOVEMENT_SPEED));
            super.travel(new Vector3d(riderStrafe, travelVector.y, riderForward));
            return;
        }
        super.travel(travelVector);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level.isClientSide) {
            updateAge();
            updateBreeding();
            // Keep the stored snapshot fresh so a dragon summoned from an unloaded chunk keeps its growth and gear.
            if (isTame() && tickCount % 1200 == 0 && isAlive()) {
                DragonPedigree.onTamed(this);
            }
            // Natural regeneration: every 2 seconds heal 1% of max health (full heal in ~3:20).
            if (tickCount % 40 == 0 && isAlive() && getHealth() < getMaxHealth()) {
                heal(Math.max(1.0F, getMaxHealth() * 0.01F));
            }
            updateServerRiding();
            updateBreathAttack();
        }
        if (level.isClientSide) {
            prevSitProgress = sitProgress;
            prevFlyProgress = flyProgress;
            prevHoverProgress = hoverProgress;
            prevBreathProgress = breathProgress;
            if (isBreathingFire()) {
                // Ice and Fire advances fireTicks on the client too, so the neck shake
                // (isActuallyBreathingFire: fireTicks > 20) plays during the breath.
                breathTicks++;
                if (breathProgress < 10.0F) {
                    breathProgress += 0.5F;
                }
            } else {
                breathTicks = 0;
                if (breathProgress > 0.0F) {
                    breathProgress -= 0.5F;
                }
            }
            if (isFlying()) {
                if (flyProgress < 20.0F) {
                    flyProgress += 0.5F;
                }
            } else if (flyProgress > 0.0F) {
                flyProgress -= 2.0F;
            }
            if (isFlying() || isHovering()) {
                if (hoverProgress < 20.0F) {
                    hoverProgress += 0.5F;
                }
            } else if (hoverProgress > 0.0F) {
                hoverProgress -= 2.0F;
            }
            boolean sitting = isInSittingPose() && !isSleeping() && getPassengers().isEmpty();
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
            // A tiny wisp of breath curling from the snout while the dragon is awake.
            if (tickCount % 12 == 0 && !isInSittingPose() && !isBreathingFire() && random.nextFloat() < 0.35F) {
                spawnIdleWisp();
            }
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientDragonControls.tick(this));
        }
    }

    /**
     * Ice and Fire ageing (IafDragonLogic#updateDragonCommon): one tick of age per tick, with the stage and
     * attributes recomputed when a full 24000-tick day has passed. The tower dragon is wild and therefore
     * always stays a hatchling; ageing starts only once a player has tamed it and can be disabled like I&F.
     */
    private void updateAge() {
        if (!isTame()) {
            if (ageTicks != 0 || stage != 0) {
                setAgeInTicks(0);
            }
            return;
        }
        if (isAgingDisabled()) {
            return;
        }
        ageTicks++;
        entityData.set(DATA_AGE_TICKS, ageTicks);
        if (ageTicks % TICKS_PER_DAY == 0) {
            applyGrowthState();
        }
    }

    /**
     * Server-side riding logic ported from Ice and Fire's EntityDragonBase#updateDragonServer,
     * DragonAIRide goal and IafDragonFlightManager.PlayerFlightMoveHelper.
     */
    private void updateServerRiding() {
        PlayerEntity rider = getRidingPlayer();
        if (rider == null) {
            riderForward = 0.0F;
            riderStrafe = 0.0F;
            this.zza = 0.0F;
            this.xxa = 0.0F;
            if (getControlState() != 0) {
                setControlState((byte) 0);
            }
            if (isBreathingFire() || breathTicks != 0 || fireStopTicks != 0) {
                stopBreathing();
            }
            spacebarTicks = 0;
            if (isOnGround() && (isFlying() || isHovering())) {
                setFlying(false);
                setHovering(false);
            }
            return;
        }

        // --- EntityDragonBase#updateDragonServer ---
        if (isGoingUp() && !isFlying() && !isHovering()) {
            spacebarTicks += 2;
        } else if (isDismounting() && (isFlying() || isHovering())) {
            setDeltaMovement(getDeltaMovement().add(0.0D, -0.04D, 0.0D));
            setFlying(false);
            setHovering(false);
        }
        if (!isDismounting() && (isFlying() || isHovering())) {
            setDeltaMovement(getDeltaMovement().add(0.0D, 0.01D, 0.0D));
        }
        // Touchdown: clear flight/hover so the dragon lands and walks normally under the rider's control.
        if (isOnGround() && (isFlying() || isHovering()) && !isGoingUp()) {
            setFlying(false);
            setHovering(false);
            spacebarTicks = 0;
        }
        if (isFlying() && !isHovering() && getControllingPassenger() != null && !isOnGround()
                && Math.max(Math.abs(getDeltaMovement().x), Math.abs(getDeltaMovement().z)) < 0.1D) {
            setHovering(true);
            setFlying(false);
        } else if (!isFlying() && isHovering() && getControllingPassenger() != null && !isOnGround()
                && Math.max(Math.abs(getDeltaMovement().x), Math.abs(getDeltaMovement().z)) > 0.1D) {
            setFlying(true);
            setHovering(false);
        }
        if (spacebarTicks > 0) {
            spacebarTicks--;
        }
        if (spacebarTicks > 20 && getOwner() != null && getPassengers().contains(getOwner())
                && !isFlying() && !isHovering()) {
            setHovering(true);
        }

        // --- DragonAIRide goal ---
        getNavigation().stop();
        setTarget(null);

        if (!isFlying() && !isHovering()) {
            // Grounded under rider control: normal walking via LivingEntity#travel (steered by WASD input).
            this.zza = riderForward;
            this.xxa = riderStrafe;
            setSpeed((float) getAttributeValue(Attributes.MOVEMENT_SPEED));
            return;
        }

        Vector3d pos = position();
        Vector3d look = rider.getViewVector(1.0F);
        double wantedSpeed = 1.8D * getFlightSpeedMultiplier();
        float forward = riderForward;
        float strafe = riderStrafe;
        if (forward < 0.0F) {
            look = look.yRot((float) Math.PI);
        } else if (strafe > 0.0F) {
            look = look.yRot((float) (Math.PI / 2.0D));
        } else if (strafe < 0.0F) {
            look = look.yRot((float) (-Math.PI / 2.0D));
        }
        if (Math.abs(strafe) > 0.0F) {
            wantedSpeed *= 0.25D;
        }
        if (forward < 0.0F) {
            wantedSpeed *= 0.15D;
        }
        if (isGoingUp()) {
            look = look.add(0.0D, 1.0D, 0.0D);
        } else if (isGoingDown()) {
            look = look.add(0.0D, -1.0D, 0.0D);
        }
        double offsetX = 0.0D;
        double offsetY = 0.0D;
        double offsetZ = 0.0D;
        if (strafe != 0.0F || forward != 0.0F) {
            offsetX += look.x * 10.0D;
            offsetZ += look.z * 10.0D;
        }
        if ((isFlying() || isHovering()) && (isGoingUp() || isGoingDown())) {
            offsetY += look.y * 10.0D;
        }
        if (!isFlying() && !isHovering() && !isOnGround()) {
            offsetY -= 1.0D;
        }

        // --- PlayerFlightMoveHelper#tick ---
        double speed = wantedSpeed * 0.5D;
        Vector3d dir = new Vector3d(offsetX, offsetY, offsetZ).normalize();
        double dist = pos.distanceTo(pos.add(offsetX, offsetY, offsetZ));
        setDeltaMovement(dir.x * speed, dir.y * speed, dir.z * speed);
        if (dist > 2.5E-7D) {
            float yaw = (float) Math.toDegrees(2.0D * Math.PI - Math.atan2(dir.x, dir.y));
            yRot = rotlerp(yRot, yaw, 5.0F);
        }
        setSpeed((float) wantedSpeed);
        move(MoverType.SELF, getDeltaMovement());
    }

    /**
     * Mounted purple fire breath, ported from Ice and Fire's IafDragonLogic#updateDragonServer
     * (isStriking branch), IafDragonLogic#updateDragonCommon and EntityIceDragon#riderShootFire.
     * Holding G keeps the breath alive (fireStopTicks is refilled to 10 every tick) and releasing it
     * lets the flame linger for 10 ticks. Every burst has a 20-tick warmup and a stage * 25 tick cap.
     */
    /** Idle breath wisp at the snout; the fire dragon overrides this with flame particles. */
    protected void spawnIdleWisp() {
        Vector3d look = getLookAngle();
        double x = getX() + look.x * (0.45D + getBbWidth());
        double y = getY() + getBbHeight() * 0.72D + look.y * 0.3D;
        double z = getZ() + look.z * (0.45D + getBbWidth());
        level.addParticle(random.nextBoolean() ? ParticleTypes.DRAGON_BREATH : ParticleTypes.PORTAL,
                x, y, z, look.x * 0.015D, 0.005D, look.z * 0.015D);
    }

    private void updateBreathAttack() {
        PlayerEntity rider = getRidingPlayer();
        if (isStriking() && rider != null && stage > 1) {
            setBreathingFire(true);
            fireStopTicks = 10;
        }
        if (!isBreathingFire()) {
            return;
        }
        if (isDeadOrDying() || isSleeping() || rider == null) {
            stopBreathing();
            return;
        }
        breathTicks++;
        if (isActuallyBreathingFire()) {
            breathAt(rider);
        }
        boolean ownerRiding = getOwner() != null && getPassengers().contains(getOwner());
        if (breathTicks > stage * 25 || (ownerRiding && fireStopTicks <= 0)) {
            stopBreathing();
            return;
        }
        if (fireStopTicks > 0 && ownerRiding) {
            fireStopTicks--;
        }
    }

    private void stopBreathing() {
        setBreathingFire(false);
        breathTicks = 0;
        fireStopTicks = 0;
    }

    /**
     * One tick of active breath: the rider's eye ray finds the target point (up to 10 * stage blocks),
     * purple flames stream from the dragon's maw to that point and whatever living thing the ray
     * crosses is scorched. The dragon's owner, the dragon itself and the owner's tamed pets are spared.
     */
    private void breathAt(PlayerEntity rider) {
        if (tickCount % 5 == 0) {
            playSound(getBreathSound(), 3.0F,
                    stage >= ELDER_STAGE ? 0.85F : 1.0F);
        }
        double reach = 10.0D * clampStage(stage);
        Vector3d start = rider.getEyePosition(1.0F);
        Vector3d look = rider.getViewVector(1.0F);
        Vector3d end = start.add(look.scale(reach));
        BlockRayTraceResult blockHit = level.clip(new RayTraceContext(start, end,
                RayTraceContext.BlockMode.COLLIDER, RayTraceContext.FluidMode.NONE, this));
        Vector3d hitPos = blockHit.getType() == RayTraceResult.Type.MISS ? end : blockHit.getLocation();
        EntityRayTraceResult entityHit = ProjectileHelper.getEntityHitResult(level, rider, start, hitPos,
                new AxisAlignedBB(start, hitPos).inflate(1.0D), this::canBreathHit);
        if (entityHit != null) {
            hitPos = entityHit.getLocation();
            Entity target = entityHit.getEntity();
            if (tickCount % 5 == 0 && target instanceof LivingEntity) {
                LivingEntity living = (LivingEntity) target;
                if (living.hurt(DamageSource.mobAttack(this).setIsFire(),
                        (float) ((1.0D + 0.5D * clampStage(stage)) * strengthMultiplier()))) {
                    // Dark dragon: purple flames; the fire dragon overrides this with real fire.
                    igniteBreathTarget(living);
                }
            }
        }
        spawnBreathParticles(hitPos);
    }

    private boolean canBreathHit(Entity entity) {
        if (entity == this || entity instanceof PlayerEntity || !(entity instanceof LivingEntity)) {
            return false;
        }
        LivingEntity living = (LivingEntity) entity;
        if (living.isSpectator() || !living.isPickable()) {
            return false;
        }
        if (living instanceof TameableEntity) {
            TameableEntity tameable = (TameableEntity) living;
            if (tameable.isTame() && tameable.getOwner() == getRidingPlayer()) {
                return false;
            }
        }
        return true;
    }

    /** Sets the target of the breath on fire; the dark dragon burns with purple flames. */
    protected void igniteBreathTarget(LivingEntity living) {
        PurpleFire.ignite(living);
    }

    /** Approximate mouth position in front of the dragon's head, used as the origin of the flame stream. */
    protected Vector3d getMouthPosition() {
        float renderScale = getRenderScale();
        float yaw = yRot * ((float) Math.PI / 180.0F);
        double forwardX = -MathHelper.sin(yaw);
        double forwardZ = MathHelper.cos(yaw);
        double forwardDist = 0.65D * renderScale + getBbWidth() * 0.45D;
        return new Vector3d(getX() + forwardX * forwardDist,
                getY() + getBbHeight() * 0.82D,
                getZ() + forwardZ * forwardDist);
    }

    /** Purple (dragon breath + portal) flame stream from the maw to the impact point, synced to all nearby clients. */
    protected void spawnBreathParticles(Vector3d hitPos) {
        if (!(level instanceof ServerWorld)) {
            return;
        }
        ServerWorld server = (ServerWorld) level;
        Vector3d head = getMouthPosition();
        Vector3d delta = hitPos.subtract(head);
        double dist = delta.length();
        if (dist < 0.05D) {
            return;
        }
        Vector3d dir = delta.scale(1.0D / dist);
        int steps = MathHelper.clamp((int) Math.ceil(dist / 1.2D), 1, 48);
        for (int i = 1; i <= steps; i++) {
            double along = dist * i / steps;
            Vector3d p = head.add(dir.scale(along));
            double spread = 0.06D + 0.10D * (along / dist);
            server.sendParticles(ParticleTypes.DRAGON_BREATH, p.x, p.y, p.z, 1, spread, spread, spread, 0.0D);
            if ((i & 1) == 0) {
                server.sendParticles(ParticleTypes.PORTAL, p.x, p.y, p.z, 1, 0.2D, 0.2D, 0.2D, 0.02D);
            }
        }
        server.sendParticles(ParticleTypes.DRAGON_BREATH, hitPos.x, hitPos.y, hitPos.z, 8, 0.3D, 0.3D, 0.3D, 0.03D);
        server.sendParticles(ParticleTypes.PORTAL, hitPos.x, hitPos.y, hitPos.z, 4, 0.35D, 0.35D, 0.35D, 0.06D);
    }

    /** Copy of MovementController#rotlerp (protected in vanilla). */
    private static float rotlerp(float current, float target, float maxDelta) {
        float delta = MathHelper.wrapDegrees(target - current);
        if (delta > maxDelta) {
            delta = maxDelta;
        }
        if (delta < -maxDelta) {
            delta = -maxDelta;
        }
        float result = current + delta;
        if (result < 0.0F) {
            result += 360.0F;
        } else if (result >= 360.0F) {
            result -= 360.0F;
        }
        return result;
    }

    /** 0 = child (stage 0), 1 = teen (stage 1), 2 = adult (stage 2+), matching Ice and Fire's icedragon sound sets. */
    protected int soundSet() {
        return stage <= 0 ? 0 : (stage == 1 ? 1 : 2);
    }

    /** Sound played every few ticks of active breath; the fire dragon uses its own sound event. */
    protected SoundEvent getBreathSound() {
        return InfectedDragonRegistry.DRAGON_BREATH.get();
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
        return stage >= ELDER_STAGE ? 0.7F : 0.4F;
    }

    @Override
    public float getVoicePitch() {
        if (stage >= ELDER_STAGE) {
            // The Elder Dragon reuses the adult voice set, pitched deeper and heavier.
            return 0.70F + random.nextFloat() * 0.08F;
        }
        return 0.95F + random.nextFloat() * 0.12F;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 170;
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT nbt) {
        super.addAdditionalSaveData(nbt);
        // Ice and Fire saves AGE_TICKS as AgeTicks; DragonStage is still written for old tools/backups.
        nbt.putInt("AgeTicks", ageTicks);
        nbt.putInt("DragonStage", stage);
        nbt.putBoolean("AgingDisabled", isAgingDisabled());
        nbt.putBoolean("Flying", isFlying());
        nbt.putBoolean("Hovering", isHovering());
        nbt.putInt("SpacebarTicks", spacebarTicks);
        nbt.putInt("BreedCooldown", breedCooldown);
        nbt.putInt("DragonArmor", entityData.get(DATA_ARMOR));
        nbt.putInt("Mutation", getMutation());
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        for (DragonArmorSlot slot : DragonArmorSlot.values()) {
            int tierIndex = getArmorTier(slot);
            if (tierIndex >= 0) {
                DragonArmorTier tier = DragonArmorTier.byIndex(tierIndex);
                if (tier != null) {
                    spawnAtLocation(new ItemStack(InfectedDragonRegistry.armorItem(tier, slot)), 0.5F);
                }
            }
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT nbt) {
        int previousStage = stage;
        super.readAdditionalSaveData(nbt);
        int loadedAge;
        if (nbt.contains("AgeTicks", 99)) {
            loadedAge = nbt.getInt("AgeTicks");
        } else {
            // Older saves only stored DragonStage: start that stage at day 0 of the stage.
            loadedAge = clampStage(nbt.getInt("DragonStage")) * DAYS_PER_STAGE * TICKS_PER_DAY;
        }
        // Wild dragons (including the tower hatchling) are always small; growth starts after taming.
        if (!isTame()) {
            loadedAge = 0;
        }
        setAgingDisabled(nbt.getBoolean("AgingDisabled"));
        setAgeInTicks(loadedAge);
        entityData.set(DATA_ARMOR, nbt.getInt("DragonArmor") & 0x3F);
        setMutation(nbt.getInt("Mutation"));
        applyArmorAttributes();
        // Vanilla read "Health" before the age raised the max health, so load the saved value again.
        // If the age was just raised on an existing dragon (e.g. /data merge), keep the full new health.
        boolean raisedExisting = stage > previousStage && tickCount > 0;
        if (nbt.contains("Health", 99) && !raisedExisting) {
            setHealth(nbt.getFloat("Health"));
        }
        if (getHealth() > getMaxHealth()) {
            setHealth(getMaxHealth());
        }
        setFlying(nbt.getBoolean("Flying"));
        setHovering(nbt.getBoolean("Hovering"));
        spacebarTicks = nbt.getInt("SpacebarTicks");
        breedCooldown = Math.max(0, nbt.getInt("BreedCooldown"));
        loveTicks = 0;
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
        // Every naturally spawned dragon (the single tower dragon, spawn eggs) starts as a hatchling.
        if (!isTame()) {
            setAgingDisabled(false);
            setAgeInTicks(0);
        }
        return super.finalizeSpawn(world, difficulty, reason, data, nbt);
    }
}
