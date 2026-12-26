package com.example.adamantium.demonlord;

import com.example.adamantium.AdamantiumMod;
import com.example.adamantium.Demon;
import com.example.adamantium.DemonEntity;
import com.example.adamantium.lore.Lore;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Demon Lord: the master of the dark arena. He fights in melee, throws demonic bolts,
 * raises up to three dark demons and three dark bats, and calls down a dark rain
 * that withers everyone caught in it.
 */
public class DemonLordEntity extends MonsterEntity {
    /** Ticks the lord spends rising from the ground when he first appears. */
    public static final int EMERGE_TICKS = 80;
    /** Duration of the "raise the dead" pose. */
    public static final int SUMMON_TIME = 46;
    /** Ticks from the start of the summon pose until the minions actually rise. */
    public static final int SUMMON_RELEASE = 24;
    /** How long the dark rain lasts, in ticks. */
    public static final int RAIN_TIME = 70;
    /** Dark rain cooldown: one minute. */
    public static final int RAIN_COOLDOWN = 1200;
    /** Half-size of the dark rain square and its damage radius. */
    public static final double RAIN_RADIUS = 4.0D;
    public static final int MAX_DEMONS = 3;
    public static final int MAX_BATS = 3;
    /** Second phase: below half health every ability comes back faster and bolts fly in threes. */
    public static final int ENRAGE_BOLT_COOLDOWN = 45;
    public static final int ENRAGE_SUMMON_COOLDOWN = 220;
    public static final int ENRAGE_RAIN_COOLDOWN = 700;
    /** Marks a creature as raised by this Lord: persistent data keys. */
    public static final String SUMMON_TAG = "DemonLordSummon";
    public static final String SUMMON_OWNER = "DemonLordOwner";

    private static final DataParameter<Integer> EMERGE =
            EntityDataManager.defineId(DemonLordEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> RAIN_X =
            EntityDataManager.defineId(DemonLordEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> RAIN_Y =
            EntityDataManager.defineId(DemonLordEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> RAIN_Z =
            EntityDataManager.defineId(DemonLordEntity.class, DataSerializers.INT);

    // 4 = melee swing, 5 = bolt cast, 6 = summon, 7 = dark rain
    private int attackTicks;
    private int castTicks;
    private int summonTicks;
    private int rainTicks;

    // server only
    private int summonCooldown = 100;
    private int summonDelay = -1;
    private int rangedCooldown = 60;
    private int rainCooldown = 260;
    /** Phases of a single bolt in flight. */
    private static final class Bolt {
        Vector3d pos;
        final Vector3d motion;
        int age;

        Bolt(Vector3d pos, Vector3d motion) {
            this.pos = pos;
            this.motion = motion;
        }
    }

    private final List<Bolt> bolts = new ArrayList<>();

    public DemonLordEntity(EntityType<? extends DemonLordEntity> type, World world) {
        super(type, world);
        xpReward = 120;
        maxUpStep = 1.0F;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 180.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.26D)
                .add(Attributes.ATTACK_DAMAGE, 13.0D)
                .add(Attributes.ARMOR, 8.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6D)
                .add(Attributes.FOLLOW_RANGE, 40.0D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new SwimGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true));
        goalSelector.addGoal(6, new WaterAvoidingRandomWalkingGoal(this, 0.8D));
        goalSelector.addGoal(7, new LookAtGoal(this, PlayerEntity.class, 12.0F));
        goalSelector.addGoal(8, new LookRandomlyGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(EMERGE, 0);
        entityData.define(RAIN_X, 0);
        entityData.define(RAIN_Y, 0);
        entityData.define(RAIN_Z, 0);
    }

    public int getEmerge() {
        return entityData.get(EMERGE);
    }

    public int getAttackTicks() {
        return attackTicks;
    }

    public int getCastTicks() {
        return castTicks;
    }

    public int getSummonTicks() {
        return summonTicks;
    }

    public int getRainTicks() {
        return rainTicks;
    }

    public static boolean isAlly(Entity entity) {
        return entity instanceof DemonLordEntity || entity instanceof DemonEntity || entity instanceof DarkBatEntity;
    }

    /** True for the Lord himself and for the creatures he raised; wild demons and bats are fair game. */
    private boolean isOwnAlly(Entity entity) {
        return entity == this || entity instanceof DemonLordEntity || isSummonOfMine(entity);
    }

    /** A creature counts as this Lord's minion only if it was raised by him and still bears his mark. */
    private boolean isSummonOfMine(Entity entity) {
        if (!(entity instanceof DemonEntity) && !(entity instanceof DarkBatEntity)) return false;
        CompoundNBT data = entity.getPersistentData();
        return data.getBoolean(SUMMON_TAG) && getUUID().toString().equals(data.getString(SUMMON_OWNER));
    }

    private void bindSummon(Entity summon) {
        CompoundNBT data = summon.getPersistentData();
        data.putBoolean(SUMMON_TAG, true);
        data.putString(SUMMON_OWNER, getUUID().toString());
    }

    /** Second phase: below half of his health the Lord fights in a frenzy. */
    public boolean isEnraged() {
        return getHealth() < getMaxHealth() * 0.5F;
    }

    // ------------------------------------------------------------------ emergence

    @Override
    public void tick() {
        super.tick();
        int emerge = getEmerge();
        if (level.isClientSide || emerge <= 0) return;
        ServerWorld world = (ServerWorld) level;
        if (emerge == EMERGE_TICKS) {
            playSound(DemonLordRegistry.LORD_SOUNDS.get(1).get(), 2.2F, 0.55F);
            playSound(SoundEvents.WITHER_SPAWN, 1.4F, 0.5F);
        }
        BlockState ground = world.getBlockState(blockPosition().below());
        if (!ground.isAir()) {
            world.sendParticles(new BlockParticleData(ParticleTypes.BLOCK, ground),
                    getX(), getY() + 0.1D, getZ(), 26, 1.0D, 0.08D, 1.0D, 0.12D);
        }
        world.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 0.4D, getZ(), 8, 0.9D, 0.3D, 0.9D, 0.02D);
        for (int i = 0; i < 6; i++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            double radius = 1.4D + random.nextDouble() * 1.2D;
            world.sendParticles(ParticleTypes.PORTAL,
                    getX() + Math.cos(angle) * radius, getY() + random.nextDouble() * 2.4D,
                    getZ() + Math.sin(angle) * radius, 2, 0.0D, 0.0D, 0.0D, 0.05D);
        }
        if (emerge % 10 == 0) playSound(SoundEvents.GRAVEL_BREAK, 1.4F, 0.5F);
        if (emerge == 1) {
            world.sendParticles(new RedstoneParticleData(0.85F, 0.2F, 1.0F, 1.6F),
                    getX(), getY() + 2.0D, getZ(), 70, 1.0D, 1.2D, 1.0D, 0.25D);
            world.sendParticles(ParticleTypes.SOUL, getX(), getY() + 2.2D, getZ(), 30, 0.7D, 1.0D, 0.7D, 0.08D);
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

    // ------------------------------------------------------------------ abilities

    @Override
    public void aiStep() {
        super.aiStep();
        if (attackTicks > 0) attackTicks--;
        if (castTicks > 0) castTicks--;
        if (summonTicks > 0) summonTicks--;
        if (rainTicks > 0) rainTicks--;
        if (level.isClientSide) return;

        ServerWorld world = (ServerWorld) level;

        if (summonCooldown > 0) summonCooldown--;
        if (rangedCooldown > 0) rangedCooldown--;
        if (rainCooldown > 0) rainCooldown--;

        if (!bolts.isEmpty()) moveBolts(world);

        if (summonDelay > 0) {
            summonDelay--;
            if (summonDelay == 0) releaseSummon(world);
        }

        if (summonTicks > 0) summonParticles(world);
        if (rainTicks > 0) tickRain(world);

        if (getEmerge() > 0) return;
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive()) return;
        double distance = distanceToSqr(target);

        // ranged attack: only when the target is not already in melee reach
        if (rangedCooldown <= 0 && bolts.isEmpty() && distance > 16.0D && distance <= 1600.0D && canSee(target)) {
            beginCast(target);
        }
        // summon minions while fewer than three of either kind are around
        if (summonCooldown <= 0 && summonDelay < 0 && summonTicks <= 0) {
            int demons = countAllies(world, DemonEntity.class);
            int bats = countAllies(world, DarkBatEntity.class);
            if (demons < MAX_DEMONS || bats < MAX_BATS) beginSummon(world);
        }
        // dark rain
        if (rainCooldown <= 0 && rainTicks <= 0 && distance <= 24.0D * 24.0D && canSee(target)) {
            beginRain(world, target);
        }
    }

    /** Counts only the living minions that were raised by this Lord. */
    private <T extends LivingEntity> int countAllies(ServerWorld world, Class<T> kind) {
        return world.getEntitiesOfClass(kind, getBoundingBox().inflate(40.0D, 20.0D, 40.0D),
                e -> e.isAlive() && isSummonOfMine(e)).size();
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        attackTicks = 14;
        level.broadcastEntityEvent(this, (byte) 4);
        playSound(DemonLordRegistry.LORD_SOUNDS.get(4).get(), 1.0F, 0.75F);
        boolean hit = super.doHurtTarget(target);
        if (hit) {
            target.setDeltaMovement(target.getDeltaMovement().add(0.0D, 0.28D, 0.0D));
        }
        return hit;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void handleEntityEvent(byte id) {
        if (id == 4) attackTicks = 14;
        else if (id == 5) castTicks = 24;
        else if (id == 6) summonTicks = SUMMON_TIME;
        else if (id == 7) rainTicks = RAIN_TIME;
        else super.handleEntityEvent(id);
    }

    // ------------------------------------------------------------------ ranged bolt

    private void beginCast(LivingEntity target) {
        boolean rage = isEnraged();
        castTicks = 24;
        level.broadcastEntityEvent(this, (byte) 5);
        playSound(DemonLordRegistry.LORD_SOUNDS.get(4).get(), 1.2F, rage ? 1.62F : 1.5F);
        playSound(SoundEvents.BLAZE_SHOOT, 1.0F, 0.55F);
        Vector3d from = position().add(0.0D, 2.15D, 0.0D);
        Vector3d aim = target.position().add(0.0D, target.getBbHeight() * 0.55D, 0.0D);
        Vector3d base = aim.subtract(from).normalize().scale(0.8D);
        bolts.clear();
        if (rage) {
            // triple volley: one bolt straight ahead and two fanned out to the sides
            for (int i = -1; i <= 1; i++) {
                double angle = Math.toRadians(i * 14.0D);
                double cx = base.x * Math.cos(angle) + base.z * Math.sin(angle);
                double cz = -base.x * Math.sin(angle) + base.z * Math.cos(angle);
                bolts.add(new Bolt(from, new Vector3d(cx, base.y, cz)));
            }
        } else {
            bolts.add(new Bolt(from, base));
        }
        rangedCooldown = rage ? ENRAGE_BOLT_COOLDOWN : 75;
    }

    private void moveBolts(ServerWorld world) {
        Iterator<Bolt> it = bolts.iterator();
        while (it.hasNext()) {
            if (!advanceBolt(world, it.next())) it.remove();
        }
    }

    /** Moves one bolt a step; returns false once it hit something or expired. */
    private boolean advanceBolt(ServerWorld world, Bolt bolt) {
        // wait for the hand to thrust forward before the bolt leaves
        if (++bolt.age < 10) return true;
        bolt.pos = bolt.pos.add(bolt.motion);
        world.sendParticles(new RedstoneParticleData(0.72F, 0.16F, 0.95F, 2.0F),
                bolt.pos.x, bolt.pos.y, bolt.pos.z, 8, 0.14, 0.14, 0.14, 0.0);
        world.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, bolt.pos.x, bolt.pos.y, bolt.pos.z, 2,
                0.08, 0.08, 0.08, 0.01);
        AxisAlignedBB area = new AxisAlignedBB(bolt.pos.x - 0.7, bolt.pos.y - 0.7, bolt.pos.z - 0.7,
                bolt.pos.x + 0.7, bolt.pos.y + 0.7, bolt.pos.z + 0.7);
        for (LivingEntity hit : world.getEntitiesOfClass(LivingEntity.class, area,
                e -> e != this && !isOwnAlly(e) && e.isAlive())) {
            hit.hurt(DamageSource.indirectMagic(this, this), 6.0F);
            burstBolt(world, bolt);
            return false;
        }
        if (bolt.age > 60 || world.getBlockState(new BlockPos(bolt.pos)).getMaterial().isSolid()) {
            burstBolt(world, bolt);
            return false;
        }
        return true;
    }

    private void burstBolt(ServerWorld world, Bolt bolt) {
        world.sendParticles(new RedstoneParticleData(0.85F, 0.25F, 1.0F, 1.5F),
                bolt.pos.x, bolt.pos.y, bolt.pos.z, 24, 0.4, 0.4, 0.4, 0.02);
        world.sendParticles(ParticleTypes.SOUL, bolt.pos.x, bolt.pos.y, bolt.pos.z, 8, 0.3, 0.3, 0.3, 0.05);
    }

    // ------------------------------------------------------------------ summoning

    private void beginSummon(ServerWorld world) {
        summonTicks = SUMMON_TIME;
        summonDelay = SUMMON_RELEASE;
        summonCooldown = isEnraged() ? ENRAGE_SUMMON_COOLDOWN : 360;
        level.broadcastEntityEvent(this, (byte) 6);
        playSound(DemonLordRegistry.LORD_SOUNDS.get(1).get(), 1.6F, 0.72F);
        getNavigation().stop();
    }

    /** Swirling purple energy that gathers around the raised arms. */
    private void summonParticles(ServerWorld world) {
        double progress = 1.0D - summonTicks / (double) SUMMON_TIME;
        for (int i = 0; i < 3; i++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            double radius = 2.4D * (1.0D - progress * 0.55D) + random.nextDouble() * 0.4D;
            double y = 0.3D + random.nextDouble() * 2.6D;
            world.sendParticles(ParticleTypes.PORTAL,
                    getX() + Math.cos(angle) * radius, getY() + y, getZ() + Math.sin(angle) * radius,
                    1, 0.0D, 0.0D, 0.0D, 0.02D);
        }
        if (summonTicks % 6 == 0) {
            world.sendParticles(ParticleTypes.SOUL, getX(), getY() + 2.2D, getZ(), 6, 0.5D, 0.5D, 0.5D, 0.03D);
        }
        if (summonTicks == SUMMON_RELEASE) {
            world.sendParticles(new RedstoneParticleData(0.75F, 0.2F, 1.0F, 1.5F),
                    getX(), getY() + 1.2D, getZ(), 50, 0.8D, 1.0D, 0.8D, 0.25D);
        }
    }

    private void releaseSummon(ServerWorld world) {
        int needDemons = MAX_DEMONS - countAllies(world, DemonEntity.class);
        int needBats = MAX_BATS - countAllies(world, DarkBatEntity.class);

        for (int i = 0; i < needDemons; i++) {
            // spread the three demons around the lord, starting behind-left
            double angle = Math.toRadians(200.0D + i * 55.0D + random.nextInt(20) - 10);
            double x = getX() + Math.cos(angle) * 2.6D;
            double z = getZ() + Math.sin(angle) * 2.6D;
            BlockPos pos = groundPos(world, MathHelper.floor(x), MathHelper.floor(getY()), MathHelper.floor(z));
            DemonEntity demon = Demon.TYPE.get().create(world);
            if (demon == null) continue;
            demon.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, random.nextFloat() * 360.0F, 0.0F);
            // finalizeSpawn sets the emerge timer, so every demon rises from the ground
            demon.finalizeSpawn(world, world.getCurrentDifficultyAt(pos), SpawnReason.MOB_SUMMONED, null, null);
            bindSummon(demon);
            world.addFreshEntityWithPassengers(demon);
            world.sendParticles(ParticleTypes.PORTAL, pos.getX() + 0.5D, pos.getY() + 0.6D, pos.getZ() + 0.5D,
                    24, 0.3D, 0.6D, 0.3D, 0.15D);
        }

        for (int i = 0; i < needBats; i++) {
            double angle = Math.toRadians(30.0D + i * 100.0D + random.nextInt(20) - 10);
            double x = getX() + Math.cos(angle) * 2.2D;
            double z = getZ() + Math.sin(angle) * 2.2D;
            double y = getY() + 2.4D + i * 0.35D;
            BlockPos pos = new BlockPos(x, y, z);
            DarkBatEntity bat = DemonLordRegistry.BAT.get().create(world);
            if (bat == null) continue;
            bat.moveTo(x, y, z, random.nextFloat() * 360.0F, 0.0F);
            bat.finalizeSpawn(world, world.getCurrentDifficultyAt(pos), SpawnReason.MOB_SUMMONED, null, null);
            bindSummon(bat);
            world.addFreshEntityWithPassengers(bat);
            world.sendParticles(ParticleTypes.PORTAL, x, y, z, 16, 0.3D, 0.3D, 0.3D, 0.12D);
        }
    }

    /** Nearest standable position at or below the given height (up to five blocks down). */
    private static BlockPos groundPos(ServerWorld world, int x, int y, int z) {
        BlockPos.Mutable pos = new BlockPos.Mutable(x, y, z);
        for (int i = 0; i <= 5; i++) {
            BlockPos below = pos.below();
            if (world.getBlockState(pos).getMaterial().isReplaceable()
                    && world.getBlockState(below).getMaterial().isSolid()) {
                return pos.immutable();
            }
            pos.move(0, -1, 0);
        }
        return new BlockPos(x, y, z);
    }

    // ------------------------------------------------------------------ dark rain

    private void beginRain(ServerWorld world, LivingEntity target) {
        BlockPos rainPos = target.blockPosition();
        entityData.set(RAIN_X, rainPos.getX());
        entityData.set(RAIN_Y, rainPos.getY());
        entityData.set(RAIN_Z, rainPos.getZ());
        rainTicks = RAIN_TIME;
        rainCooldown = isEnraged() ? ENRAGE_RAIN_COOLDOWN : RAIN_COOLDOWN;
        level.broadcastEntityEvent(this, (byte) 7);
        playSound(DemonLordRegistry.LORD_SOUNDS.get(1).get(), 1.7F, 0.55F);
        world.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.LIGHTNING_BOLT_THUNDER, SoundCategory.HOSTILE, 0.7F, 0.6F);
        getNavigation().stop();
    }

    private void tickRain(ServerWorld world) {
        double cx = entityData.get(RAIN_X) + 0.5D;
        double cy = entityData.get(RAIN_Y);
        double cz = entityData.get(RAIN_Z) + 0.5D;

        // falling black tears: the visible "dark rain" over the 8x8 area
        for (int i = 0; i < 22; i++) {
            double ox = (random.nextDouble() - 0.5D) * (RAIN_RADIUS * 2.0D + 0.5D);
            double oz = (random.nextDouble() - 0.5D) * (RAIN_RADIUS * 2.0D + 0.5D);
            double oy = 7.0D + random.nextDouble() * 4.0D;
            world.sendParticles(ParticleTypes.FALLING_OBSIDIAN_TEAR, cx + ox, cy + oy, cz + oz,
                    1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        if (rainTicks % 4 == 0) {
            world.sendParticles(ParticleTypes.SMOKE, cx, cy + 0.15D, cz, 26, RAIN_RADIUS, 0.1D, RAIN_RADIUS, 0.01D);
        }
        if (rainTicks % 10 == 0 && rainTicks != RAIN_TIME) {
            AxisAlignedBB area = new AxisAlignedBB(cx - RAIN_RADIUS, cy - 1.0D, cz - RAIN_RADIUS,
                    cx + RAIN_RADIUS, cy + 9.0D, cz + RAIN_RADIUS);
            List<LivingEntity> victims = world.getEntitiesOfClass(LivingEntity.class, area,
                    e -> e.isAlive() && !isOwnAlly(e));
            for (LivingEntity victim : victims) {
                victim.addEffect(new EffectInstance(Effects.WITHER, 60, 0));
                victim.hurt(DamageSource.indirectMagic(this, this), 1.0F);
            }
            if (!victims.isEmpty()) {
                world.sendParticles(ParticleTypes.SOUL, cx, cy + 1.0D, cz, 10, RAIN_RADIUS * 0.7D, 0.6D,
                        RAIN_RADIUS * 0.7D, 0.03D);
            }
        }
    }

    // ------------------------------------------------------------------ death

    @Override
    public void die(DamageSource source) {
        if (!level.isClientSide) {
            ServerWorld world = (ServerWorld) level;
            dispelSummons(world);
            awardFinale(world);
            world.sendParticles(new RedstoneParticleData(0.8F, 0.2F, 1.0F, 1.6F),
                    getX(), getY() + 1.4D, getZ(), 90, 1.0D, 1.4D, 1.0D, 0.35D);
            world.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1.0D, getZ(), 30, 0.8D, 1.0D, 0.8D, 0.05D);
        }
        super.die(source);
    }

    /** Every creature raised by the Lord crumbles into smoke and portal sparks the moment he falls. */
    private void dispelSummons(ServerWorld world) {
        List<Entity> minions = world.getEntitiesOfClass(Entity.class, getBoundingBox().inflate(128.0D),
                this::isSummonOfMine);
        for (Entity minion : minions) {
            double y = minion.getY() + minion.getBbHeight() * 0.5D;
            world.sendParticles(ParticleTypes.LARGE_SMOKE, minion.getX(), y, minion.getZ(),
                    26, 0.4D, 0.5D, 0.4D, 0.04D);
            world.sendParticles(ParticleTypes.PORTAL, minion.getX(), y, minion.getZ(),
                    24, 0.4D, 0.6D, 0.4D, 0.2D);
            world.sendParticles(ParticleTypes.SOUL, minion.getX(), y, minion.getZ(),
                    10, 0.3D, 0.5D, 0.3D, 0.05D);
            minion.remove();
        }
    }

    /** Everyone who stood within 64 blocks of the fallen Lord unlocks the closing page of the Chronicle. */
    private void awardFinale(ServerWorld world) {
        for (ServerPlayerEntity player : world.players()) {
            if (player.distanceToSqr(this) <= 64.0D * 64.0D) {
                Lore.discoverFinale(player);
            }
        }
    }

    // ------------------------------------------------------------------ saved data

    @Override
    public void addAdditionalSaveData(CompoundNBT nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putInt("SummonCooldown", summonCooldown);
        nbt.putInt("RangedCooldown", rangedCooldown);
        nbt.putInt("RainCooldown", rainCooldown);
        nbt.putInt("Emerge", getEmerge());
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT nbt) {
        super.readAdditionalSaveData(nbt);
        summonCooldown = nbt.getInt("SummonCooldown");
        rangedCooldown = nbt.getInt("RangedCooldown");
        rainCooldown = nbt.getInt("RainCooldown");
        entityData.set(EMERGE, nbt.getInt("Emerge"));
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return DemonLordRegistry.LORD_SOUNDS.get(0).get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return DemonLordRegistry.LORD_SOUNDS.get(2).get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return DemonLordRegistry.LORD_SOUNDS.get(3).get();
    }

    @Override
    protected float getSoundVolume() {
        return 1.2F;
    }

    @Override
    public float getVoicePitch() {
        return 0.72F + random.nextFloat() * 0.1F;
    }

    @Override
    protected ResourceLocation getDefaultLootTable() {
        return new ResourceLocation(AdamantiumMod.MOD_ID, "entities/demon_lord");
    }

    @Override
    protected boolean shouldDespawnInPeaceful() {
        return false;
    }

    @Nullable
    @Override
    public ILivingEntityData finalizeSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason,
                                           @Nullable ILivingEntityData data, @Nullable CompoundNBT nbt) {
        // the lord always makes a grand entrance, whether from an egg or from his arena
        entityData.set(EMERGE, EMERGE_TICKS);
        if (reason == SpawnReason.SPAWN_EGG) {
            rangedCooldown = 20;
        }
        return super.finalizeSpawn(world, difficulty, reason, data, nbt);
    }
}
