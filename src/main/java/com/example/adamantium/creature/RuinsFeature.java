package com.example.adamantium.creature;

import com.example.adamantium.AdamantiumMod;
import com.example.adamantium.golem.GolemRegistry;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.SpawnReason;
import net.minecraft.tileentity.LockableLootTileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.NoFeatureConfig;

/** Half buried ruins on the surface with 1-3 chests and 1-3 spider eaters. */
public class RuinsFeature extends Feature<NoFeatureConfig> {
    private static final int RARITY = 1100; // in chunks; a little rarer than villages
    // one letter per block; layers 0-1 are below ground
    private static final String[][] PLAN = {
        { // layer 0
            "                 ",
            "                 ",
            "  BMBMB   BMBBB  ",
            "  B           B  ",
            "  B           M  ",
            "  B           B  ",
            "  B           M  ",
            "  M           K  ",
            "  B           M  ",
            "  B           B  ",
            "  B           B  ",
            "  B           M  ",
            "  K           B  ",
            "  B           M  ",
            "  BKBBMMBBBBKKB  ",
            "                 ",
            "                 "
        },
        { // layer 1
            "      B B  B     ",
            "   B             ",
            "B BBBMB   BBKBB  ",
            "  BKKKKKKKKKKKB  ",
            "  BKKKKKKKKKKKB  ",
            "  MKKKKKKKKKKKB  ",
            "  BKKKKKKKKKKKB  ",
            "  BKKKKKKKKKKKB  ",
            "  BKKKKKKKKKKKK  ",
            "  BKKKKKKKKKKKB  ",
            "  BKKKKKKKKKKKB  ",
            "  BKKKKKKKKKKKB B",
            "  BKKKKKKKKKKKB  ",
            "B BKKKKKKKKKKKMM ",
            "  BBKBBBMBBBMBB  ",
            "                 ",
            "         B  B    "
        },
        { // layer 2
            "      B B  B     ",
            "   B             ",
            "B BBBKB   MBBKK  ",
            "  BBBBBBBBBKBBB  ",
            "  MKBKBKBKKMBBM  ",
            "  BBBBKBBKKKBMB  ",
            "  BKKKBMKBBKKKB  ",
            "  KBBBKKBKBBKBB  ",
            "  BBBBBMBBMBKBK  ",
            "  BBKKKBBBBKMBB  ",
            "  BKKKKKBKKKKBB  ",
            "  KBKKKBBKKBKMB B",
            "  BBMBBKBKBBBBK  ",
            "B BBMMBBBBKBBBBB ",
            "  BMBBBBBBBBBBB  ",
            "                 ",
            "         B  K    "
        },
        { // layer 3
            "                 ",
            "                 ",
            "  BMMBB   B BMB  ",
            "  B...K....B..B  ",
            "  M.KM......B.B  ",
            "  B..B..e....B   ",
            "  B......BBBBBB  ",
            "  B.M.e.......K  ",
            "  K.T...BBe...   ",
            "   ..B.BBB..T.   ",
            "   ...BBBB...BB  ",
            "  B....BBBB...B  ",
            "  B.B...TM..B.   ",
            "   ...........B  ",
            "  B BB MB KKBBB  ",
            "                 ",
            "                 "
        },
        { // layer 4
            "                 ",
            "                 ",
            "   BB B   B  MB  ",
            "   ...........B  ",
            "  M.M.........   ",
            "   ...........   ",
            "   ...........K  ",
            "  B...........B  ",
            "  B...........   ",
            "   ...........   ",
            "   .....L.....B  ",
            "  B...........B  ",
            "  K.K.......M.   ",
            "   ...........B  ",
            "  K BB KB KM  B  ",
            "                 ",
            "                 "
        },
        { // layer 5
            "                 ",
            "                 ",
            "    M B   B  BM  ",
            "   ...........B  ",
            "  B.B.........   ",
            "   ...........   ",
            "   ...........K  ",
            "  B...........B  ",
            "  B...........   ",
            "   ...........   ",
            "   ...........B  ",
            "  B...........B  ",
            "   .........B.   ",
            "   ...........B  ",
            "    M  BB  B  B  ",
            "                 ",
            "                 "
        },
        { // layer 6
            "                 ",
            "                 ",
            "    B BKB B      ",
            "   ...........   ",
            "  B.B.........   ",
            "   ...........   ",
            "   ...........B  ",
            "   ...........B  ",
            "  M...........   ",
            "   ...........   ",
            "   ...........B  ",
            "  K...........   ",
            "   .........B.   ",
            "   ...........   ",
            "    M   K  B  B  ",
            "                 ",
            "                 "
        },
        { // layer 7
            "                 ",
            "                 ",
            "                 ",
            "   ...........   ",
            "  K.L.........   ",
            "   ...........   ",
            "   ...........   ",
            "   ...........   ",
            "   ...........   ",
            "   ...........   ",
            "   ...........   ",
            "   ...........   ",
            "   .........B.   ",
            "   ...........   ",
            "                 ",
            "                 ",
            "                 "
        },
        { // layer 8
            "                 ",
            "                 ",
            "                 ",
            "                 ",
            "                 ",
            "                 ",
            "                 ",
            "                 ",
            "                 ",
            "                 ",
            "                 ",
            "                 ",
            "            L    ",
            "                 ",
            "                 ",
            "                 ",
            "                 "
        }
    };

    public RuinsFeature() {
        super(NoFeatureConfig.CODEC);
    }

    @Override
    public boolean place(ISeedReader world, ChunkGenerator generator, Random random, BlockPos chunk, NoFeatureConfig config) {
        if (random.nextInt(RARITY) != 0) return false;
        int x = chunk.getX() + 8;
        int z = chunk.getZ() + 8;
        int surface = world.getHeight(Heightmap.Type.WORLD_SURFACE_WG, x, z);
        BlockPos ground = new BlockPos(x, surface - 1, z);
        if (surface < 50 || !world.getFluidState(ground).isEmpty()) return false;
        for (int dx = -6; dx <= 6; dx += 12) {
            for (int dz = -6; dz <= 6; dz += 12) {
                if (Math.abs(world.getHeight(Heightmap.Type.WORLD_SURFACE_WG, x + dx, z + dz) - surface) > 4) return false;
            }
        }
        BlockPos origin = ground.below(2);
        int chests = 0;
        int eaters = 0;
        int wanted = 1 + random.nextInt(3);
        for (int y = 0; y < PLAN.length; y++) {
            for (int row = 0; row < PLAN[y].length; row++) {
                for (int column = 0; column < PLAN[y][row].length(); column++) {
                    char symbol = PLAN[y][row].charAt(column);
                    if (symbol == ' ') continue;
                    BlockPos pos = origin.offset(column - 8, y, row - 8);
                    switch (symbol) {
                        case 'B':
                            set(world, pos, GolemRegistry.BRICKS.get().defaultBlockState());
                            break;
                        case 'M':
                            set(world, pos, Blocks.MOSSY_COBBLESTONE.defaultBlockState());
                            break;
                        case 'K':
                            set(world, pos, Blocks.COBBLESTONE.defaultBlockState());
                            break;
                        case 'L':
                            set(world, pos, GolemRegistry.LAMP.get().defaultBlockState());
                            break;
                        case 'T':
                            // the first chest is certain, the others are not
                            if (chests == 0 || random.nextBoolean()) {
                                chests++;
                                set(world, pos, Blocks.CHEST.defaultBlockState());
                                LockableLootTileEntity.setLootTable(world, random, pos,
                                        new ResourceLocation(AdamantiumMod.MOD_ID, "chests/ancient_ruins"));
                            }
                            break;
                        default:
                            set(world, pos, Blocks.AIR.defaultBlockState());
                            if (symbol == 'e' && eaters < wanted) {
                                eaters++;
                                spawn(world, pos);
                            }
                    }
                }
            }
        }
        return true;
    }

    private void set(ISeedReader world, BlockPos pos, BlockState state) {
        world.setBlock(pos, state, 2);
    }

    private void spawn(ISeedReader world, BlockPos pos) {
        SpiderEaterEntity eater = CreatureRegistry.EATER.get().create(world.getLevel());
        if (eater == null) return;
        eater.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 0.0F, 0.0F);
        eater.finalizeSpawn(world, world.getCurrentDifficultyAt(pos), SpawnReason.STRUCTURE, null, null);
        eater.setPersistenceRequired();
        world.addFreshEntityWithPassengers(eater);
    }
}
