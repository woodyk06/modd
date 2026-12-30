package com.example.adamantium;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.VineBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootContext;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;

/** Corrupted vines that keep their face attachments, spread over healthy vines and drop themselves. */
public class InfectedVinesBlock extends VineBlock {
    public InfectedVinesBlock(Properties properties) {
        super(properties);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
        List<ItemStack> drops = new ArrayList<>();
        drops.add(new ItemStack(this));
        return drops;
    }

    @Override
    public void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
        super.randomTick(state, world, pos, random);
        if (random.nextInt(4) != 0) return;
        Direction dir = Direction.values()[random.nextInt(Direction.values().length)];
        BlockPos target = pos.relative(dir);
        if (world.getBlockState(target).getBlock() == Blocks.VINE) {
            InfectedTrees.infectVines(world, target, random);
        }
    }
}
