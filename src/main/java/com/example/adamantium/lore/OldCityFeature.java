package com.example.adamantium.lore;

import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.NoFeatureConfig;

/**
 * The sealed passage and the Old City below it, generated as a rare structure of their own, with
 * no connection to the Demon Lord's arena. A low sealed facade with a key-locked gate stands on
 * the surface; behind it the corridor, stairs and Seal Warden's hall descend underground to the
 * second gate and the Forgotten Sentinel's plaza.
 *
 * <p>One placement attempt succeeds in roughly {@link #RARITY} chunks: far rarer than the arena.
 */
public class OldCityFeature extends Feature<NoFeatureConfig> {
    /** Average span in chunks between two Old Cities. The arena uses 150. */
    private static final int RARITY = 800;
    /** Minimum surface height, so the whole underground part stays well above bedrock. */
    private static final int MIN_SURFACE = 56;
    /** Half-width of the above-ground facade and corridor shell. */
    private static final int HALF_WIDTH = 7;
    /** First and last depth of the part that rises above the surface (facade and stairs). */
    private static final int FIRST_DZ = 11;
    private static final int LAST_DZ = 24;

    public OldCityFeature() {
        super(NoFeatureConfig.CODEC);
    }

    @Override
    public boolean place(ISeedReader world, ChunkGenerator generator, Random random, BlockPos chunk, NoFeatureConfig config) {
        if (random.nextInt(RARITY) != 0) return false;
        int x = chunk.getX() + 8;
        int z = chunk.getZ() + 8;
        int surface = world.getHeight(Heightmap.Type.WORLD_SURFACE_WG, x, z);
        if (surface < MIN_SURFACE) return false;
        if (!flatAndDry(world, x, surface, z)) return false;

        // The corridor floor replaces the top ground block, so the facade sits flush with the land.
        BlockPos origin = new BlockPos(x, surface - 1, z);
        SealedPassageBuilder.buildStandalone(world, origin, random);
        return true;
    }

    /** Rejects water, sand and steep slopes: the facade needs a fairly flat, dry spot. */
    private boolean flatAndDry(ISeedReader world, int x, int surface, int z) {
        BlockPos centerGround = new BlockPos(x, surface - 1, z);
        BlockState center = world.getBlockState(centerGround);
        if (!world.getFluidState(centerGround).isEmpty()) return false;
        if (center.getBlock() == Blocks.SAND || center.getBlock() == Blocks.GRAVEL
                || center.getBlock() == Blocks.WATER || center.getBlock() == Blocks.SANDSTONE) {
            return false;
        }
        for (int dx = -HALF_WIDTH - 1; dx <= HALF_WIDTH + 1; dx += 4) {
            for (int dz = FIRST_DZ - 2; dz <= LAST_DZ + 1; dz += 4) {
                int h = world.getHeight(Heightmap.Type.WORLD_SURFACE_WG, x + dx, z + dz);
                if (Math.abs(h - surface) > 2) return false;
                BlockPos ground = new BlockPos(x + dx, h - 1, z + dz);
                if (!world.getFluidState(ground).isEmpty()) return false;
                if (!world.getFluidState(new BlockPos(x + dx, h, z + dz)).isEmpty()) return false;
            }
        }
        return true;
    }
}
