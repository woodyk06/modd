package com.example.adamantium;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.NoFeatureConfig;

/**
 * Rare but solid adamantium-energy territories: wide corrupted earth with infected trees on the surface
 * and large corrupted stone pockets with ore underground.
 */
public class InfectedPatchFeature extends Feature<NoFeatureConfig> {
    // Infection centres are rare, but every centre grows into a substantial territory.
    private static final int SURFACE_RARITY = 440; // in chunks
    private static final int UNDERGROUND_RARITY = 220; // in chunks
    private final boolean surface;

    public InfectedPatchFeature(boolean surface) {
        super(NoFeatureConfig.CODEC);
        this.surface = surface;
    }

    @Override
    public boolean place(ISeedReader world, ChunkGenerator generator, Random random, BlockPos chunk, NoFeatureConfig config) {
        return surface ? placeSurface(world, random, chunk) : placeUnderground(world, random, chunk);
    }

    /** Mostly weak territories; stronger stages are rarer, but corrupt much larger areas. */
    private static int randomStage(Random random) {
        int roll = random.nextInt(100);
        return roll < 50 ? 0 : roll < 78 ? 1 : roll < 93 ? 2 : 3;
    }

    /** Higher stage territories cover a wide area and reach deep into the ground. */
    private static int surfaceRadius(int zoneStage, Random random) {
        switch (zoneStage) {
            case 0: return 12 + random.nextInt(4);
            case 1: return 18 + random.nextInt(7);
            case 2: return 30 + random.nextInt(10);
            default: return 45 + random.nextInt(16);
        }
    }

    private static int surfaceDepth(int zoneStage, Random random) {
        switch (zoneStage) {
            case 0: return 3;
            case 1: return 4 + random.nextInt(3);
            case 2: return 7 + random.nextInt(3);
            default: return 10 + random.nextInt(4);
        }
    }

    private static BlockState state(Block block, int stage) {
        return block.defaultBlockState().setValue(InfectedBlock.STAGE, stage);
    }

    private static boolean placeSurface(ISeedReader world, Random random, BlockPos chunk) {
        if (random.nextInt(SURFACE_RARITY) != 0) return false;
        int x = chunk.getX() + random.nextInt(16);
        int z = chunk.getZ() + random.nextInt(16);
        int top = world.getHeight(Heightmap.Type.WORLD_SURFACE_WG, x, z);
        if (top < 50) return false;
        BlockPos ground = new BlockPos(x, top - 1, z);
        Block groundBlock = world.getBlockState(ground).getBlock();
        if (groundBlock != Blocks.GRASS_BLOCK && groundBlock != Blocks.DIRT && groundBlock != Blocks.PODZOL
                && groundBlock != Blocks.COARSE_DIRT && groundBlock != Blocks.STONE
                && !(groundBlock instanceof InfectedBlock)) {
            return false;
        }
        if (!world.getFluidState(ground.above()).isEmpty()) return false;

        int zoneStage = randomStage(random);
        int radius = surfaceRadius(zoneStage, random);
        int maxDepth = surfaceDepth(zoneStage, random);
        int width = radius * 2 + 1;
        // Cache surface heights for the whole territory once.
        int[][] tops = new int[width][width];
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                tops[dx + radius][dz + radius] =
                        world.getHeight(Heightmap.Type.WORLD_SURFACE_WG, x + dx, z + dz) - 1;
            }
        }
        boolean placed = false;
        int centerTop = tops[radius][radius];
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                double distSq = dx * dx + dz * dz;
                if (distSq > radius * radius * (0.7D + random.nextDouble() * 0.3D)) continue;
                double dist = Math.sqrt(distSq) / radius;
                // The heart of the territory keeps the zone stage; only the far rim is one stage weaker.
                int stage = Math.max(0, zoneStage - (dist > 0.74D ? 1 : 0));
                int colTop = tops[dx + radius][dz + radius];
                BlockPos topPos = new BlockPos(x + dx, colTop, z + dz);
                if (world.getBlockState(topPos).getBlock() == Blocks.WATER) {
                    // Open water inside the territory gets its own corrupted surface; natural ground is left alone.
                    world.setBlock(topPos, InfectedWaterFluid.sourceState(), 2);
                    continue;
                }
                int depth = 1 + random.nextInt(maxDepth);
                for (int dy = 0; dy <= depth; dy++) {
                    BlockPos pos = new BlockPos(x + dx, colTop - dy, z + dz);
                    Block current = world.getBlockState(pos).getBlock();
                    if (current != Blocks.GRASS_BLOCK && current != Blocks.DIRT && current != Blocks.PODZOL
                            && current != Blocks.COARSE_DIRT && current != Blocks.STONE
                            && !(current instanceof InfectedBlock)) {
                        break;
                    }
                    double roll = random.nextDouble();
                    int blockStage = Math.max(0, stage - (dy == 0 ? 0 : 1));
                    BlockState replacement;
                    if ((dy == 0 && roll < 0.72D) || (dy > 0 && roll < 0.55D)) {
                        replacement = state(AdamantiumMod.INFECTED_DIRT.get(), blockStage);
                    } else if (roll > 0.93D) {
                        replacement = state(AdamantiumMod.INFECTED_ORE.get(), blockStage);
                    } else {
                        replacement = state(AdamantiumMod.INFECTED_STONE.get(), blockStage);
                    }
                    world.setBlock(pos, replacement, 2);
                    placed = true;
                    if (dy == 0) {
                        BlockPos plantPos = pos.above();
                        boolean wasAir = world.getBlockState(plantPos).isAir(world, plantPos);
                        // Healthy grass, ferns and whole trees standing here are corrupted immediately.
                        InfectedTrees.afterInfected(world, pos, random);
                        if (wasAir && random.nextFloat() < 0.14F + stage * 0.05F) {
                            // Stronger territories grow denser corrupted grass.
                            world.setBlock(plantPos, AdamantiumMod.INFECTED_GRASS.get().defaultBlockState(), 2);
                        } else if (stage == 3 && random.nextFloat() < 0.15F
                                && world.getBlockState(plantPos).isAir(world, plantPos)) {
                            // Energy growth only ever sits on freshly infected solid ground, never over water or canopies.
                            world.setBlock(plantPos, AdamantiumMod.ENERGY_GROWTH.get().defaultBlockState(), 2);
                        }
                    }
                }
            }
        }
        // Only strong surface territories hide an infection core two blocks under the centre.
        if (placed && zoneStage >= 2 && (zoneStage == 3 || random.nextInt(3) != 0)) {
            BlockPos center = new BlockPos(x, centerTop - 2, z);
            world.setBlock(new BlockPos(x, centerTop - 1, z),
                    state(AdamantiumMod.INFECTED_DIRT.get(), Math.max(0, zoneStage - 1)), 2);
            world.setBlock(center, AdamantiumMod.INFECTION_CORE.get().defaultBlockState(), 2);
        }
        return placed;
    }

    private static boolean placeUnderground(ISeedReader world, Random random, BlockPos chunk) {
        if (random.nextInt(UNDERGROUND_RARITY) != 0) return false;
        int x = chunk.getX() + random.nextInt(16);
        int z = chunk.getZ() + random.nextInt(16);
        int surface = world.getHeight(Heightmap.Type.WORLD_SURFACE_WG, x, z);
        if (surface < 24) return false;
        int maxY = Math.min(56, surface - 8);
        if (maxY < 8) return false;
        int cy = 8 + random.nextInt(maxY - 7);
        int zoneStage = randomStage(random);
        int baseRadius = zoneStage == 0 ? 6 : zoneStage == 1 ? 9 : zoneStage == 2 ? 14 : 20;
        int spread = zoneStage == 3 ? 4 : 3;
        int rx = baseRadius + random.nextInt(spread);
        int rz = baseRadius + random.nextInt(spread);
        int ry = zoneStage == 0 ? 3 + random.nextInt(2)
                : zoneStage == 1 ? 4 + random.nextInt(3)
                : zoneStage == 2 ? 7 + random.nextInt(3)
                : 10 + random.nextInt(4);
        boolean placed = false;
        for (int dx = -rx; dx <= rx; dx++) {
            for (int dy = -ry; dy <= ry; dy++) {
                for (int dz = -rz; dz <= rz; dz++) {
                    double dist = (dx * dx) / (double) (rx * rx) + (dy * dy) / (double) (ry * ry)
                            + (dz * dz) / (double) (rz * rz);
                    if (dist > 1.0D - random.nextDouble() * 0.35D) continue;
                    if (cy + dy < 1) continue;
                    BlockPos pos = new BlockPos(x + dx, cy + dy, z + dz);
                    if (world.getBlockState(pos).getBlock() != Blocks.STONE) continue;
                    int stage = Math.max(0, zoneStage - (dist > 0.74D ? 1 : 0));
                    double roll = random.nextDouble();
                    Block replacement = roll < 0.14D ? AdamantiumMod.INFECTED_ORE.get()
                            : roll < 0.24D ? AdamantiumMod.INFECTED_COBBLESTONE.get()
                                    : AdamantiumMod.INFECTED_STONE.get();
                    world.setBlock(pos, state(replacement, stage), 2);
                    placed = true;
                }
            }
        }
        // Large strong underground territories hide an infection core in the middle.
        if (placed && zoneStage >= 2 && (zoneStage == 3 || random.nextInt(3) != 0)) {
            BlockPos center = new BlockPos(x, cy, z);
            if (world.getBlockState(center).getBlock() instanceof InfectedBlock) {
                world.setBlock(center, AdamantiumMod.INFECTION_CORE.get().defaultBlockState(), 2);
            }
        }
        return placed;
    }
}
