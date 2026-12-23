package com.example.adamantium.golem;

import com.example.adamantium.AdamantiumMod;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.Direction;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.LanternBlock;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.tileentity.LockableLootTileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.NoFeatureConfig;

/** Throne hall with the golem, a treasury, a guardian crypt and an entrance stair. */
public class GolemDungeonFeature extends Feature<NoFeatureConfig> {
    private static final int RADIUS = 6;
    private static final int HEIGHT = 7; // floor at 0, ceiling at HEIGHT
    private static final int RARITY = 28; // one attempt succeeds in about this many chunks

    // floor plan, one block per letter; north (the entrance stairs) is at the top
    private static final String[][] PLAN = {
        { // height 0
            "          WWWWW          ",
            "          WWWWW          ",
            "          WWWWW          ",
            "          WWWWW          ",
            "          WWWWW          ",
            "          FFFFF          ",
            "          FFFFF          ",
            "          FFFFF          ",
            "          FFFFF          ",
            "          FFFFF          ",
            "      BFFFFFBFFFFFB      ",
            "      FBFFFFBFFFFBF      ",
            "      FFBFFFBFFFBFF      ",
            "FFFFFFFFFBFFBFFBFFFFFFFFF",
            "FFFFFFFFFFBFBFBFFFFFFFFFF",
            "FFFFFFFFFFFBBBFFFFFFFFFFF",
            "FFFFFFFFFFFFBFFFFFFFFFFFF",
            "FFFFFFFFFFFBBBFFFFFFFFFFF",
            "FFFFFFFFFFBFBFBFFFFFFFFFF",
            "FFFFFFFFFBFFBFFBFFFFFFFFF",
            "      FFBFFFBFFFBFF      ",
            "      FBFFFFBFFFFBF      ",
            "      BFFFFFBFFFFFB      "
        },
        { // height 1
            "          WWWWW          ",
            "          WWWWW          ",
            "          WWWWW          ",
            "          WWWWW          ",
            "          WSSSW          ",
            "          W...W          ",
            "          W...W          ",
            "          W...W          ",
            "          W...W          ",
            "          W...W          ",
            "      WWWWW...WWWWW      ",
            "      W...........W      ",
            "      W.B.......B.W      ",
            "WWWWWWW...........WWWWWWW",
            "W.....W...........W...BLW",
            "W.q.....................W",
            "W.......q...g...q......TW",
            "W.q.....................W",
            "WQ....W...BBBBB...W...BLW",
            "WWWWWWW.BBBBBBBBB.WWWWWWW",
            "      W..BBBBBBB..W      ",
            "      W..BBBBBBB.TW      ",
            "      WWWWWWWWWWWWW      "
        },
        { // height 2
            "          WWWWW          ",
            "          WWWWW          ",
            "          WWWWW          ",
            "          WSSSW          ",
            "          W...W          ",
            "          W...W          ",
            "          W...W          ",
            "          W...W          ",
            "          W...W          ",
            "          W...W          ",
            "      WWWWW...WWWWW      ",
            "      W...........W      ",
            "      W.B.......B.W      ",
            "WWWWWWW...........WWWWWWW",
            "W.....W...........W.....W",
            "W.......................W",
            "W.......................W",
            "W.......................W",
            "W.....W...........W.....W",
            "WWWWWWW.B.......B.WWWWWWW",
            "      W...B...B...W      ",
            "      W...BBBBB...W      ",
            "      WWWWWWWWWWWWW      "
        },
        { // height 3
            "          WWWWW          ",
            "          WWWWW          ",
            "          WSSSW          ",
            "          W...W          ",
            "          W...W          ",
            "          W...W          ",
            "          W...W          ",
            "          W...W          ",
            "          W...W          ",
            "          W...W          ",
            "      WWWWW...WWWWW      ",
            "      W...........W      ",
            "      W.L.......L.W      ",
            "WWWWWWW...........WWWWWWW",
            "WQ....W...........W.....W",
            "W.......................W",
            "W....................H..W",
            "W.......................W",
            "W.....W...........W.....W",
            "WWWWWWW.L.......L.WWWWWWW",
            "      W...B...B...W      ",
            "      W...BBLBB...W      ",
            "      WWWWWWWWWWWWW      "
        },
        { // height 4
            "          WWWWW          ",
            "          WSSSW          ",
            "          W...W          ",
            "          W...W          ",
            "          W...W          ",
            "          WWWWW          ",
            "          WWWWW          ",
            "          WWWWW          ",
            "          WWWWW          ",
            "          WWWWW          ",
            "      WWWWWWWWWWWWW      ",
            "      W...........W      ",
            "      W.B.......B.W      ",
            "WWWWWWW...H...H...WWWWWWW",
            "WQ...QW...........W.....W",
            "W.....W...........W.....W",
            "W.....W...........W..C..W",
            "W.....W...H...H...W.....W",
            "WQ...QW...........W.....W",
            "WWWWWWW.B.......B.WWWWWWW",
            "      W...L...L...W      ",
            "      W...BBBBB...W      ",
            "      WWWWWWWWWWWWW      "
        },
        { // height 5
            "          WSSSW          ",
            "          W...W          ",
            "          W...W          ",
            "          W...W          ",
            "          WWWWW          ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "      WWWWWWWWWWWWW      ",
            "      W...........W      ",
            "      W.B.......B.W      ",
            "WWWWWWW...C...C...WWWWWWW",
            "WWWWWWW...........WWWWWWW",
            "WWWWWWW...........WWWWWWW",
            "WWWWWWW...........WWWWWWW",
            "WWWWWWW...C...C...WWWWWWW",
            "WWWWWWW...........WWWWWWW",
            "WWWWWWW.B.......B.WWWWWWW",
            "      W...........W      ",
            "      W...BBBBB...W      ",
            "      WWWWWWWWWWWWW      "
        },
        { // height 6
            "          W...W          ",
            "          W...W          ",
            "          W...W          ",
            "          WWWWW          ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "      WWWWWWWWWWWWW      ",
            "      W...........W      ",
            "      W.B.......B.W      ",
            "      W...C...C...W      ",
            "      W...........W      ",
            "      W...........W      ",
            "      W...........W      ",
            "      W...C...C...W      ",
            "      W...........W      ",
            "      W.B.......B.W      ",
            "      W...........W      ",
            "      W...B.L.B...W      ",
            "      WWWWWWWWWWWWW      "
        },
        { // height 7
            "          WWWWW          ",
            "          WWWWW          ",
            "          WWWWW          ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "                         ",
            "      WWWWWWWWWWWWW      ",
            "      WWWWWWWWWWWWW      ",
            "      WWWWWWWWWWWWW      ",
            "      WWWWWWWWWWWWW      ",
            "      WWWWWWWWWWWWW      ",
            "      WWWWWWWWWWWWW      ",
            "      WWWWWWWWWWWWW      ",
            "      WWWWWWWWWWWWW      ",
            "      WWWWWWWWWWWWW      ",
            "      WWWWWWWWWWWWW      ",
            "      WWWWWWWWWWWWW      ",
            "      WWWWWWWWWWWWW      ",
            "      WWWWWWWWWWWWW      "
        }
    };

    public GolemDungeonFeature() {
        super(NoFeatureConfig.CODEC);
    }

    @Override
    public boolean place(ISeedReader world, ChunkGenerator generator, Random random, BlockPos chunk, NoFeatureConfig config) {
        if (random.nextInt(RARITY) != 0) return false;
        BlockPos origin = new BlockPos(chunk.getX() + 8, 12 + random.nextInt(28), chunk.getZ() + 8);
        if (!buried(world, origin)) return false;

        for (int y = 0; y < PLAN.length; y++) {
            for (int row = 0; row < PLAN[y].length; row++) {
                for (int column = 0; column < PLAN[y][row].length(); column++) {
                    char symbol = PLAN[y][row].charAt(column);
                    if (symbol != ' ') build(world, random, origin.offset(column + -12, y, row + (-16)), symbol);
                }
            }
        }
        return true;
    }

    private void build(ISeedReader world, Random random, BlockPos pos, char symbol) {
        BlockState old = world.getBlockState(pos);
        if (old.getBlock() == Blocks.BEDROCK) return;
        switch (symbol) {
            case 'F':
                world.setBlock(pos, floor(random), 2);
                break;
            case 'W':
                // openings made by caves stay open: they are ways in
                if (old.getMaterial().isSolid() || !old.getFluidState().isEmpty()) world.setBlock(pos, wall(random), 2);
                break;
            case 'B':
                world.setBlock(pos, GolemRegistry.BRICKS.get().defaultBlockState(), 2);
                break;
            case 'L':
                world.setBlock(pos, GolemRegistry.LAMP.get().defaultBlockState(), 2);
                break;
            case 'C':
                world.setBlock(pos, Blocks.CHAIN.defaultBlockState(), 2);
                break;
            case 'H':
                world.setBlock(pos, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true), 2);
                break;
            case 'Q':
                world.setBlock(pos, Blocks.COBWEB.defaultBlockState(), 2);
                break;
            case 'S':
                world.setBlock(pos, Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS.defaultBlockState()
                        .setValue(StairsBlock.FACING, Direction.NORTH), 2);
                break;
            case 'T':
                chest(world, random, pos);
                break;
            default:
                world.setBlock(pos, Blocks.CAVE_AIR.defaultBlockState(), 2);
                if (symbol == 'g') spawn(world, GolemRegistry.GOLEM.get(), pos);
                if (symbol == 'q') spawn(world, GolemRegistry.GUARDIAN.get(), pos);
        }
    }

    /** The room must be mostly inside rock, like a normal dungeon. */
    private boolean buried(ISeedReader world, BlockPos origin) {
        int solid = 0;
        int total = 0;
        for (int x = -RADIUS; x <= RADIUS; x += 3) {
            for (int z = -RADIUS; z <= RADIUS; z += 3) {
                for (int y : new int[] {0, HEIGHT}) {
                    total++;
                    if (world.getBlockState(origin.offset(x, y, z)).getMaterial().isSolid()) solid++;
                }
            }
        }
        return solid * 10 >= total * 8;
    }

    private BlockState floor(Random random) {
        return random.nextInt(3) == 0 ? Blocks.MOSSY_COBBLESTONE.defaultBlockState() : Blocks.COBBLESTONE.defaultBlockState();
    }

    private BlockState wall(Random random) {
        return random.nextInt(3) == 0 ? floor(random) : GolemRegistry.BRICKS.get().defaultBlockState();
    }

    private void chest(ISeedReader world, Random random, BlockPos pos) {
        world.setBlock(pos, Blocks.CHEST.defaultBlockState(), 2);
        LockableLootTileEntity.setLootTable(world, random, pos,
                new ResourceLocation(AdamantiumMod.MOD_ID, "chests/golem_dungeon"));
    }

    private void spawn(ISeedReader world, EntityType<? extends MobEntity> type, BlockPos pos) {
        MobEntity mob = type.create(world.getLevel());
        if (mob == null) return;
        mob.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 0.0F, 0.0F);
        mob.finalizeSpawn(world, world.getCurrentDifficultyAt(pos), SpawnReason.STRUCTURE, null, null);
        mob.setPersistenceRequired();
        world.addFreshEntityWithPassengers(mob);
    }
}
