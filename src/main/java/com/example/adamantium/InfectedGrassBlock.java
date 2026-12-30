package com.example.adamantium;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.TallGrassBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ShearsItem;
import net.minecraft.loot.LootContext;
import net.minecraft.loot.LootParameters;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

/** Corrupted grass that only survives on infected blocks: shears collect it, bare hands rarely get a sapling. */
public class InfectedGrassBlock extends TallGrassBlock {
    private static final Random DROP_RANDOM = new Random();

    public InfectedGrassBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, IBlockReader world, BlockPos pos) {
        return state.getBlock() instanceof InfectedBlock;
    }

    @Override
    public boolean isValidBonemealTarget(IBlockReader world, BlockPos pos, BlockState state, boolean isClient) {
        return false;
    }

    @Override
    public boolean isBonemealSuccess(World world, Random random, BlockPos pos, BlockState state) {
        return false;
    }

    @Override
    public void performBonemeal(ServerWorld world, Random random, BlockPos pos, BlockState state) {
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
        List<ItemStack> drops = new ArrayList<>();
        ItemStack tool = builder.getOptionalParameter(LootParameters.TOOL);
        if (tool != null && tool.getItem() instanceof ShearsItem) {
            // Shears cut the grass itself; without them only a rare sapling survives.
            drops.add(new ItemStack(this));
            return drops;
        }
        if (DROP_RANDOM.nextFloat() < 0.08F) {
            drops.add(new ItemStack(AdamantiumMod.INFECTED_SAPLING_ITEM.get()));
        }
        return drops;
    }
}
