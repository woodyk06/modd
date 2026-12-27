package com.example.adamantium.lore;

import com.example.adamantium.golem.DungeonBuilder;
import com.example.adamantium.golem.GolemRegistry;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;

/**
 * The sealed passage in front of the Old City, a rare structure of its own. Every wall, floor and
 * ceiling block is sealed stone or a sealed lamp: both are unbreakable, in survival and in
 * creative. Only the gates themselves answer to the Key of Three Parts: the facade gate at dz 11
 * and the city gate in the far wall of the hall at dz 31.
 *
 * <p>Coordinates are relative to the structure origin: corridor (dz 12..16) -> stairs down one
 * block per step (dz 17..23) -> lower hall (dz 24..30), far wall with the city gate at dz 31.
 * The Seal Warden waits in the hall, the Old City begins beyond the gate.
 */
public final class SealedPassageBuilder {
    private static final int FOUNDATION = -14;
    private static final int FIRST_DZ = 12;
    private static final int LAST_DZ = 31;
    private static final int HALF_WIDTH = 7;

    private SealedPassageBuilder() {
    }

    public static void build(ISeedReader world, BlockPos origin, Random random) {
        BlockState stone = Lore.SEALED_STONE.get().defaultBlockState();
        BlockState lamp = Lore.SEALED_LAMP.get().defaultBlockState();
        BlockState air = Blocks.CAVE_AIR.defaultBlockState();

        // 1. Solid sealed volume from the foundation up to each section's ceiling, hollowed inside.
        for (int dz = FIRST_DZ; dz <= LAST_DZ; dz++) {
            int top = topFor(dz);
            for (int dx = -HALF_WIDTH; dx <= HALF_WIDTH; dx++) {
                for (int dy = FOUNDATION; dy <= top; dy++) {
                    BlockPos pos = origin.offset(dx, dy, dz);
                    if (world.getBlockState(pos).getBlock() == Blocks.BEDROCK) continue;
                    set(world, pos, interior(dx, dy, dz) ? air : stone);
                }
            }
        }

        // 2. Lamps set into the ceilings of the corridor and the stairs.
        set(world, origin.offset(0, 5, 14), lamp);
        set(world, origin.offset(0, 5, 16), lamp);
        set(world, origin.offset(0, 2, 19), lamp);
        set(world, origin.offset(0, -1, 22), lamp);

        // 3. Piers along both side walls of the lower hall (only sealed stone, never another block).
        for (int dz = 25; dz <= 29; dz += 2) {
            for (int dy = -6; dy <= -2; dy++) {
                set(world, origin.offset(-6, dy, dz), stone);
                set(world, origin.offset(6, dy, dz), stone);
            }
        }

        // 4. Lamps in the hall ceiling.
        int[][] ceilingLamps = {{-3, 25}, {3, 25}, {0, 27}, {-3, 29}, {3, 29}};
        for (int[] l : ceilingLamps) {
            set(world, origin.offset(l[0], -1, l[1]), lamp);
        }

        // 5. Amber diamond on the far wall, centred on (0, -4, 31), with a glowing heart.
        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = -7; dy <= -1; dy++) {
                int distance = Math.abs(dx) + Math.abs(dy + 4);
                if (distance == 3 || (dx == 0 && dy == -4)) {
                    set(world, origin.offset(dx, dy, 31), lamp);
                }
            }
        }

        // 5b. The archway into the Old City is sealed too: the same key opens this gate.
        BlockState gate = Lore.SEALED_PASSAGE.get().defaultBlockState();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -6; dy <= -3; dy++) {
                set(world, origin.offset(dx, dy, 31), gate);
            }
        }
        set(world, origin.offset(0, -2, 31), gate);

        // 6. The first enemy of the new stage.
        DungeonBuilder.spawn(world, GolemRegistry.WARDEN.get(), origin.offset(0, -6, 28));

        // 7. Beyond the hall: the Old City itself.
        OldCityBuilder.build(world, origin, random);
    }

    /**
     * Standalone variant used by the natural feature and by /adamantium sealed build and
     * /adamantium oldcity build: the same corridor, stairs, hall, city gate and Old City, plus
     * its own sealed facade and gate one block in front of the entrance (dz 11).
     * {@code origin} is the floor-block level of the corridor.
     */
    public static void buildStandalone(ISeedReader world, BlockPos origin, Random random) {
        build(world, origin, random);
        BlockState stone = Lore.SEALED_STONE.get().defaultBlockState();
        BlockState gate = Lore.SEALED_PASSAGE.get().defaultBlockState();
        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = 0; dy <= 5; dy++) {
                boolean door = Math.abs(dx) <= 1 && dy >= 1 && dy <= 4;
                set(world, origin.offset(dx, dy, 11), door ? gate : stone);
            }
        }
    }

    /** Highest block of the passage cross-section at this depth. */
    private static int topFor(int dz) {
        if (dz <= 16) return 5;
        if (dz <= 23) return 21 - dz;
        return -1;
    }

    /** Floor height of the stairs and the lower hall (corridor floor is 0). */
    private static int stairFloor(int dz) {
        return 16 - dz;
    }

    private static boolean interior(int dx, int dy, int dz) {
        if (dz <= 16) {
            return Math.abs(dx) <= 1 && dy >= 1 && dy <= 4;
        }
        if (dz <= 23) {
            int floor = stairFloor(dz);
            return Math.abs(dx) <= 1 && dy >= floor + 1 && dy <= floor + 4;
        }
        if (dz <= 30) {
            return Math.abs(dx) <= 6 && dy >= -6 && dy <= -2;
        }
        return false;
    }

    private static void set(ISeedReader world, BlockPos pos, BlockState state) {
        if (world.getBlockState(pos).getBlock() == Blocks.BEDROCK) return;
        world.setBlock(pos, state, 2);
    }
}
