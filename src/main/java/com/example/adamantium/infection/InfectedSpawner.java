package com.example.adamantium.infection;

import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.monster.MonsterEntity;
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

        double radius = 20.0D + stage * 4.0D;
        int cap = 3 + stage * 2 + (core ? 2 : 0);
        int nearby = world.getEntitiesOfClass(MonsterEntity.class,
                new AxisAlignedBB(origin).inflate(radius), entity -> entity instanceof InfectedMob).size();
        if (nearby >= cap) return;

        int count = stage == 1 ? 1 : stage == 2 ? 1 + random.nextInt(2) : 2 + random.nextInt(2);
        if (core) count += 1;
        count = Math.min(count, cap - nearby);
        for (int i = 0; i < count; i++) {
            Entity entity = create(world, origin, player, random);
            if (entity == null) continue;
            world.addFreshEntity(entity);
            world.sendParticles(ParticleTypes.PORTAL, entity.getX(), entity.getY() + 1.0D, entity.getZ(),
                    12, 0.35D, 0.5D, 0.35D, 0.08D);
        }
    }

    private static Entity create(ServerWorld world, BlockPos origin, PlayerEntity player, Random random) {
        BlockPos spawnPos = null;
        for (int attempt = 0; attempt < 6; attempt++) {
            BlockPos pos = origin.offset(random.nextInt(11) - 5, random.nextInt(7) - 3, random.nextInt(11) - 5);
            double dx = pos.getX() + 0.5D - player.getX();
            double dy = pos.getY() + 0.5D - player.getY();
            double dz = pos.getZ() + 0.5D - player.getZ();
            if (dx * dx + dy * dy + dz * dz < 64.0D) continue;
            BlockState state = world.getBlockState(pos);
            if (!state.isAir(world, pos)) continue;
            if (!world.getBlockState(pos.above()).isAir(world, pos.above())) continue;
            if (!world.getBlockState(pos.below()).getMaterial().isSolid()) continue;
            if (!world.getFluidState(pos).isEmpty()) continue;
            spawnPos = pos;
            break;
        }
        if (spawnPos == null) return null;

        EntityType<? extends MonsterEntity> type = choose(random);
        Entity entity = type.create(world);
        if (entity == null) return null;
        entity.moveTo(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D,
                random.nextFloat() * 360.0F, 0.0F);
        if (entity instanceof MobEntity) {
            ((MobEntity) entity).finalizeSpawn(world, world.getCurrentDifficultyAt(spawnPos),
                    SpawnReason.NATURAL, null, null);
        }
        return entity;
    }

    private static EntityType<? extends MonsterEntity> choose(Random random) {
        int roll = random.nextInt(100);
        if (roll < 35) return InfectionRegistry.INFECTED_ZOMBIE.get();
        if (roll < 60) return InfectionRegistry.INFECTED_SKELETON.get();
        if (roll < 80) return InfectionRegistry.INFECTED_SPIDER.get();
        return InfectionRegistry.INFECTED_CREEPER.get();
    }
}
