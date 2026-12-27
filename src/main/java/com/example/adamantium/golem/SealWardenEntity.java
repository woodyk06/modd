package com.example.adamantium.golem;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.fml.RegistryObject;

/**
 * The Seal Warden: the knight of the seal, standing watch in the passage under the old city.
 * He fights in three distances:
 * <ul>
 *   <li>up close he roots himself and gathers the seal's power for a moment before loosing a
 *       shockwave that hurls back, slows and burns everyone around him;</li>
 *   <li>at mid range he marks a circle around the player and brings the seal down on it after a
 *       telegraph of spark rings and cracking stone;</li>
 *   <li>at long range he raises the Sealbreaker and fires a bolt of amber light.</li>
 * </ul>
 * Once he is down to half health he calls two cave guardians out of the floor to guard him; they
 * crumble with him when he falls.
 */
public class SealWardenEntity extends GolemEntity {
    protected static final float[] AMBER = {1.0F, 0.72F, 0.25F};

    protected static final int PULSE_WINDUP = 26;
    protected static final float FIRST_CRY = 0.5F;
    protected static final int CRY_TIME = 40;
    protected static final int CRY_RELEASE = 18;
    protected static final int MAX_SUMMONS = 2;
    protected static final int SLAM_TIME = 32;
    protected static final double SLAM_RADIUS = 4.2D;
    protected static final float SLAM_DAMAGE = 12.0F;
    public static final String SUMMON_TAG = "SealWardenSummon";
    public static final String SUMMON_OWNER = "SealWardenOwner";

    private int pulseTicks;
    private int pulseCooldown = 60;
    private final Set<UUID> pulseHits = new HashSet<>();

    private int cryStage;
    private int summonTicks;
    private int cryDelay = -1;

    private int boltCooldown = 40;
    private Vector3d bolt;
    private Vector3d boltMotion;
    private int boltAge;

    private int slamTicks;
    private int slamCooldown = 90;
    private Vector3d slamCenter;

    public SealWardenEntity(EntityType<? extends SealWardenEntity> type, World world) {
        super(type, world);
        xpReward = 50;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 140D)
                .add(Attributes.MOVEMENT_SPEED, 0.32D)
                .add(Attributes.ATTACK_DAMAGE, 14D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9D)
                .add(Attributes.ARMOR, 12D)
                .add(Attributes.FOLLOW_RANGE, 28.0D);
    }

    /** Sound set of this knight, in the order ambient, step, hurt, death, attack. */
    protected List<RegistryObject<SoundEvent>> soundSet() {
        return GolemRegistry.WARDEN_SOUNDS;
    }

    @Override
    protected SoundEvent sound(int kind) {
        return soundSet().get(kind).get();
    }

    /** Colour of the seal's sparks and bolt: amber for the Warden, overridden by the Sentinel. */
    protected float[] glow() {
        return AMBER;
    }

    protected double pulseRadius() {
        return 5.0D;
    }

    protected float pulseDamage() {
        return 9.0F;
    }

    protected float boltDamage() {
        return 10.0F;
    }

    protected float slamDamage() {
        return SLAM_DAMAGE;
    }

    protected int maxSummons() {
        return MAX_SUMMONS;
    }

    public int getPulseTicks() {
        return pulseTicks;
    }

    @Override
    public float getVoicePitch() {
        return 0.8F + random.nextFloat() * 0.1F;
    }

    @Override
    public void aiStep() {
        boolean rooted = !level.isClientSide && (pulseTicks > 0 || summonTicks > 0 || slamTicks > 0);
        double holdX = getX();
        double holdZ = getZ();
        super.aiStep();
        if (rooted) {
            // the warden plants his feet while he gathers the seal's power
            setPos(holdX, getY(), holdZ);
            Vector3d velocity = getDeltaMovement();
            setDeltaMovement(0.0D, velocity.y, 0.0D);
        }
        if (level.isClientSide || !isAlive()) return;
        ServerWorld world = (ServerWorld) level;

        if (bolt != null) moveBolt(world);
        if (pulseCooldown > 0) pulseCooldown--;
        if (boltCooldown > 0) boltCooldown--;
        if (slamCooldown > 0) slamCooldown--;

        // second phase: at half health the warden calls two guardians out of the floor
        if (cryStage == 0 && summonTicks <= 0 && getHealth() / getMaxHealth() <= FIRST_CRY) {
            beginCry(world);
        }

        if (pulseTicks > 0) {
            tickPulse(world);
            return;
        }
        if (summonTicks > 0) {
            tickCry(world);
            return;
        }
        if (cryDelay >= 0 && --cryDelay == 0) releaseSummon(world);
        if (slamTicks > 0) {
            tickSlam(world);
            return;
        }

        LivingEntity target = getTarget();
        if (target == null || !target.isAlive()) return;
        double distanceSq = distanceToSqr(target);
        boolean visible = canSee(target);

        // 1. shockwave up close
        if (pulseCooldown <= 0 && visible && distanceSq <= pulseRadius() * pulseRadius()) {
            beginPulse(world);
            return;
        }
        // 2. seal slam at mid range
        if (slamCooldown <= 0 && visible && distanceSq <= 225.0D) {
            beginSlam(world, target);
            return;
        }
        // 3. amber bolt at long range or when the target is out of reach
        if (boltCooldown <= 0 && bolt == null && visible && distanceSq <= 900.0D
                && (distanceSq > 20.0D || Math.abs(target.getY() - getY()) > 3.0D)) {
            throwBolt(target);
        }
    }

    // ------------------------------------------------------------------ pulse shockwave

    private void beginPulse(ServerWorld world) {
        pulseTicks = PULSE_WINDUP;
        pulseHits.clear();
        throwTicks = 20;
        level.broadcastEntityEvent(this, (byte) 5); // reuse the raised-arms pose of the golems
        playSound(soundSet().get(4).get(), 0.9F, 0.7F);
        world.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_ACTIVATE, SoundCategory.HOSTILE, 0.7F, 0.6F);
        getNavigation().stop();
    }

    private void tickPulse(ServerWorld world) {
        pulseTicks--;
        float[] glow = glow();
        double progress = 1.0D - pulseTicks / (double) PULSE_WINDUP;
        double maxRadius = pulseRadius();
        double radius = maxRadius * (0.35D + 0.65D * progress);
        // the ring of sparks closes on the warden, showing exactly where the shockwave will land
        for (int i = 0; i < 12; i++) {
            double angle = Math.PI * 2.0D * i / 12.0D + progress * 1.2D;
            world.sendParticles(new RedstoneParticleData(glow[0], glow[1], glow[2], 1.4F),
                    getX() + Math.cos(angle) * radius, getY() + 0.25D + progress * 1.2D, getZ() + Math.sin(angle) * radius,
                    1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        if (pulseTicks % 6 == 0) {
            playSound(SoundEvents.BEACON_AMBIENT, 0.6F, (float) (0.6D + progress * 0.5D));
        }
        if (pulseTicks > 0) return;

        // release: everything around the warden is thrown back, slowed and burned
        for (LivingEntity hit : world.getEntitiesOfClass(LivingEntity.class,
                getBoundingBox().inflate(maxRadius, 3.0D, maxRadius),
                e -> e.isAlive() && e != this && !(e instanceof GolemEntity)
                        && e.distanceToSqr(this) <= maxRadius * maxRadius)) {
            if (!pulseHits.add(hit.getUUID())) continue;
            Vector3d push = hit.position().subtract(position());
            push = new Vector3d(push.x, 0.0D, push.z);
            if (push.lengthSqr() < 0.01D) push = new Vector3d(MathHelper.sin(yRot * 0.017453292F), 0.0D,
                    -MathHelper.cos(yRot * 0.017453292F));
            push = push.normalize();
            if (hit.hurt(DamageSource.mobAttack(this), pulseDamage())) {
                hit.setDeltaMovement(hit.getDeltaMovement().add(push.x * 0.8D, 0.42D, push.z * 0.8D));
                hit.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 60, 0));
                hit.addEffect(new EffectInstance(Effects.WEAKNESS, 80, 0));
            }
        }
        world.sendParticles(new RedstoneParticleData(glow[0], glow[1], glow[2], 1.6F),
                getX(), getY() + 0.8D, getZ(), 80, maxRadius * 0.7D, 0.35D, maxRadius * 0.7D, 0.06D);
        world.sendParticles(ParticleTypes.CRIT, getX(), getY() + 0.8D, getZ(),
                40, maxRadius * 0.6D, 0.3D, maxRadius * 0.6D, 0.25D);
        world.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE, SoundCategory.HOSTILE, 1.0F, 0.7F);
        playSound(soundSet().get(4).get(), 1.0F, 0.55F);
        pulseCooldown = cryStage > 0 ? 75 : 95;
    }

    // ------------------------------------------------------------------ sealing cry and summons

    private void beginCry(ServerWorld world) {
        cryStage = 1;
        summonTicks = CRY_TIME;
        cryDelay = CRY_RELEASE;
        throwTicks = 20;
        level.broadcastEntityEvent(this, (byte) 5);
        getNavigation().stop();
        playSound(soundSet().get(0).get(), 1.8F, 0.6F);
        world.playSound(null, getX(), getY(), getZ(), SoundEvents.EVOKER_PREPARE_SUMMON, SoundCategory.HOSTILE,
                1.6F, 0.55F);
    }

    private void tickCry(ServerWorld world) {
        summonTicks--;
        float[] glow = glow();
        double progress = 1.0D - summonTicks / (double) CRY_TIME;
        // rings of light run along the ground out from the warden's feet
        double radius = 0.8D + progress * 4.6D;
        for (int i = 0; i < 14; i++) {
            double angle = Math.PI * 2.0D * i / 14.0D + progress * 2.0D;
            world.sendParticles(new RedstoneParticleData(glow[0], glow[1], glow[2], 1.6F),
                    getX() + Math.cos(angle) * radius, getY() + 0.15D, getZ() + Math.sin(angle) * radius,
                    1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        world.sendParticles(ParticleTypes.CRIT, getX(), getY() + 1.5D, getZ(), 3, 0.4D, 0.6D, 0.4D, 0.02D);
        if (summonTicks == CRY_RELEASE) {
            world.sendParticles(new RedstoneParticleData(glow[0], glow[1], glow[2], 1.5F),
                    getX(), getY() + 0.8D, getZ(), 50, 1.2D, 0.4D, 1.2D, 0.2D);
        }
    }

    private void releaseSummon(ServerWorld world) {
        cryDelay = -1;
        float[] glow = glow();
        int alive = countSummons(world);
        int need = Math.min(2, maxSummons() - alive);
        for (int i = 0; i < need; i++) {
            double angle = Math.toRadians(140.0D + i * 150.0D + random.nextInt(30) - 15);
            int x = (int) Math.floor(getX() + Math.cos(angle) * 3.6D);
            int z = (int) Math.floor(getZ() + Math.sin(angle) * 3.6D);
            BlockPos pos = groundPos(world, x, (int) Math.floor(getY()), z);
            CaveGuardianEntity guardian = GolemRegistry.GUARDIAN.get().create(world);
            if (guardian == null) continue;
            guardian.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, random.nextFloat() * 360.0F, 0.0F);
            guardian.finalizeSpawn(world, world.getCurrentDifficultyAt(pos), SpawnReason.MOB_SUMMONED, null, null);
            bindSummon(guardian);
            world.addFreshEntityWithPassengers(guardian);
            world.sendParticles(new RedstoneParticleData(glow[0], glow[1], glow[2], 1.5F),
                    pos.getX() + 0.5D, pos.getY() + 0.6D, pos.getZ() + 0.5D, 26, 0.35D, 0.7D, 0.35D, 0.12D);
            world.sendParticles(ParticleTypes.CRIT, pos.getX() + 0.5D, pos.getY() + 0.8D, pos.getZ() + 0.5D,
                    10, 0.25D, 0.5D, 0.25D, 0.05D);
        }
    }

    private static BlockPos groundPos(ServerWorld world, int x, int y, int z) {
        BlockPos.Mutable pos = new BlockPos.Mutable(x, y, z);
        for (int i = 0; i <= 6; i++) {
            BlockPos below = pos.below();
            if (world.getBlockState(pos).getMaterial().isReplaceable()
                    && world.getBlockState(below).getMaterial().isSolid()) {
                return pos.immutable();
            }
            pos.move(0, -1, 0);
        }
        return new BlockPos(x, y, z);
    }

    private boolean isSummonOfMine(Entity entity) {
        if (!(entity instanceof CaveGuardianEntity)) return false;
        CompoundNBT data = entity.getPersistentData();
        return data.getBoolean(SUMMON_TAG) && getUUID().toString().equals(data.getString(SUMMON_OWNER));
    }

    private void bindSummon(Entity summon) {
        CompoundNBT data = summon.getPersistentData();
        data.putBoolean(SUMMON_TAG, true);
        data.putString(SUMMON_OWNER, getUUID().toString());
    }

    private int countSummons(ServerWorld world) {
        return world.getEntitiesOfClass(CaveGuardianEntity.class, getBoundingBox().inflate(48.0D),
                e -> e.isAlive() && isSummonOfMine(e)).size();
    }

    // ------------------------------------------------------------------ seal slam

    private void beginSlam(ServerWorld world, LivingEntity target) {
        slamCenter = target.position();
        slamTicks = SLAM_TIME;
        throwTicks = 20;
        level.broadcastEntityEvent(this, (byte) 5);
        getNavigation().stop();
        playSound(soundSet().get(4).get(), 1.1F, 0.6F);
        world.playSound(null, slamCenter.x, slamCenter.y, slamCenter.z,
                SoundEvents.BEACON_AMBIENT, SoundCategory.HOSTILE, 1.2F, 0.5F);
    }

    private void tickSlam(ServerWorld world) {
        slamTicks--;
        float[] glow = glow();
        double progress = 1.0D - slamTicks / (double) SLAM_TIME;
        // the circle on the ground shrinks towards the centre: the closer it closes, the sooner it bursts
        double radius = SLAM_RADIUS * (1.0D - progress * 0.35D);
        for (int i = 0; i < 20; i++) {
            double angle = Math.PI * 2.0D * i / 20.0D + progress * 0.8D;
            world.sendParticles(new RedstoneParticleData(glow[0], glow[1], glow[2], 1.6F),
                    slamCenter.x + Math.cos(angle) * radius, slamCenter.y + 0.1D,
                    slamCenter.z + Math.sin(angle) * radius, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        if (slamTicks % 4 == 0) {
            world.sendParticles(ParticleTypes.CRIT, slamCenter.x, slamCenter.y + 0.3D, slamCenter.z,
                    10, SLAM_RADIUS * 0.6D, 0.1D, SLAM_RADIUS * 0.6D, 0.0D);
        }
        if (slamTicks % 8 == 0) {
            playSound(soundSet().get(0).get(), 0.8F, 0.7F + (float) progress * 0.5F);
        }
        if (slamTicks > 0) return;

        // release: the seal cracks the floor inside the circle
        AxisAlignedBB area = new AxisAlignedBB(slamCenter.x - SLAM_RADIUS, slamCenter.y - 2.0D,
                slamCenter.z - SLAM_RADIUS, slamCenter.x + SLAM_RADIUS, slamCenter.y + 5.0D,
                slamCenter.z + SLAM_RADIUS);
        List<LivingEntity> victims = world.getEntitiesOfClass(LivingEntity.class, area,
                e -> e.isAlive() && e != this && !(e instanceof GolemEntity)
                        && e.position().distanceToSqr(slamCenter.x, slamCenter.y, slamCenter.z)
                        <= SLAM_RADIUS * SLAM_RADIUS + 0.5D);
        for (LivingEntity victim : victims) {
            if (victim.hurt(DamageSource.mobAttack(this), slamDamage())) {
                victim.setDeltaMovement(victim.getDeltaMovement().add(0.0D, 0.6D, 0.0D));
                victim.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 60, 0));
            }
        }
        world.sendParticles(new RedstoneParticleData(glow[0], glow[1], glow[2], 1.6F),
                slamCenter.x, slamCenter.y + 0.4D, slamCenter.z, 90, SLAM_RADIUS * 0.55D, 0.25D,
                SLAM_RADIUS * 0.55D, 0.09D);
        world.sendParticles(ParticleTypes.CRIT, slamCenter.x, slamCenter.y + 0.5D, slamCenter.z,
                50, SLAM_RADIUS * 0.5D, 0.25D, SLAM_RADIUS * 0.5D, 0.3D);
        world.playSound(null, slamCenter.x, slamCenter.y, slamCenter.z,
                SoundEvents.STONE_BREAK, SoundCategory.HOSTILE, 1.5F, 0.5F);
        world.playSound(null, slamCenter.x, slamCenter.y, slamCenter.z,
                SoundEvents.GENERIC_EXPLODE, SoundCategory.HOSTILE, 1.0F, 0.75F);
        playSound(soundSet().get(4).get(), 1.3F, 0.55F);
        slamCenter = null;
        slamCooldown = cryStage > 0 ? 120 : 150;
    }

    // ------------------------------------------------------------------ amber bolt

    private void throwBolt(LivingEntity target) {
        throwTicks = 20;
        level.broadcastEntityEvent(this, (byte) 5);
        playSound(soundSet().get(4).get(), 1.0F, 0.65F);
        playSound(GolemRegistry.THROW.get(), 1.0F, 0.85F);
        Vector3d from = position().add(0.0D, 2.6D, 0.0D);
        Vector3d aim = target.position().add(0.0D, target.getBbHeight() * 0.6D, 0.0D);
        bolt = from;
        boltMotion = aim.subtract(from).normalize().scale(0.8D);
        boltAge = 0;
        boltCooldown = 70;
    }

    private void moveBolt(ServerWorld world) {
        // wait for the arm to swing before the bolt leaves
        if (++boltAge < 8) return;
        float[] glow = glow();
        bolt = bolt.add(boltMotion);
        world.sendParticles(new RedstoneParticleData(glow[0], glow[1], glow[2], 2.0F), bolt.x, bolt.y, bolt.z,
                8, 0.15, 0.15, 0.15, 0.0);
        world.sendParticles(ParticleTypes.CRIT, bolt.x, bolt.y, bolt.z, 2, 0.08, 0.08, 0.08, 0.01);
        AxisAlignedBB area = new AxisAlignedBB(bolt.x - 0.6, bolt.y - 0.6, bolt.z - 0.6,
                bolt.x + 0.6, bolt.y + 0.6, bolt.z + 0.6);
        for (LivingEntity hit : world.getEntitiesOfClass(LivingEntity.class, area,
                e -> e != this && !(e instanceof GolemEntity) && e.isAlive())) {
            if (hit.hurt(DamageSource.mobAttack(this), boltDamage())) {
                hit.setDeltaMovement(hit.getDeltaMovement().add(0.0D, 0.25D, 0.0D));
            }
            burst(world);
            return;
        }
        if (boltAge > 50 || world.getBlockState(new BlockPos(bolt)).getMaterial().isSolid()) burst(world);
    }

    private void burst(ServerWorld world) {
        float[] glow = glow();
        world.sendParticles(new RedstoneParticleData(glow[0], glow[1], glow[2], 1.5F), bolt.x, bolt.y, bolt.z,
                30, 0.5, 0.5, 0.5, 0.0);
        bolt = null;
    }

    // ------------------------------------------------------------------ death and saved data

    @Override
    public void die(DamageSource source) {
        if (!level.isClientSide) {
            ServerWorld world = (ServerWorld) level;
            // every guardian raised by the cry crumbles with its master
            for (Entity minion : world.getEntitiesOfClass(Entity.class, getBoundingBox().inflate(64.0D),
                    this::isSummonOfMine)) {
                double y = minion.getY() + minion.getBbHeight() * 0.5D;
                world.sendParticles(ParticleTypes.CRIT, minion.getX(), y, minion.getZ(),
                        18, 0.35D, 0.5D, 0.35D, 0.06D);
                world.sendParticles(new RedstoneParticleData(glow()[0], glow()[1], glow()[2], 1.4F),
                        minion.getX(), y, minion.getZ(), 26, 0.4D, 0.5D, 0.4D, 0.08D);
                minion.remove();
            }
        }
        super.die(source);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        // the maul stays still while he is gathering the pulse, the cry or the slam
        if (pulseTicks > 0 || summonTicks > 0 || slamTicks > 0) return false;
        return super.doHurtTarget(target);
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putInt("WardenPulseTicks", pulseTicks);
        nbt.putInt("WardenPulseCooldown", pulseCooldown);
        nbt.putInt("WardenCryStage", cryStage);
        nbt.putInt("WardenSummonTicks", summonTicks);
        nbt.putInt("WardenBoltCooldown", boltCooldown);
        nbt.putInt("WardenSlamTicks", slamTicks);
        nbt.putInt("WardenSlamCooldown", slamCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT nbt) {
        super.readAdditionalSaveData(nbt);
        pulseCooldown = nbt.getInt("WardenPulseCooldown");
        // an interrupted pulse is dropped rather than resumed after loading
        pulseTicks = 0;
        pulseHits.clear();
        cryStage = nbt.getInt("WardenCryStage");
        summonTicks = 0;
        cryDelay = -1;
        boltCooldown = nbt.getInt("WardenBoltCooldown");
        bolt = null;
        slamTicks = 0;
        slamCenter = null;
        slamCooldown = nbt.getInt("WardenSlamCooldown");
    }
}
