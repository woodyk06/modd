package com.example.adamantium.golem;

import java.util.List;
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
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

/**
 * The ancient golem of the keepers: the first and oldest guardian of the vault, bound to the chronicle
 * of its makers. Slower than the adamantium golem, but far stronger, and it hurls pale crystal bolts
 * when its fists cannot reach.
 *
 * Two more trials are woven into the fight:
 * a collapsing crystal circle that is telegraphed around the player before it bursts, and a summoning
 * cry at two thirds and one third of its health that calls cave guardians out of the floor.
 */
public class AncientGolemEntity extends GolemEntity {
    /** Health thresholds (fractions of max health) at which the golem cries for help. */
    private static final float FIRST_CRY = 0.67F;
    private static final float SECOND_CRY = 0.34F;
    private static final int CRY_TIME = 44;
    private static final int CRY_RELEASE = 18;
    private static final int MAX_SUMMONS = 4;
    /** Crystal collapse: telegraph time, radius and damage. */
    private static final int COLLAPSE_TIME = 36;
    private static final double COLLAPSE_RADIUS = 4.2D;
    private static final float COLLAPSE_DAMAGE = 11.0F;
    public static final String SUMMON_TAG = "AncientGolemSummon";
    public static final String SUMMON_OWNER = "AncientGolemOwner";

    public AncientGolemEntity(EntityType<? extends AncientGolemEntity> type, World world) {
        super(type, world);
        xpReward = 100;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 350D)
                .add(Attributes.MOVEMENT_SPEED, 0.22D)
                .add(Attributes.ATTACK_DAMAGE, 22D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ARMOR, 14D)
                .add(Attributes.FOLLOW_RANGE, 28.0D);
    }

    @Override
    protected SoundEvent sound(int kind) {
        return GolemRegistry.ANCIENT_SOUNDS.get(kind).get();
    }

    // ---- ranged attack: the crystal bolt pattern of the adamantium golem, in the pale colours of the old keepers
    private int cooldown = 60;
    private Vector3d bolt;
    private Vector3d boltMotion;
    private int boltAge;

    // ---- summoning cry
    private int cryStage;
    private int summonTicks;
    private int cryDelay = -1;
    private int summonCooldown = 40;

    // ---- crystal collapse
    private int collapseTicks;
    private int collapseCooldown = 120;
    private Vector3d collapseCenter;

    @Override
    public void aiStep() {
        boolean rooted = !level.isClientSide && (summonTicks > 0 || collapseTicks > 0);
        double holdX = getX();
        double holdZ = getZ();
        super.aiStep();
        if (rooted) {
            // the golem plants its feet while it calls or gathers the collapse
            setPos(holdX, getY(), holdZ);
            Vector3d velocity = getDeltaMovement();
            setDeltaMovement(0.0D, velocity.y, 0.0D);
        }
        if (level.isClientSide || !isAlive()) return;
        ServerWorld world = (ServerWorld) level;
        if (bolt != null) moveBolt(world);
        if (cooldown > 0) cooldown--;
        if (summonCooldown > 0) summonCooldown--;
        if (collapseCooldown > 0) collapseCooldown--;

        // summoning cry: one at two thirds of its health, a second at one third
        if (summonTicks <= 0) {
            float ratio = getHealth() / getMaxHealth();
            if (cryStage == 0 && ratio <= FIRST_CRY) {
                beginCry(world, 1);
            } else if (cryStage == 1 && ratio <= SECOND_CRY) {
                beginCry(world, 2);
            }
        }
        if (summonTicks > 0) {
            tickCry(world);
            return;
        }
        if (cryDelay >= 0) {
            cryDelay--;
            if (cryDelay == 0) releaseSummon(world);
        }
        if (collapseTicks > 0) {
            tickCollapse(world);
            return;
        }

        LivingEntity target = getTarget();
        if (target == null || !target.isAlive()) return;

        // crystal collapse: chosen when the player is near, so it threatens both melee and mid range
        if (collapseCooldown <= 0 && summonTicks <= 0 && distanceToSqr(target) <= 196.0D && canSee(target)) {
            beginCollapse(world, target);
            return;
        }

        if (cooldown > 0 || bolt != null || summonTicks > 0) return;
        double distance = distanceToSqr(target);
        boolean outOfReach = distance > 20.0D || Math.abs(target.getY() - getY()) > 3.0D;
        if (!outOfReach || distance > 576.0D || !canSee(target)) return;
        throwTicks = 20;
        level.broadcastEntityEvent(this, (byte) 5);
        playSound(GolemRegistry.THROW.get(), 1.0F, 0.75F);
        Vector3d from = position().add(0.0D, 3.0D, 0.0D);
        Vector3d aim = target.position().add(0.0D, target.getBbHeight() * 0.6D, 0.0D);
        bolt = from;
        boltMotion = aim.subtract(from).normalize().scale(0.85D);
        boltAge = 0;
        cooldown = 70;
    }

    // ------------------------------------------------------------------ summoning cry

    private void beginCry(ServerWorld world, int stage) {
        cryStage = stage;
        summonTicks = CRY_TIME;
        cryDelay = CRY_RELEASE;
        throwTicks = 20;
        level.broadcastEntityEvent(this, (byte) 5);
        getNavigation().stop();
        playSound(GolemRegistry.ANCIENT_SOUNDS.get(0).get(), 1.8F, 0.6F);
        world.playSound(null, getX(), getY(), getZ(), SoundEvents.EVOKER_PREPARE_SUMMON, SoundCategory.HOSTILE,
                1.6F, 0.55F);
    }

    private void tickCry(ServerWorld world) {
        summonTicks--;
        double progress = 1.0D - summonTicks / (double) CRY_TIME;
        // rings of pale light run along the ground out from the golem's feet
        double radius = 0.8D + progress * 4.2D;
        for (int i = 0; i < 14; i++) {
            double angle = Math.PI * 2.0D * i / 14.0D + progress * 2.0D;
            world.sendParticles(new RedstoneParticleData(0.45F, 0.95F, 1.0F, 1.6F),
                    getX() + Math.cos(angle) * radius, getY() + 0.15D, getZ() + Math.sin(angle) * radius,
                    1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        world.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 2.5D, getZ(), 3, 0.5D, 0.7D, 0.5D, 0.02D);
        if (summonTicks == CRY_RELEASE) {
            world.sendParticles(new RedstoneParticleData(0.55F, 0.95F, 1.0F, 1.5F),
                    getX(), getY() + 1.0D, getZ(), 50, 1.2D, 0.4D, 1.2D, 0.2D);
        }
    }

    private void releaseSummon(ServerWorld world) {
        cryDelay = -1;
        int alive = countSummons(world);
        int need = Math.min(2, MAX_SUMMONS - alive);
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
            world.sendParticles(new RedstoneParticleData(0.55F, 0.95F, 1.0F, 1.5F),
                    pos.getX() + 0.5D, pos.getY() + 0.6D, pos.getZ() + 0.5D, 26, 0.35D, 0.7D, 0.35D, 0.12D);
            world.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5D, pos.getY() + 0.8D, pos.getZ() + 0.5D,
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

    // ------------------------------------------------------------------ crystal collapse

    private void beginCollapse(ServerWorld world, LivingEntity target) {
        collapseCenter = target.position();
        collapseTicks = COLLAPSE_TIME;
        throwTicks = 20;
        level.broadcastEntityEvent(this, (byte) 5);
        getNavigation().stop();
        playSound(GolemRegistry.ANCIENT_SOUNDS.get(4).get(), 1.1F, 0.6F);
        world.playSound(null, collapseCenter.x, collapseCenter.y, collapseCenter.z,
                SoundEvents.BEACON_AMBIENT, SoundCategory.HOSTILE, 1.2F, 0.5F);
    }

    private void tickCollapse(ServerWorld world) {
        collapseTicks--;
        double progress = 1.0D - collapseTicks / (double) COLLAPSE_TIME;
        // the circle on the ground shrinks towards the centre: the closer it closes, the sooner it bursts
        double radius = COLLAPSE_RADIUS * (1.0D - progress * 0.35D);
        for (int i = 0; i < 20; i++) {
            double angle = Math.PI * 2.0D * i / 20.0D + progress * 0.8D;
            world.sendParticles(new RedstoneParticleData(0.45F, 0.95F, 1.0F, 1.6F),
                    collapseCenter.x + Math.cos(angle) * radius, collapseCenter.y + 0.1D,
                    collapseCenter.z + Math.sin(angle) * radius, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        if (collapseTicks % 4 == 0) {
            world.sendParticles(ParticleTypes.CRIT, collapseCenter.x, collapseCenter.y + 0.3D, collapseCenter.z,
                    10, COLLAPSE_RADIUS * 0.6D, 0.1D, COLLAPSE_RADIUS * 0.6D, 0.0D);
        }
        if (collapseTicks % 8 == 0) {
            playSound(GolemRegistry.ANCIENT_SOUNDS.get(0).get(), 0.8F, 0.7F + (float) progress * 0.5F);
        }
        if (collapseTicks > 0) return;

        // release: crystals erupt inside the circle
        AxisAlignedBB area = new AxisAlignedBB(collapseCenter.x - COLLAPSE_RADIUS, collapseCenter.y - 2.0D,
                collapseCenter.z - COLLAPSE_RADIUS, collapseCenter.x + COLLAPSE_RADIUS, collapseCenter.y + 5.0D,
                collapseCenter.z + COLLAPSE_RADIUS);
        List<LivingEntity> victims = world.getEntitiesOfClass(LivingEntity.class, area,
                e -> e.isAlive() && e != this && !(e instanceof GolemEntity)
                        && e.position().distanceToSqr(collapseCenter.x, collapseCenter.y, collapseCenter.z)
                        <= COLLAPSE_RADIUS * COLLAPSE_RADIUS + 0.5D);
        for (LivingEntity victim : victims) {
            if (victim.hurt(DamageSource.mobAttack(this), COLLAPSE_DAMAGE)) {
                victim.setDeltaMovement(victim.getDeltaMovement().add(0.0D, 0.55D, 0.0D));
                victim.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 40, 0));
            }
        }
        world.sendParticles(new RedstoneParticleData(0.55F, 0.95F, 1.0F, 1.6F),
                collapseCenter.x, collapseCenter.y + 0.4D, collapseCenter.z, 90, COLLAPSE_RADIUS * 0.55D, 0.25D,
                COLLAPSE_RADIUS * 0.55D, 0.09D);
        world.sendParticles(ParticleTypes.END_ROD, collapseCenter.x, collapseCenter.y + 0.6D, collapseCenter.z,
                40, COLLAPSE_RADIUS * 0.45D, 0.35D, COLLAPSE_RADIUS * 0.45D, 0.18D);
        world.sendParticles(ParticleTypes.CRIT, collapseCenter.x, collapseCenter.y + 0.5D, collapseCenter.z,
                50, COLLAPSE_RADIUS * 0.5D, 0.25D, COLLAPSE_RADIUS * 0.5D, 0.3D);
        world.playSound(null, collapseCenter.x, collapseCenter.y, collapseCenter.z,
                SoundEvents.GLASS_BREAK, SoundCategory.HOSTILE, 1.5F, 0.5F);
        world.playSound(null, collapseCenter.x, collapseCenter.y, collapseCenter.z,
                SoundEvents.GENERIC_EXPLODE, SoundCategory.HOSTILE, 1.0F, 0.75F);
        playSound(GolemRegistry.ANCIENT_SOUNDS.get(4).get(), 1.3F, 0.55F);
        collapseCenter = null;
        collapseCooldown = 170;
    }

    // ------------------------------------------------------------------ bolt

    private void moveBolt(ServerWorld world) {
        // wait for the arm to swing before the bolt leaves
        if (++boltAge < 8) return;
        bolt = bolt.add(boltMotion);
        world.sendParticles(new RedstoneParticleData(0.45F, 0.95F, 1.0F, 2.0F), bolt.x, bolt.y, bolt.z,
                8, 0.15, 0.15, 0.15, 0.0);
        world.sendParticles(ParticleTypes.END_ROD, bolt.x, bolt.y, bolt.z, 2, 0.08, 0.08, 0.08, 0.01);
        AxisAlignedBB area = new AxisAlignedBB(bolt.x - 0.6, bolt.y - 0.6, bolt.z - 0.6,
                bolt.x + 0.6, bolt.y + 0.6, bolt.z + 0.6);
        for (LivingEntity hit : world.getEntitiesOfClass(LivingEntity.class, area,
                e -> e != this && !(e instanceof GolemEntity) && e.isAlive())) {
            hit.hurt(DamageSource.mobAttack(this), 9.0F);
            burst(world);
            return;
        }
        if (boltAge > 50 || world.getBlockState(new BlockPos(bolt)).getMaterial().isSolid()) burst(world);
    }

    private void burst(ServerWorld world) {
        world.sendParticles(new RedstoneParticleData(0.55F, 0.9F, 1.0F, 1.5F), bolt.x, bolt.y, bolt.z,
                30, 0.5, 0.5, 0.5, 0.0);
        bolt = null;
    }

    // ------------------------------------------------------------------ death and saved data

    @Override
    public void die(DamageSource source) {
        if (!level.isClientSide) {
            ServerWorld world = (ServerWorld) level;
            // every guardian raised by the cry crumbles with its master
            for (Entity minion : world.getEntitiesOfClass(Entity.class, getBoundingBox().inflate(128.0D),
                    this::isSummonOfMine)) {
                double y = minion.getY() + minion.getBbHeight() * 0.5D;
                world.sendParticles(ParticleTypes.END_ROD, minion.getX(), y, minion.getZ(),
                        18, 0.35D, 0.5D, 0.35D, 0.06D);
                world.sendParticles(new RedstoneParticleData(0.55F, 0.95F, 1.0F, 1.4F), minion.getX(), y, minion.getZ(),
                        26, 0.4D, 0.5D, 0.4D, 0.08D);
                minion.remove();
            }
        }
        super.die(source);
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putInt("AncientCryStage", cryStage);
        nbt.putInt("AncientSummonTicks", summonTicks);
        nbt.putInt("AncientCryDelay", cryDelay);
        nbt.putInt("AncientSummonCooldown", summonCooldown);
        nbt.putInt("AncientCollapseTicks", collapseTicks);
        nbt.putInt("AncientCollapseCooldown", collapseCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT nbt) {
        super.readAdditionalSaveData(nbt);
        cryStage = nbt.getInt("AncientCryStage");
        summonTicks = 0; // an interrupted cry is dropped rather than resumed after loading
        cryDelay = -1;
        summonCooldown = nbt.getInt("AncientSummonCooldown");
        collapseTicks = 0;
        collapseCenter = null;
        collapseCooldown = nbt.getInt("AncientCollapseCooldown");
    }
}
