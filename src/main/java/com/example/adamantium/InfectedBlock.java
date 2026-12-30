package com.example.adamantium;

import com.example.adamantium.golem.GolemRegistry;
import com.example.adamantium.infection.InfectedSpawner;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoublePlantBlock;
import net.minecraft.block.FlowingFluidBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.state.IntegerProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.state.properties.DoubleBlockHalf;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.Tags;

/** Adamantium-corrupted blocks with four infection stages. Higher stages glow, spread and drop more shards. */
public class InfectedBlock extends Block {
    public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 3);

    public enum Kind { STONE, DIRT, COBBLESTONE, ORE }

    private static final Random DROP_RANDOM = new Random();
    private final Kind kind;

    public InfectedBlock(Properties properties, Kind kind) {
        super(properties);
        this.kind = kind;
        this.registerDefaultState(this.stateDefinition.any().setValue(STAGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(STAGE);
    }

    public static int lightFor(int stage) {
        return stage <= 0 ? 0 : stage == 1 ? 2 : stage == 2 ? 6 : 10;
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, net.minecraft.loot.LootContext.Builder builder) {
        List<ItemStack> drops = new ArrayList<>();
        int stage = state.getValue(STAGE);
        Random random = DROP_RANDOM;
        switch (kind) {
            case DIRT:
                drops.add(new ItemStack(this));
                if (random.nextFloat() < 0.35F) {
                    drops.add(new ItemStack(AdamantiumMod.INFECTED_DUST.get(), 1 + random.nextInt(2)));
                }
                break;
            case COBBLESTONE:
                drops.add(new ItemStack(this));
                break;
            case STONE:
                // Ordinary infected stone crumbles into the main infected building material.
                drops.add(new ItemStack(AdamantiumMod.INFECTED_COBBLESTONE.get()));
                break;
            default:
                // Dark shards come only from infected ore; stronger infection yields more.
                int shards;
                switch (stage) {
                    case 0: shards = 1; break;
                    case 1: shards = 1 + random.nextInt(2); break;
                    case 2: shards = 2 + random.nextInt(2); break;
                    default: shards = 3 + random.nextInt(3); break;
                }
                if (random.nextFloat() < 0.4F) {
                    shards += 1 + (stage >= 2 ? 1 : 0);
                }
                drops.add(new ItemStack(AdamantiumMod.DARK_ADAMANTIUM_SHARD.get(), shards));
                break;
        }
        return drops;
    }

    @Override
    public void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
        int stage = state.getValue(STAGE);
        // Healthy grass left standing on infected soil is gradually corrupted as well.
        replaceHealthyGrassAbove(world, pos);
        // Higher stages call infected monsters more often; the spawner itself enforces a stage-scaled cap.
        if (stage > 0) {
            int spawnChance = stage == 1 ? 30 : stage == 2 ? 15 : 8;
            if (random.nextInt(spawnChance) == 0) {
                InfectedSpawner.trySpawn(world, pos, stage, random, false);
            }
        }
        // Stronger stages pulse more often: a stage III/IV zone actively grows while weak patches sleep.
        int pulseRate = stage == 0 ? 800 : stage == 1 ? 500 : stage == 2 ? 250 : 120;
        if (random.nextInt(pulseRate) != 0) return;
        boolean waterNear = false;
        boolean crystalNear = false;
        boolean coreNear = false;
        for (BlockPos nearby : BlockPos.betweenClosed(pos.offset(-8, -6, -8), pos.offset(8, 6, 8))) {
            Block other = world.getBlockState(nearby).getBlock();
            if (other == AdamantiumMod.INFECTION_CORE.get()) coreNear = true;
            if (other == GolemRegistry.CRYSTAL.get()) crystalNear = true;
        }
        // Without a living core or a crystal catalyst the infection only creeps very slowly and finally stops.
        if (!coreNear && !crystalNear && random.nextInt(12) != 0) return;
        for (BlockPos nearby : BlockPos.betweenClosed(pos.offset(-2, -1, -2), pos.offset(2, 1, 2))) {
            BlockState other = world.getBlockState(nearby);
            if (other.getBlock() instanceof FlowingFluidBlock || other.is(Blocks.WATER)) waterNear = true;
        }
        if (waterNear && random.nextInt(4) != 0) return;
        // Energy pulsation: particles around the active part of the infected area.
        if (stage >= 2) {
            world.sendParticles(ParticleTypes.DRAGON_BREATH, pos.getX() + random.nextDouble(),
                    pos.getY() + 1.0D, pos.getZ() + random.nextDouble(), 2, 0.25D, 0.15D, 0.25D, 0.01D);
        }
        if (stage < 3 && random.nextBoolean()) {
            world.setBlock(pos, state.setValue(STAGE, stage + 1), 2);
            return;
        }
        Direction[] dirs = { Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.DOWN, Direction.UP };
        Direction dir = dirs[random.nextInt(dirs.length)];
        BlockPos target = pos.relative(dir);
        BlockState targetState = world.getBlockState(target);
        Block replaced = replacedBlock(targetState.getBlock());
        if (replaced == null) return;
        world.setBlock(target, replaced.defaultBlockState()
                .setValue(STAGE, Math.max(0, stage - (random.nextBoolean() ? 1 : 0))), 2);
        // Grass growing on the freshly infected block should not stay healthy either.
        replaceHealthyGrassAbove(world, target);
    }

    private static void replaceHealthyGrassAbove(World world, BlockPos pos) {
        BlockPos plantPos = pos.above();
        BlockState plantState = world.getBlockState(plantPos);
        Block plant = plantState.getBlock();
        if (plant == Blocks.GRASS || plant == Blocks.FERN) {
            world.setBlock(plantPos, AdamantiumMod.INFECTED_GRASS.get().defaultBlockState(), 2);
        } else if (plant == Blocks.TALL_GRASS || plant == Blocks.LARGE_FERN) {
            if (plantState.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.LOWER) {
                world.setBlock(plantPos.above(), Blocks.AIR.defaultBlockState(), 2);
                world.setBlock(plantPos, AdamantiumMod.INFECTED_GRASS.get().defaultBlockState(), 2);
            }
        }
    }

    private static Block replacedBlock(Block block) {
        if (block == Blocks.STONE) return AdamantiumMod.INFECTED_STONE.get();
        if (block == Blocks.DIRT || block == Blocks.GRASS_BLOCK || block == Blocks.COARSE_DIRT || block == Blocks.PODZOL) {
            return AdamantiumMod.INFECTED_DIRT.get();
        }
        if (block == Blocks.COBBLESTONE) return AdamantiumMod.INFECTED_COBBLESTONE.get();
        if (block == AdamantiumMod.ADAMANTIUM_ORE.get()) return AdamantiumMod.INFECTED_ORE.get();
        return null;
    }

    @Override
    public void animateTick(BlockState state, World world, BlockPos pos, Random random) {
        int stage = state.getValue(STAGE);
        if (stage < 2) return;
        int count = stage == 2 ? 1 : 2;
        for (int i = 0; i < count; i++) {
            if (random.nextFloat() < 0.35F) {
                world.addParticle(stage == 2 ? ParticleTypes.PORTAL : ParticleTypes.DRAGON_BREATH,
                        pos.getX() + random.nextDouble(), pos.getY() + random.nextDouble(), pos.getZ() + random.nextDouble(),
                        (random.nextDouble() - 0.5D) * 0.05D, 0.03D, (random.nextDouble() - 0.5D) * 0.05D);
            }
        }
    }
}
