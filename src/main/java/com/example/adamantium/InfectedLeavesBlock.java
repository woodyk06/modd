package com.example.adamantium;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.LeavesBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootContext;

/** Corrupted leaves that stay attached to infected logs and rarely release an infected sapling. */
public class InfectedLeavesBlock extends LeavesBlock {
    private static final Random DROP_RANDOM = new Random();

    public InfectedLeavesBlock(Properties properties) {
        super(properties);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
        List<ItemStack> drops = new ArrayList<>();
        if (DROP_RANDOM.nextFloat() < 0.10F) {
            drops.add(new ItemStack(AdamantiumMod.INFECTED_SAPLING_ITEM.get()));
        }
        return drops;
    }
}
