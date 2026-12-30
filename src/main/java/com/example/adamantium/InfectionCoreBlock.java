package com.example.adamantium;

import com.example.adamantium.infection.InfectedSpawner;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootContext;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

/** Heart of a large infected area: feeds the spread around it and drops rare material when destroyed. */
public class InfectionCoreBlock extends Block {
    private static final Random DROP_RANDOM = new Random();

    public InfectionCoreBlock(Properties properties) {
        super(properties);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
        List<ItemStack> drops = new ArrayList<>();
        drops.add(new ItemStack(this));
        // Dark shards are exclusive to infected ore, so the core yields energy growths and dust instead.
        drops.add(new ItemStack(AdamantiumMod.ENERGY_GROWTH_ITEM.get(), 2 + DROP_RANDOM.nextInt(3)));
        if (DROP_RANDOM.nextFloat() < 0.5F) {
            drops.add(new ItemStack(AdamantiumMod.INFECTED_DUST.get(), 2 + DROP_RANDOM.nextInt(3)));
        }
        return drops;
    }

    @Override
    public void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
        // A living core constantly calls stronger packs of infected monsters.
        if (random.nextInt(2) == 0) {
            InfectedSpawner.trySpawn(world, pos, 3, random, true);
        }
    }

    @Override
    public void animateTick(BlockState state, World world, BlockPos pos, Random random) {
        if (random.nextFloat() < 0.6F) {
            world.addParticle(random.nextBoolean() ? ParticleTypes.DRAGON_BREATH : ParticleTypes.PORTAL,
                    pos.getX() + random.nextDouble(), pos.getY() + 0.5D + random.nextDouble(),
                    pos.getZ() + random.nextDouble(),
                    (random.nextDouble() - 0.5D) * 0.08D, 0.06D, (random.nextDouble() - 0.5D) * 0.08D);
        }
    }
}
