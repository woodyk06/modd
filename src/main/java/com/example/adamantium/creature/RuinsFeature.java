package com.example.adamantium.creature;

import com.example.adamantium.AdamantiumMod;
import com.example.adamantium.golem.DungeonBuilder;
import java.util.Random;
import net.minecraft.block.Blocks;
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
        {
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         "
        },
        {
            "KK    K  K               ",
            "                  K     K",
            "   K     KKKKKKK K       ",
            "       KKKKKKKKKKK       ",
            "K     KKKKKKKKKKKKKK     ",
            "     KKKKKKKKKKKKKKK     ",
            " K  KKKKKKKKKKKKKKKKK    ",
            "   KKKKKKKKKKKKKKKKKKK   ",
            "  KKKKKKKKKKKKKKKKKKKK   ",
            "  KKKKKKKKKKKKKKKKKKKKK  ",
            "  KKKKKKKKKKKKKKKKKKKKK  ",
            "  KKKKKKKKKKKKKKKKKKKKK  ",
            "  KKKKKKKKKKKKKKKKKKKKK  ",
            "KKKKKKKKKKKKKKKKKKKKKKK  ",
            "  KKKKKKKKKKKKKKKKKKKKK  ",
            "  KKKKKKKKKKKKKKKKKKKKK  ",
            "   KKKKKKKKKKKKKKKKKKK K ",
            "  KKKKKKKKKKKKKKKKKKKK   ",
            "    KKKKKKKKKKKKKKKKK    ",
            "   K KKKKKKKKKKKKKKK     ",
            "    K KKKKKKKKKKKKK      ",
            "    K  KKKKKKKKKKK       ",
            " K       KKKKKKK         ",
            "K  K                     ",
            "        KK            K  "
        },
        {
            "KX    K  X               ",
            "                  K     M",
            "   K     BKMBXXK K       ",
            "       BBBBBBBBBBB       ",
            "X     XBKKMBBMXKMBBM     ",
            "     BBBMKKXBMBBMBBB     ",
            " B  XBBXKBBBBBBBBXBBB    ",
            "   KBBKMBKMKBKXXBBMXBX   ",
            "  XBBXXBMMKXFXXMMBMBKB   ",
            "  KBBBBMKMFFFFFKMKBKBBM  ",
            "  XBMMBKBFFFFFFFBBBKKBX  ",
            "  MBMBBMBFFFFFFFXBBMKBX  ",
            "  BBBBBBFFFFFFFFFBBBBBB  ",
            "KMBBBXBMMFFFFFFFBXBXXBM  ",
            "  BBXBBKXFFFFFFFXMBBKBK  ",
            "  BBBXBKKBFFFFFKMXBXXBB  ",
            "   BMKBBXBBXFMXXXBMKKB B ",
            "  BBBMXXBKMMBKXBBKMXBX   ",
            "    BBKXMBBBBBBBBKKBX    ",
            "   M BBXMMKMBMBMKKBB     ",
            "    K BBBBXMBKMMBBB      ",
            "    X  BBBBBBBBBBM       ",
            " B       BBBBMXM         ",
            "M  M                     ",
            "        KX            B  "
        },
        {
            "                         ",
            "                         ",
            "         P.....P         ",
            "       BX.......BB       ",
            "      MX..........B      ",
            "     PBP....e....PXP     ",
            "    BBBB.........BBXB    ",
            "   ..PXPe.......ePBPM.   ",
            "   PPPPPP...K.K.......   ",
            "  .......PPP......RR...  ",
            "  ..........A.........M  ",
            "  .....K.BBBBBBB.......  ",
            "  B..T...BBBBBBB......B  ",
            "  B......BBBBBBB.....KX  ",
            "  M....X.BBBBBBBM..TM.M  ",
            "  B...XB.BBBBBBB..B...B  ",
            "   X.....BBBBBBB.....B   ",
            "   B.PRR.BBBBBBB.PBP.B   ",
            "    MBBXK.......XXBBB    ",
            "     PBP........RRBP     ",
            "      ..........M..      ",
            "       .B..M.B.MB.       ",
            "         MXXBBXB         ",
            "                         ",
            "                         "
        },
        {
            "                         ",
            "                         ",
            "         P.....P         ",
            "       MB.......MB       ",
            "      B...........B      ",
            "     PBP.........PBP     ",
            "    MBBB.........BBXB    ",
            "   ..PBP.........PBP..   ",
            "   ...................   ",
            "  ................R....  ",
            "  .....................  ",
            "  .....................  ",
            "  X.......FFFFF.......B  ",
            "  X.......FFFFF.......B  ",
            "  X.......FFFFF.......B  ",
            "  B.......FFFFF.......B  ",
            "   B......FFFFF......B   ",
            "   M.PRP.........PBP.B   ",
            "    BBBX.........BBBB    ",
            "     PBP........RPBP     ",
            "      .............      ",
            "       ...........       ",
            "         MBBMBBM         ",
            "                         ",
            "                         "
        },
        {
            "                         ",
            "                         ",
            "         P.....P         ",
            "       M........BX       ",
            "      X...........B      ",
            "     PXP.........PBP     ",
            "    .BBB.........BBB.    ",
            "   ..PXP.........PBP..   ",
            "   ...................   ",
            "  .....................  ",
            "  .....................  ",
            "  .....................  ",
            "  ....................X  ",
            "  X.........T.........B  ",
            "  B...................M  ",
            "  B........RRR........M  ",
            "   B......P...P......M   ",
            "   B.PBP.........PBP.M   ",
            "    BBBB.........BBB.    ",
            "     PBP.........PBP     ",
            "      .............      ",
            "       ...........       ",
            "         BXMBBXX         ",
            "                         ",
            "                         "
        },
        {
            "                         ",
            "                         ",
            "         P.....P         ",
            "       B..........       ",
            "      B...........B      ",
            "     PBP.........PB.     ",
            "    .XXX.........BBB.    ",
            "   ..PBP.........PBP..   ",
            "   ...................   ",
            "  .....................  ",
            "  .....................  ",
            "  .....................  ",
            "  .....................  ",
            "  B....................  ",
            "  ....................B  ",
            "  M.........R.........B  ",
            "   .......P...P......B   ",
            "   ...BP.........PXP..   ",
            "    .BBB.........XBB.    ",
            "     PBP.........PXP     ",
            "      .............      ",
            "       ...........       ",
            "         ..BBB..         ",
            "                         ",
            "                         "
        },
        {
            "                         ",
            "                         ",
            "         P.....P         ",
            "       ...........       ",
            "      B............      ",
            "     PBP.........PB.     ",
            "    .BBB.........BBB.    ",
            "   ..PXP.........PX...   ",
            "   ...................   ",
            "  .....................  ",
            "  .....................  ",
            "  .....................  ",
            "  .....................  ",
            "  .....................  ",
            "  .....................  ",
            "  ..........R.........X  ",
            "   .......P...P.......   ",
            "   ...BP.........PBP..   ",
            "    .BLB.........BBB.    ",
            "     PB..........PXP     ",
            "      .............      ",
            "       ...........       ",
            "         .......         ",
            "                         ",
            "                         "
        },
        {
            "                         ",
            "                         ",
            "         P.....P         ",
            "       ...........       ",
            "      .............      ",
            "     PBP.........PB.     ",
            "    .XBB.........BLB.    ",
            "   ..PBP.........PB...   ",
            "   ...................   ",
            "  .....................  ",
            "  .....................  ",
            "  .....................  ",
            "  .....................  ",
            "  .....................  ",
            "  .....................  ",
            "  .....................  ",
            "   .......L...L.......   ",
            "   ..............PB...   ",
            "    ..R..........BXB.    ",
            "     ............PBP     ",
            "      .............      ",
            "       ...........       ",
            "         .......         ",
            "                         ",
            "                         "
        },
        {
            "                         ",
            "                         ",
            "         BBBBBBB         ",
            "       ...........       ",
            "      .............      ",
            "     PBP............     ",
            "    .BBB..........R..    ",
            "   ..PBP..............   ",
            "   ...................   ",
            "  .....................  ",
            "  .....................  ",
            "  .....................  ",
            "  .....................  ",
            "  .....................  ",
            "  .....................  ",
            "  .....................  ",
            "   ...................   ",
            "   ..............PB...   ",
            "    .............XXB.    ",
            "     ............PBP     ",
            "      .............      ",
            "       ...........       ",
            "         .......         ",
            "                         ",
            "                         "
        },
        {
            "                         ",
            "                         ",
            "         L.BCB.L         ",
            "       ...........       ",
            "      .............      ",
            "     PBP............     ",
            "    .XBB.............    ",
            "   ...BP..............   ",
            "   ...................   ",
            "  .....................  ",
            "  .....................  ",
            "  .....................  ",
            "  .....................  ",
            "  .....................  ",
            "  .....................  ",
            "  .....................  ",
            "   ...................   ",
            "   ...............B...   ",
            "    .............BLB.    ",
            "     .............B.     ",
            "      .............      ",
            "       ...........       ",
            "         .......         ",
            "                         ",
            "                         "
        },
        {
            "                         ",
            "                         ",
            "         .......         ",
            "       ...........       ",
            "      .............      ",
            "     PB.............     ",
            "    .BBX.............    ",
            "   ...BP..............   ",
            "   ...................   ",
            "  .....................  ",
            "  .....................  ",
            "  .....................  ",
            "  .....................  ",
            "  .....................  ",
            "  .....................  ",
            "  .....................  ",
            "   ...................   ",
            "   ...................   ",
            "    ..............R..    ",
            "     ...............     ",
            "      .............      ",
            "       ...........       ",
            "         .......         ",
            "                         ",
            "                         "
        },
        {
            "                         ",
            "                         ",
            "         .......         ",
            "       ...........       ",
            "      .............      ",
            "     PB.............     ",
            "    .BLB.............    ",
            "   ...B...............   ",
            "   ...................   ",
            "  .....................  ",
            "  .....................  ",
            "  .....................  ",
            "  .....................  ",
            "  .....................  ",
            "  .....................  ",
            "  .....................  ",
            "   ...................   ",
            "   ...................   ",
            "    .................    ",
            "     ...............     ",
            "      .............      ",
            "       ...........       ",
            "         .......         ",
            "                         ",
            "                         "
        },
        {
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "      R                  ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         "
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
        ResourceLocation loot = new ResourceLocation(AdamantiumMod.MOD_ID, "chests/ancient_ruins");
        int chests = 0;
        int eaters = 0;
        int wanted = 1 + random.nextInt(3);
        for (int y = 0; y < PLAN.length; y++) {
            for (int row = 0; row < PLAN[y].length; row++) {
                for (int column = 0; column < PLAN[y][row].length(); column++) {
                    char symbol = PLAN[y][row].charAt(column);
                    if (symbol == ' ') continue;
                    BlockPos pos = origin.offset(column + (-12), y, row + (-12));
                    // the first chest is certain, the others are not
                    if (symbol == 'T' && chests > 0 && random.nextBoolean()) symbol = '.';
                    if (symbol == 'T') chests++;
                    DungeonBuilder.build(world, random, pos, symbol, loot);
                    if (y == 1) support(world, pos.below());
                    if (symbol == 'e' && eaters < wanted) {
                        eaters++;
                        DungeonBuilder.spawn(world, CreatureRegistry.EATER.get(), pos);
                    }
                    // the fallen champion guards the warriors' chronicle inside the ruins
                    if (symbol == 'A') DungeonBuilder.spawn(world, CreatureRegistry.CHAMPION.get(), pos);
                }
            }
        }
        return true;
    }

    /** Fills the gap under the floor, so the ruins never hang in the air on a slope. */
    private void support(ISeedReader world, BlockPos pos) {
        for (int i = 0; i < 6 && !world.getBlockState(pos).getMaterial().isSolid(); i++) {
            world.setBlock(pos, Blocks.COBBLESTONE.defaultBlockState(), 2);
            pos = pos.below();
        }
    }
}
