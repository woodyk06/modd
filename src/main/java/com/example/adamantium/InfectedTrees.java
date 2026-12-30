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
import net.minecraft.block.VineBlock;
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

    /** Infected state for a vanilla log, wood, leaves, sapling or vine block, preserving its shape data. */
    public static BlockState infectedState(BlockState old) {
        if (old.getBlock() == Blocks.VINE) {
            return infectedVineState(old);
        }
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
        return InfectedWoodRegistry.infectedFor(state.getBlock()) != null || isVanillaSapling(state.getBlock())
                || state.getBlock() == Blocks.VINE;
    }

    /** Copies every face attachment of a vanilla vine onto its infected counterpart. */
    private static BlockState infectedVineState(BlockState old) {
        BlockState state = AdamantiumMod.INFECTED_VINES.get().defaultBlockState();
        if (old.hasProperty(VineBlock.UP)) state = state.setValue(VineBlock.UP, old.getValue(VineBlock.UP));
        if (old.hasProperty(VineBlock.NORTH)) state = state.setValue(VineBlock.NORTH, old.getValue(VineBlock.NORTH));
        if (old.hasProperty(VineBlock.EAST)) state = state.setValue(VineBlock.EAST, old.getValue(VineBlock.EAST));
        if (old.hasProperty(VineBlock.SOUTH)) state = state.setValue(VineBlock.SOUTH, old.getValue(VineBlock.SOUTH));
        if (old.hasProperty(VineBlock.WEST)) state = state.setValue(VineBlock.WEST, old.getValue(VineBlock.WEST));
        return state;
    }

    /** Corrupts a whole connected cluster of vanilla vines without touching infected ones. */
    public static boolean infectVines(IWorld world, BlockPos start, Random random) {
        BlockPos origin = start.immutable();
        if (world.getBlockState(origin).getBlock() != Blocks.VINE) return false;
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        queue.add(origin);
        int converted = 0;
        while (!queue.isEmpty() && converted < 512) {
            BlockPos pos = queue.poll();
            if (!visited.add(pos)) continue;
            BlockState state = world.getBlockState(pos);
            if (state.getBlock() != Blocks.VINE) continue;
            world.setBlock(pos, infectedVineState(state), 2);
            converted++;
            for (Direction dir : Direction.values()) {
                BlockPos next = pos.relative(dir);
                int dx = next.getX() - origin.getX();
                int dy = next.getY() - origin.getY();
                int dz = next.getZ() - origin.getZ();
                if (dx < -4 || dx > 4 || dz < -4 || dz > 4 || dy < -12 || dy > 6) continue;
                if (visited.contains(next)) continue;
                if (world.getBlockState(next).getBlock() == Blocks.VINE) queue.add(next.immutable());
            }
        }
        return converted > 0;
    }

    private static void infectAdjacentVines(IWorld world, BlockPos pos, Random random) {
        for (Direction dir : Direction.values()) {
            BlockPos side = pos.relative(dir);
            if (world.getBlockState(side).getBlock() == Blocks.VINE) {
                infectVines(world, side, random);
            }
        }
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
        if (first.getBlock() == Blocks.VINE) {
            return infectVines(world, start, random);
        }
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
            // Vines hanging on corrupted trunks and leaves turn infected together with the tree.
            infectAdjacentVines(world, pos, random);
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
        // Vines clinging to the sides of the fresh infected soil or the plant above it are corrupted too.
        infectAdjacentVines(world, soilPos, random);
        infectAdjacentVines(world, plantPos, random);
    }

    /** Same as {@link #afterInfected} but with a plain World, used by block ticks. */
    public static void afterInfected(World world, BlockPos soilPos, Random random) {
        afterInfected((IWorld) world, soilPos, random);
    }
}
