package com.example.adamantium.lore;

import com.example.adamantium.golem.DungeonBuilder;
import com.example.adamantium.golem.GolemRegistry;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;

/**
 * The Old City beyond the Seal Warden's hall: the far wall of the hall (dz 31) opens in an
 * archway and a short street leads to a lamp-lit plaza with two empty houses, columns and the
 * Forgotten Sentinel waiting in the middle. Every block is unbreakable Old City stone, brick or
 * lamp. Coordinates are relative to the arena origin, exactly as in {@link SealedPassageBuilder}:
 * the hall floor sits at dy = -7, the walkable layer is dy -6..-2 and the ceiling is dy = -1.
 */
public final class OldCityBuilder {
    private static final int FIRST_DZ = 32;
    private static final int STREET_LAST_DZ = 41;
    private static final int PLAZA_LAST_DZ = 57;
    private static final int FAR_WALL_DZ = 58;
    private static final int FOUNDATION = -14;
    private static final int FLOOR = -7;
    private static final int ROOF = -1;
    private static final int STREET_HALF = 4;
    private static final int PLAZA_HALF = 10;

    private OldCityBuilder() {
    }

    public static void build(ISeedReader world, BlockPos origin, Random random) {
        BlockState stone = Lore.OLD_CITY_STONE.get().defaultBlockState();
        BlockState bricks = Lore.OLD_CITY_BRICKS.get().defaultBlockState();
        BlockState lamp = Lore.OLD_CITY_LAMP.get().defaultBlockState();
        BlockState air = Blocks.CAVE_AIR.defaultBlockState();

        // 1. Solid Old City volume: a narrow street that widens into the plaza, closed by a far wall.
        for (int dz = FIRST_DZ; dz <= FAR_WALL_DZ; dz++) {
            int half = dz <= STREET_LAST_DZ ? STREET_HALF : PLAZA_HALF;
            boolean open = dz <= PLAZA_LAST_DZ;
            for (int dx = -half; dx <= half; dx++) {
                for (int dy = FOUNDATION; dy <= ROOF; dy++) {
                    BlockPos pos = origin.offset(dx, dy, dz);
                    if (world.getBlockState(pos).getBlock() == Blocks.BEDROCK) continue;
                    BlockState state;
                    if (open && dy >= -6 && dy <= -2 && Math.abs(dx) <= half - 1) {
                        state = air;
                    } else if (dy == FLOOR) {
                        state = bricks;
                    } else {
                        state = stone;
                    }
                    set(world, pos, state);
                }
            }
        }

        // 2. Ceiling lamps along the street and across the plaza.
        int[][] ceilingLamps = {
                {0, 35}, {0, 39},
                {-6, 44}, {6, 44}, {-6, 50}, {0, 50}, {6, 50}, {-6, 55}, {6, 55}, {0, 56}
        };
        for (int[] l : ceilingLamps) {
            set(world, origin.offset(l[0], ROOF, l[1]), lamp);
        }

        // 3. Lamps set into the side walls of the street and the plaza.
        int[][] wallLamps = {
                {-4, -4, 36}, {4, -4, 36}, {-4, -4, 40}, {4, -4, 40},
                {-10, -4, 45}, {10, -4, 45}, {-10, -4, 53}, {10, -4, 53}
        };
        for (int[] l : wallLamps) {
            set(world, origin.offset(l[0], l[1], l[2]), lamp);
        }

        // 4. The far wall carries a pale lamp relief: two side lamps and a centre lamp above a bench.
        set(world, origin.offset(-4, -4, FAR_WALL_DZ), lamp);
        set(world, origin.offset(4, -4, FAR_WALL_DZ), lamp);
        set(world, origin.offset(0, -3, FAR_WALL_DZ), lamp);
        for (int dx = -2; dx <= 2; dx++) {
            set(world, origin.offset(dx, FLOOR, FAR_WALL_DZ), bricks);
            if (Math.abs(dx) <= 1) set(world, origin.offset(dx, -6, FAR_WALL_DZ), bricks);
        }

        // 5. Two roofless-feeling houses, one on each side of the plaza, doors facing north.
        house(world, origin, bricks, lamp, air, -8, -5, 44, 48, -7);
        house(world, origin, bricks, lamp, air, 5, 8, 44, 48, 7);

        // 6. Four plaza columns from floor to ceiling.
        int[][] columns = {{-4, 49}, {4, 49}, {-4, 55}, {4, 55}};
        for (int[] c : columns) {
            for (int dy = -6; dy <= -2; dy++) {
                set(world, origin.offset(c[0], dy, c[1]), bricks);
            }
            set(world, origin.offset(c[0], -3, c[1]), lamp);
        }

        // 7. The master of the Old City, waiting in the middle of the plaza.
        DungeonBuilder.spawn(world, GolemRegistry.SENTINEL.get(), origin.offset(0, -6, 52));
    }

    /**
     * Standalone variant used by /adamantium oldcity build: the same street, plaza and houses,
     * closed on the north side by an Old City wall with an arched entrance at dz 31.
     */
    public static void buildStandalone(ISeedReader world, BlockPos origin, Random random) {
        build(world, origin, random);
        BlockState stone = Lore.OLD_CITY_STONE.get().defaultBlockState();
        BlockState bricks = Lore.OLD_CITY_BRICKS.get().defaultBlockState();
        BlockState lamp = Lore.OLD_CITY_LAMP.get().defaultBlockState();
        BlockState air = Blocks.CAVE_AIR.defaultBlockState();
        int facade = FIRST_DZ - 1;
        for (int dx = -STREET_HALF; dx <= STREET_HALF; dx++) {
            for (int dy = FOUNDATION; dy <= ROOF; dy++) {
                boolean arch = Math.abs(dx) <= 1 && dy >= -6 && dy <= -2;
                BlockState state = stone;
                if (Math.abs(dx) >= 2 && Math.abs(dx) <= 3 && dy >= -6 && dy <= -2) state = bricks;
                if (Math.abs(dx) <= 2 && dy == -1) state = bricks;
                set(world, origin.offset(dx, dy, facade), arch ? air : state);
            }
        }
        // keystone lamp over the arch and a lamp on each brick pillar
        set(world, origin.offset(0, -1, facade), lamp);
        set(world, origin.offset(-3, -3, facade), lamp);
        set(world, origin.offset(3, -3, facade), lamp);
    }

    private static void house(ISeedReader world, BlockPos origin, BlockState bricks, BlockState lamp,
                              BlockState air, int minX, int maxX, int minZ, int maxZ, int doorX) {
        for (int dx = minX; dx <= maxX; dx++) {
            for (int dz = minZ; dz <= maxZ; dz++) {
                boolean perimeter = dx == minX || dx == maxX || dz == minZ || dz == maxZ;
                for (int dy = -6; dy <= -3; dy++) {
                    set(world, origin.offset(dx, dy, dz), perimeter ? bricks : air);
                }
                set(world, origin.offset(dx, -2, dz), bricks);
            }
        }
        // open doorway on the north side
        for (int dy = -6; dy <= -4; dy++) {
            set(world, origin.offset(doorX, dy, minZ), air);
        }
        // a lamp in the middle of the roof lights the house and the plaza around it
        int midX = (minX + maxX) / 2;
        int midZ = (minZ + maxZ) / 2;
        set(world, origin.offset(midX, -2, midZ), lamp);
    }

    private static void set(ISeedReader world, BlockPos pos, BlockState state) {
        if (world.getBlockState(pos).getBlock() == Blocks.BEDROCK) return;
        world.setBlock(pos, state, 2);
    }
}
