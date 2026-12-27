package com.example.adamantium.golem;

import com.example.adamantium.AdamantiumMod;
import java.util.Random;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.NoFeatureConfig;

/**
 * The Ancient Shrine: the keepers' separate underground sanctuary, distinct from the vault.
 * A round, crystal-roofed hall with an inlaid cross of chiseled stone, eight pillars, rings of
 * hanging lanterns and three arched side chapels holding the chests. The hall is built tall and
 * wide enough for the colossal Ancient Golem, which always waits at its centre.
 */
public class AncientDungeonFeature extends Feature<NoFeatureConfig> {
    private static final int SIZE = 49;
    private static final int CENTER = 24;
    private static final int LAYERS = 15;
    private static final int HEIGHT = 12; // floor at 0, ceiling at HEIGHT
    private static final int FLOOR_RADIUS = 18; // interior radius of the round hall
    private static final int WALL_RADIUS = FLOOR_RADIUS + 1; // outer face of the wall ring
    private static final int RARITY = 150; // much rarer than the vault

    private static final String[][] PLAN = buildPlan();

    public AncientDungeonFeature() {
        super(NoFeatureConfig.CODEC);
    }

    /** Builds the floor plan once: a circular shrine, an entrance stair and side chapels. */
    private static String[][] buildPlan() {
        final int floor2 = FLOOR_RADIUS * FLOOR_RADIUS;
        final int wall2 = WALL_RADIUS * WALL_RADIUS;
        char[][][] grid = new char[LAYERS][SIZE][SIZE];
        for (int l = 0; l < LAYERS; l++) {
            for (int r = 0; r < SIZE; r++) {
                for (int c = 0; c < SIZE; c++) grid[l][r][c] = ' ';
            }
        }

        // ---- round hall: inlaid floor, walls, crystal-patched ceiling and thick roof ----
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                int dr = r - CENTER;
                int dc = c - CENTER;
                int d2 = dr * dr + dc * dc;
                if (d2 > wall2) continue;
                // floor
                if (d2 <= floor2) {
                    char floor;
                    if (d2 <= 3 * 3) floor = 'C';
                    else if (dr == 0 || dc == 0) floor = 'C';
                    else if (d2 <= 10 * 10) floor = 'F';
                    else floor = (Math.max(Math.abs(dr), Math.abs(dc)) % 3 == 0) ? 'X' : 'F';
                    if ((floor == 'F' || floor == 'X') && (r * 11 + c * 29) % 23 == 0) floor = 'M';
                    grid[0][r][c] = floor;
                } else {
                    grid[0][r][c] = 'B';
                }
                // interior air and wall ring
                for (int l = 1; l < HEIGHT; l++) {
                    if (d2 <= floor2) {
                        grid[l][r][c] = '.';
                    } else {
                        grid[l][r][c] = ((r * 7 + c * 13 + l * 5) % 9 == 0) ? 'X' : 'W';
                    }
                }
                // ceiling with a chiseled centre medallion and a lamp
                if (d2 <= 7 * 7) {
                    grid[HEIGHT][r][c] = 'C';
                } else {
                    grid[HEIGHT][r][c] = ((r + c) % 7 == 0) ? 'X' : 'B';
                }
                if (r == CENTER && c == CENTER) grid[HEIGHT][r][c] = 'L';
                // roof
                for (int l = HEIGHT + 1; l < LAYERS; l++) {
                    grid[l][r][c] = ((r * 3 + c * 5 + l) % 6 == 0) ? 'X' : 'W';
                }
            }
        }

        // ---- eight pillars around the dais ----
        int[][] pillars = {{9, 9}, {9, -9}, {-9, 9}, {-9, -9}, {13, 0}, {-13, 0}, {0, 13}, {0, -13}};
        for (int[] p : pillars) {
            for (int l = 1; l < HEIGHT; l++) grid[l][CENTER + p[0]][CENTER + p[1]] = 'P';
        }

        // ---- three arched side chapels: east, west and south ----
        chapel(grid, 20, 28, 37, 47);
        chapel(grid, 20, 28, 1, 11);
        chapel(grid, 37, 47, 20, 28);

        // ---- entrance stair on the north side ----
        for (int r = 0; r <= 10; r++) {
            for (int c = 19; c <= 29; c++) {
                if (grid[0][r][c] == ' ') grid[0][r][c] = 'B';
            }
            for (int c = 20; c <= 28; c++) {
                int dr = r - CENTER;
                int dc = c - CENTER;
                if (dr * dr + dc * dc > floor2) grid[0][r][c] = ((r + c) % 5 == 0) ? 'X' : 'F';
            }
        }
        for (int l = 1; l <= 7; l++) {
            int stairRow = 5 - l;
            for (int r = 0; r <= 10; r++) {
                for (int c = 19; c <= 29; c++) {
                    int dr = r - CENTER;
                    int dc = c - CENTER;
                    int d2 = dr * dr + dc * dc;
                    if (d2 <= floor2) continue; // the hall keeps its own air and walls here
                    boolean side = c == 19 || c == 29;
                    if (side) {
                        grid[l][r][c] = 'W';
                    } else if (l <= 5 && r < stairRow) {
                        grid[l][r][c] = 'W';
                    } else if (l <= 5 && r == stairRow) {
                        grid[l][r][c] = 'S';
                    } else {
                        grid[l][r][c] = '.';
                    }
                }
            }
        }
        // roof of the stair corridor
        for (int l = 8; l < LAYERS; l++) {
            for (int r = 0; r <= 10; r++) {
                for (int c = 19; c <= 29; c++) {
                    int dr = r - CENTER;
                    int dc = c - CENTER;
                    if (dr * dr + dc * dc > floor2 && grid[l][r][c] == ' ') {
                        grid[l][r][c] = ((r * 3 + c * 5 + l) % 6 == 0) ? 'X' : 'W';
                    }
                }
            }
        }

        // ---- crystal clusters around the dais and hanging lanterns ----
        int[][] crystals = {{4, 5}, {4, -5}, {-4, 5}, {-4, -5}, {5, 4}, {5, -4}, {-5, 4}, {-5, -4}};
        for (int[] p : crystals) grid[1][CENTER + p[0]][CENTER + p[1]] = 'R';
        grid[1][CENTER + 6][CENTER] = 'R';
        grid[1][CENTER - 6][CENTER] = 'R';
        grid[1][CENTER][CENTER + 6] = 'R';
        grid[1][CENTER][CENTER - 6] = 'R';
        int[][] lanterns = {{0, 0}, {6, 0}, {-6, 0}, {0, 6}, {0, -6}, {5, 5}, {5, -5}, {-5, 5}, {-5, -5}};
        for (int[] p : lanterns) {
            grid[HEIGHT - 1][CENTER + p[0]][CENTER + p[1]] = 'N';
            grid[HEIGHT - 2][CENTER + p[0]][CENTER + p[1]] = 'H';
        }

        // ---- the keepers' treasures and their guardians ----
        grid[1][CENTER][CENTER] = 'A';
        // east chapel
        grid[1][CENTER][CENTER + 22] = 'T';
        grid[1][CENTER - 2][CENTER + 21] = 'R';
        grid[1][CENTER + 2][CENTER + 21] = 'R';
        grid[1][CENTER + 2][CENTER + 20] = 'q';
        // west chapel
        grid[1][CENTER][CENTER - 22] = 'T';
        grid[1][CENTER - 2][CENTER - 21] = 'R';
        grid[1][CENTER + 2][CENTER - 21] = 'R';
        grid[1][CENTER + 2][CENTER - 20] = 'q';
        // south chapel
        grid[1][CENTER + 22][CENTER] = 'T';
        grid[1][CENTER + 21][CENTER - 2] = 'R';
        grid[1][CENTER + 21][CENTER + 2] = 'R';
        grid[1][CENTER + 20][CENTER - 1] = 'q';
        grid[1][CENTER + 20][CENTER + 1] = 'q';

        String[][] plan = new String[LAYERS][SIZE];
        for (int l = 0; l < LAYERS; l++) {
            for (int r = 0; r < SIZE; r++) {
                plan[l][r] = new String(grid[l][r]);
            }
        }
        return plan;
    }

    /**
     * A small arched chapel attached to the round hall. Cells inside the hall are left untouched,
     * so the chapel opens into it through the curved wall; a lower ceiling covers only the
     * part that sticks out of the hall.
     */
    private static void chapel(char[][][] grid, int r0, int r1, int c0, int c1) {
        int floor2 = FLOOR_RADIUS * FLOOR_RADIUS;
        for (int r = r0; r <= r1; r++) {
            for (int c = c0; c <= c1; c++) {
                int dr = r - CENTER;
                int dc = c - CENTER;
                int d2 = dr * dr + dc * dc;
                boolean border = r == r0 || r == r1 || c == c0 || c == c1;
                boolean outsideHall = d2 > floor2;
                if (grid[0][r][c] == ' ' || (outsideHall && !border && grid[0][r][c] != 'F' && grid[0][r][c] != 'X')) {
                    grid[0][r][c] = border ? 'B' : (((r + c) % 4 == 0) ? 'X' : 'F');
                }
                for (int l = 1; l <= 4; l++) {
                    if (!border) {
                        grid[l][r][c] = '.';
                    } else if (outsideHall) {
                        grid[l][r][c] = ((r * 7 + c * 13 + l * 5) % 9 == 0) ? 'X' : 'W';
                    }
                }
                for (int l = 5; l < LAYERS; l++) {
                    if (!outsideHall) continue;
                    if (l == 5) {
                        grid[l][r][c] = ((r + c) % 5 == 0) ? 'X' : 'B';
                    } else {
                        grid[l][r][c] = ((r * 3 + c * 5 + l) % 6 == 0) ? 'X' : 'W';
                    }
                }
            }
        }
    }

    @Override
    public boolean place(ISeedReader world, ChunkGenerator generator, Random random, BlockPos chunk, NoFeatureConfig config) {
        if (random.nextInt(RARITY) != 0) return false;
        BlockPos origin = new BlockPos(chunk.getX() + 8, 8 + random.nextInt(24), chunk.getZ() + 8);
        if (!buried(world, origin)) return false;

        ResourceLocation loot = new ResourceLocation(AdamantiumMod.MOD_ID, "chests/ancient_dungeon");
        for (int y = 0; y < PLAN.length; y++) {
            for (int row = 0; row < PLAN[y].length; row++) {
                for (int column = 0; column < PLAN[y][row].length(); column++) {
                    char symbol = PLAN[y][row].charAt(column);
                    if (symbol == ' ') continue;
                    BlockPos pos = origin.offset(column - CENTER, y, row - 21);
                    DungeonBuilder.build(world, random, pos, symbol, loot);
                    if (symbol == 'q') DungeonBuilder.spawn(world, GolemRegistry.GUARDIAN.get(), pos);
                    if (symbol == 'A') DungeonBuilder.spawn(world, GolemRegistry.ANCIENT.get(), pos);
                }
            }
        }
        return true;
    }

    /** The shrine must be mostly inside rock, well below the surface. */
    private boolean buried(ISeedReader world, BlockPos origin) {
        int solid = 0;
        int total = 0;
        for (int x = -20; x <= 20; x += 4) {
            for (int z = -18; z <= 26; z += 4) {
                for (int y : new int[] {0, HEIGHT, HEIGHT + 2}) {
                    total++;
                    if (world.getBlockState(origin.offset(x, y, z)).getMaterial().isSolid()) solid++;
                }
            }
        }
        return solid * 10 >= total * 8;
    }
}
