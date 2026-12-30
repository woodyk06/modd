package com.example.adamantium.infection;

import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.server.ServerWorld;

/** Spawns infected monsters around infected blocks; higher stages have a larger chance, pack and cap. */
public final class InfectedSpawner {
    private InfectedSpawner() {
    }

    public static void trySpawn(ServerWorld world, BlockPos origin, int stage, Random random, boolean core) {
        if (stage <= 0 || world.getDifficulty() == Difficulty.PEACEFUL) return;
        PlayerEntity player = world.getNearestPlayer(origin.getX() + 0.5D, origin.getY() + 0.5D,
                origin.getZ() + 0.5D, 40.0D, false);
        if (player == null || player.isSpectator()) return;

        spawnMonsters(world, origin, stage, random, core, player);
        if (world.canSeeSky(origin)) {
            spawnPassive(world, origin, stage, random, player);
        }
    }

    private static void spawnMonsters(ServerWorld world, BlockPos origin, int stage, Random random, boolean core,
                                      PlayerEntity player) {
        double radius = 20.0D + stage * 4.0D;
        int cap = 3 + stage * 2 + (core ? 2 : 0);
        int nearby = world.getEntitiesOfClass(MobEntity.class,
                new AxisAlignedBB(origin).inflate(radius),
                entity -> entity instanceof IMob && entity instanceof InfectedMob).size();
        if (nearby >= cap) return;

        int count = stage == 1 ? 1 : stage == 2 ? 1 + random.nextInt(2) : 2 + random.nextInt(2);
        if (core) count += 1;
        count = Math.min(count, cap - nearby);
        for (int i = 0; i < count; i++) {
            Entity entity = createMonster(world, origin, player, random, stage);
            if (entity == null) continue;
            world.addFreshEntity(entity);
            world.sendParticles(ParticleTypes.PORTAL, entity.getX(), entity.getY() + 1.0D, entity.getZ(),
                    12, 0.35D, 0.5D, 0.35D, 0.08D);
        }
    }

    private static void spawnPassive(ServerWorld world, BlockPos origin, int stage, Random random,
                                     PlayerEntity player) {
        if (random.nextInt(100) >= 12 + stage * 8) return;
        double radius = 18.0D + stage * 4.0D;
        int cap = 3 + stage;
        int nearby = world.getEntitiesOfClass(AnimalEntity.class,
                new AxisAlignedBB(origin).inflate(radius), entity -> entity instanceof InfectedMob).size();
        if (nearby >= cap) return;

        int count = 1 + (random.nextInt(3) == 0 ? 1 : 0);
        count = Math.min(count, cap - nearby);
        for (int i = 0; i < count; i++) {
            Entity entity = createPassive(world, origin, player, random);
            if (entity == null) continue;
            world.addFreshEntity(entity);
            world.sendParticles(ParticleTypes.PORTAL, entity.getX(), entity.getY() + 0.6D, entity.getZ(),
                    10, 0.3D, 0.4D, 0.3D, 0.06D);
        }
    }

    private static Entity createMonster(ServerWorld world, BlockPos origin, PlayerEntity player, Random random,
                                        int stage) {
        BlockPos spawnPos = findSpawnPos(world, origin, player, random, 3);
        if (spawnPos == null) return null;
        EntityType<? extends MobEntity> type = chooseMonster(random, stage);
        Entity entity = type.create(world);
        if (entity == null) return null;
        return prepare(world, entity, spawnPos, random);
    }

    private static Entity createPassive(ServerWorld world, BlockPos origin, PlayerEntity player, Random random) {
        BlockPos spawnPos = findSpawnPos(world, origin, player, random, 2);
        if (spawnPos == null) return null;
        EntityType<? extends AnimalEntity> type = choosePassive(random);
        Entity entity = type.create(world);
        if (entity == null) return null;
        return prepare(world, entity, spawnPos, random);
    }

    private static Entity prepare(ServerWorld world, Entity entity, BlockPos spawnPos, Random random) {
        entity.moveTo(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D,
                random.nextFloat() * 360.0F, 0.0F);
        if (entity instanceof MobEntity) {
            ((MobEntity) entity).finalizeSpawn(world, world.getCurrentDifficultyAt(spawnPos),
                    SpawnReason.NATURAL, null, null);
        }
        return entity;
    }

    private static BlockPos findSpawnPos(ServerWorld world, BlockPos origin, PlayerEntity player, Random random,
                                         int upRange) {
        for (int attempt = 0; attempt < 6; attempt++) {
            BlockPos pos = origin.offset(random.nextInt(11) - 5, random.nextInt(upRange + 4) - 3,
                    random.nextInt(11) - 5);
            double dx = pos.getX() + 0.5D - player.getX();
            double dy = pos.getY() + 0.5D - player.getY();
            double dz = pos.getZ() + 0.5D - player.getZ();
            if (dx * dx + dy * dy + dz * dz < 64.0D) continue;
            BlockState state = world.getBlockState(pos);
            if (!state.isAir(world, pos)) continue;
            if (!world.getBlockState(pos.above()).isAir(world, pos.above())) continue;
            if (!world.getBlockState(pos.below()).getMaterial().isSolid()) continue;
            if (!world.getFluidState(pos).isEmpty()) continue;
            return pos;
        }
        return null;
    }

    private static EntityType<? extends MobEntity> chooseMonster(Random random, int stage) {
        int roll = random.nextInt(100);
        if (roll < 18) return InfectionRegistry.INFECTED_ZOMBIE.get();
        if (roll < 32) return InfectionRegistry.INFECTED_SKELETON.get();
        if (roll < 44) return InfectionRegistry.INFECTED_SPIDER.get();
        if (roll < 56) return InfectionRegistry.INFECTED_CREEPER.get();
        if (roll < 65) return InfectionRegistry.INFECTED_HUSK.get();
        if (roll < 71) return InfectionRegistry.INFECTED_STRAY.get();
        if (roll < 76) return InfectionRegistry.INFECTED_DROWNED.get();
        if (roll < 79) return InfectionRegistry.INFECTED_WITHER_SKELETON.get();
        if (roll < 83) return InfectionRegistry.INFECTED_WITCH.get();
        if (roll < 88) return InfectionRegistry.INFECTED_PILLAGER.get();
        if (roll < 92) return InfectionRegistry.INFECTED_VINDICATOR.get();
        if (roll < 93) return stage >= 2 ? InfectionRegistry.INFECTED_EVOKER.get() : InfectionRegistry.INFECTED_ZOMBIE.get();
        if (roll < 94) return stage >= 3 ? InfectionRegistry.INFECTED_RAVAGER.get() : InfectionRegistry.INFECTED_ZOMBIE.get();
        if (roll < 97) return InfectionRegistry.INFECTED_SLIME.get();
        return InfectionRegistry.INFECTED_ENDERMAN.get();
    }

    private static EntityType<? extends AnimalEntity> choosePassive(Random random) {
        switch (random.nextInt(4)) {
            case 0:
                return InfectionRegistry.INFECTED_COW.get();
            case 1:
                return InfectionRegistry.INFECTED_PIG.get();
            case 2:
                return InfectionRegistry.INFECTED_SHEEP.get();
            default:
                return InfectionRegistry.INFECTED_CHICKEN.get();
        }
    }
}
