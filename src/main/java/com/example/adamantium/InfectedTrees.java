package com.example.adamantium;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoublePlantBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.RotatedPillarBlock;
import net.minecraft.state.properties.DoubleBlockHalf;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorld;
import net.minecraft.world.World;
import net.minecraftforge.fml.RegistryObject;

/** Replaces healthy vanilla trees, leaves and saplings with their corrupted counterparts. */
public final class InfectedTrees {
    private InfectedTrees() {
    }

    /** Infected state for a vanilla log, wood, leaves or sapling block, preserving axis and leaf decay data. */
    public static BlockState infectedState(BlockState old) {
        RegistryObject<Block> target = InfectedWoodRegistry.infectedFor(old.getBlock());
        if (target != null) {
            BlockState state = target.get().defaultBlockState();
            if (old.hasProperty(RotatedPillarBlock.AXIS) && state.hasProperty(RotatedPillarBlock.AXIS)) {
                state = state.setValue(RotatedPillarBlock.AXIS, old.getValue(RotatedPillarBlock.AXIS));
            }
            if (old.hasProperty(LeavesBlock.DISTANCE) && state.hasProperty(LeavesBlock.DISTANCE)) {
                state = state.setValue(LeavesBlock.DISTANCE, old.getValue(LeavesBlock.DISTANCE));
            }
            if (old.hasProperty(LeavesBlock.PERSISTENT) && state.hasProperty(LeavesBlock.PERSISTENT)) {
                state = state.setValue(LeavesBlock.PERSISTENT, old.getValue(LeavesBlock.PERSISTENT));
            }
            return state;
        }
        if (isVanillaSapling(old.getBlock())) {
            return AdamantiumMod.INFECTED_SAPLING.get().defaultBlockState();
        }
        return null;
    }

    public static boolean isInfectableWood(BlockState state) {
        return InfectedWoodRegistry.infectedFor(state.getBlock()) != null || isVanillaSapling(state.getBlock());
    }

    private static boolean isVanillaSapling(Block block) {
        return block == Blocks.OAK_SAPLING || block == Blocks.SPRUCE_SAPLING || block == Blocks.BIRCH_SAPLING
                || block == Blocks.JUNGLE_SAPLING || block == Blocks.ACACIA_SAPLING || block == Blocks.DARK_OAK_SAPLING;
    }

    /**
     * Corrupts the connected vanilla tree containing {@code start}: all logs and leaves within a small
     * bounding box are replaced in one go so the canopy never stays healthy above infected wood.
     */
    public static boolean infectTree(IWorld world, BlockPos start, Random random) {
        BlockState first = world.getBlockState(start);
        BlockState firstInfected = infectedState(first);
        if (firstInfected == null) return false;
        if (!(first.getBlock() instanceof RotatedPillarBlock) && !(first.getBlock() instanceof LeavesBlock)) {
            world.setBlock(start, firstInfected, 2);
            return true;
        }
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        queue.add(start.immutable());
        int converted = 0;
        while (!queue.isEmpty() && converted < 512) {
            BlockPos pos = queue.poll();
            if (!visited.add(pos)) continue;
            BlockState state = world.getBlockState(pos);
            BlockState infected = infectedState(state);
            if (infected == null) continue;
            world.setBlock(pos, infected, 2);
            converted++;
            for (Direction dir : Direction.values()) {
                BlockPos next = pos.relative(dir);
                int dx = next.getX() - start.getX();
                int dy = next.getY() - start.getY();
                int dz = next.getZ() - start.getZ();
                if (dx < -7 || dx > 7 || dz < -7 || dz > 7 || dy < -2 || dy > 28) continue;
                if (visited.contains(next)) continue;
                BlockState nextState = world.getBlockState(next);
                if (infectedState(nextState) == null) continue;
                Block nextBlock = nextState.getBlock();
                if (nextBlock instanceof RotatedPillarBlock || nextBlock instanceof LeavesBlock) {
                    queue.add(next.immutable());
                }
            }
        }
        return converted > 0;
    }

    /** Corrupts grass, ferns, tall plants and any tree standing directly on a freshly infected block. */
    public static void afterInfected(IWorld world, BlockPos soilPos, Random random) {
        BlockPos plantPos = soilPos.above();
        BlockState plantState = world.getBlockState(plantPos);
        Block plant = plantState.getBlock();
        if (plant == Blocks.GRASS || plant == Blocks.FERN) {
            world.setBlock(plantPos, AdamantiumMod.INFECTED_GRASS.get().defaultBlockState(), 2);
        } else if (plant == Blocks.TALL_GRASS || plant == Blocks.LARGE_FERN) {
            if (plantState.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.LOWER) {
                world.setBlock(plantPos.above(), Blocks.AIR.defaultBlockState(), 2);
                world.setBlock(plantPos, AdamantiumMod.INFECTED_GRASS.get().defaultBlockState(), 2);
            }
        } else if (isInfectableWood(plantState)) {
            infectTree(world, plantPos, random);
        }
    }

    /** Same as {@link #afterInfected} but with a plain World, used by block ticks. */
    public static void afterInfected(World world, BlockPos soilPos, Random random) {
        afterInfected((IWorld) world, soilPos, random);
    }
}
