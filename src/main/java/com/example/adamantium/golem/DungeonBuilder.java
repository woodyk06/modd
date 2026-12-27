package com.example.adamantium.golem;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LanternBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.tileentity.LockableLootTileEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;

/** Turns the letters of a floor plan into blocks. Shared by the vault and the ruins. */
public final class DungeonBuilder {
    private DungeonBuilder() {
    }

    public static void build(ISeedReader world, Random random, BlockPos pos, char symbol, ResourceLocation loot) {
        BlockState old = world.getBlockState(pos);
        if (old.getBlock() == Blocks.BEDROCK) return;
        switch (symbol) {
            case 'F': set(world, pos, GolemRegistry.TILES.get()); break;
            case 'B': set(world, pos, GolemRegistry.BRICKS.get()); break;
            case 'X': set(world, pos, GolemRegistry.CRACKED.get()); break;
            case 'P': set(world, pos, GolemRegistry.PILLAR.get()); break;
            case 'C': set(world, pos, GolemRegistry.CHISELED.get()); break;
            case 'R':
                // never grow a cluster into or right next to another one: no merged clumps or stacked towers
                if (crystalNearby(world, pos)) {
                    set(world, pos, Blocks.CAVE_AIR);
                } else {
                    world.setBlock(pos, GolemRegistry.CRYSTAL.get().defaultBlockState()
                            .setValue(CrystalClusterBlock.VARIANT, random.nextInt(CrystalClusterBlock.VARIANTS)), 2);
                }
                break;
            case 'L': set(world, pos, GolemRegistry.LAMP.get()); break;
            case 'M': set(world, pos, Blocks.MOSSY_COBBLESTONE); break;
            case 'K': set(world, pos, Blocks.COBBLESTONE); break;
            case 'Q': set(world, pos, Blocks.COBWEB); break;
            case 'N': set(world, pos, Blocks.CHAIN); break;
            case 'W':
                // openings made by caves stay open: they are ways in
                if (old.getMaterial().isSolid() || !old.getFluidState().isEmpty()) {
                    set(world, pos, random.nextInt(6) == 0 ? GolemRegistry.CRACKED.get() : GolemRegistry.BRICKS.get());
                }
                break;
            case 'V':
                set(world, pos.below(), GolemRegistry.BRICKS.get());
                set(world, pos, Blocks.LAVA);
                break;
            case 'H':
                world.setBlock(pos, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true), 2);
                break;
            case 'S':
                world.setBlock(pos, Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS.defaultBlockState()
                        .setValue(StairsBlock.FACING, Direction.NORTH), 2);
                break;
            case 'T':
                set(world, pos, Blocks.CHEST);
                LockableLootTileEntity.setLootTable(world, random, pos, loot);
                break;
            default:
                world.setBlock(pos, Blocks.CAVE_AIR.defaultBlockState(), 2);
        }
    }

    private static void set(ISeedReader world, BlockPos pos, Block block) {
        world.setBlock(pos, block.defaultBlockState(), 2);
    }

    /** True if this cell or any of its six neighbours already holds a crystal cluster. */
    private static boolean crystalNearby(ISeedReader world, BlockPos pos) {
        if (world.getBlockState(pos).getBlock() instanceof CrystalClusterBlock) return true;
        for (Direction dir : Direction.values()) {
            if (world.getBlockState(pos.relative(dir)).getBlock() instanceof CrystalClusterBlock) return true;
        }
        return false;
    }

    public static void spawn(ISeedReader world, EntityType<? extends MobEntity> type, BlockPos pos) {
        MobEntity mob = type.create(world.getLevel());
        if (mob == null) return;
        mob.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 0.0F, 0.0F);
        mob.finalizeSpawn(world, world.getCurrentDifficultyAt(pos), SpawnReason.STRUCTURE, null, null);
        mob.setPersistenceRequired();
        world.addFreshEntityWithPassengers(mob);
    }
}
