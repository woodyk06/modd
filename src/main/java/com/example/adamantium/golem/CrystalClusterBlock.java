package com.example.adamantium.golem;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.state.IntegerProperty;
import net.minecraft.state.StateContainer;

/**
 * Decorative crystal cluster. The variant is rolled on placement and selects
 * the model and its rotation, so a row of crystals never looks copy-pasted.
 */
public class CrystalClusterBlock extends Block {
    public static final int VARIANTS = 8;
    public static final IntegerProperty VARIANT = IntegerProperty.create("variant", 0, VARIANTS - 1);

    public CrystalClusterBlock(AbstractBlock.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(VARIANT, 0));
    }

    @Override
    public BlockState getStateForPlacement(BlockItemUseContext context) {
        return defaultBlockState().setValue(VARIANT, context.getLevel().random.nextInt(VARIANTS));
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(VARIANT);
    }
}
