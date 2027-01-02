package com.example.adamantium.dragon;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.inventory.container.SimpleNamedContainerProvider;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.IWorldPosCallable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;

/** Single-slot incubator that glows like a torch while an egg develops inside. */
public class DragonIncubatorBlock extends Block {
    public DragonIncubatorBlock(Properties properties) {
        super(properties);
    }

    @Override
    public ActionResultType use(BlockState state, World world, BlockPos pos, PlayerEntity player,
                                Hand hand, BlockRayTraceResult hit) {
        if (!world.isClientSide) {
            TileEntity tile = world.getBlockEntity(pos);
            if (tile instanceof DragonIncubatorTile) {
                DragonIncubatorTile incubator = (DragonIncubatorTile) tile;
                player.openMenu(new SimpleNamedContainerProvider(
                        (id, inv, p) -> new DragonIncubatorContainer(id, inv, incubator, incubator.data,
                                IWorldPosCallable.create(world, pos)),
                        new TranslationTextComponent("container.adamantium.incubator")));
            }
        }
        return ActionResultType.sidedSuccess(world.isClientSide);
    }

    @Override
    public boolean hasTileEntity(BlockState state) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(BlockState state, IBlockReader world) {
        return new DragonIncubatorTile();
    }

    @Override
    public void onRemove(BlockState state, World world, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock())) {
            TileEntity tile = world.getBlockEntity(pos);
            if (tile instanceof DragonIncubatorTile) {
                InventoryHelper.dropContents(world, pos, (DragonIncubatorTile) tile);
            }
        }
        super.onRemove(state, world, pos, newState, moving);
    }
}
