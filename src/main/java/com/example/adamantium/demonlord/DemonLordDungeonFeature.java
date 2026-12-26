package com.example.adamantium.demonlord;

import com.example.adamantium.AdamantiumMod;
import com.example.adamantium.golem.CrystalClusterBlock;
import com.example.adamantium.golem.DungeonBuilder;
import com.example.adamantium.golem.GolemRegistry;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LanternBlock;
import net.minecraft.tileentity.LockableLootTileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.NoFeatureConfig;
import net.minecraft.world.server.ServerWorld;

/**
 * A sealed round arena of black stone on the surface, roofed by a low dome and
 * guarded by the Demon Lord. It is the rarest structure of the mod.
 */
public class DemonLordDungeonFeature extends Feature<NoFeatureConfig> {
    /** One placement attempt succeeds in roughly this many chunks (golem dungeon: 28). */
    private static final int RARITY = 150;
    /** Outer wall radius. Everything outside this is untouched. */
    private static final int RADIUS = 11;
    /** Interior walkable radius. */
    private static final double INNER = 9.3D;
    private static final double OUTER = 11.4D;
    /** Ceiling height relative to the floor block. */
    private static final int CEILING = 10;
    private static final int DOME_TOP = 15;

    private final BlockState air = Blocks.CAVE_AIR.defaultBlockState();

    public DemonLordDungeonFeature() {
        super(NoFeatureConfig.CODEC);
    }

    @Override
    public boolean place(ISeedReader world, ChunkGenerator generator, Random random, BlockPos chunk, NoFeatureConfig config) {
        if (random.nextInt(RARITY) != 0) return false;
        int x = chunk.getX() + 8;
        int z = chunk.getZ() + 8;
        int surface = world.getHeight(Heightmap.Type.WORLD_SURFACE_WG, x, z);
        if (surface < 56) return false;
        if (!flatAndDry(world, x, surface, z)) return false;

        BlockPos origin = new BlockPos(x, surface, z);
        return build(world, origin, random);
    }

    /**
     * Builds the whole arena with its floor at {@code origin} and remembers its position
     * in the world's arena registry. Also used by /adamantium arena build.
     */
    public boolean build(ISeedReader world, BlockPos origin, Random random) {
        ResourceLocation loot = new ResourceLocation(AdamantiumMod.MOD_ID, "chests/demon_lord_arena");

        // 1. shell: foundation, floor, walls, dome, hollow interior
        for (int dx = -RADIUS - 1; dx <= RADIUS + 1; dx++) {
            for (int dz = -RADIUS - 1; dz <= RADIUS + 1; dz++) {
                double dist = Math.sqrt(dx * dx + dz * dz);
                if (dist > OUTER) continue;
                boolean interior = dist <= INNER;

                // foundation under the floor so the arena never hangs over a slope
                for (int dy = -1; dy >= -8; dy--) {
                    BlockPos pos = origin.offset(dx, dy, dz);
                    if (world.getBlockState(pos).getBlock() == Blocks.BEDROCK) continue;
                    if (world.getBlockState(pos).getMaterial().isSolid()) continue;
                    set(world, pos, foundation(random));
                }
                // floor
                set(world, origin.offset(dx, 0, dz), floorBlock(dx, dz, dist, random));
                if (interior) {
                    for (int dy = 1; dy < CEILING; dy++) {
                        set(world, origin.offset(dx, dy, dz), air);
                    }
                }
                // ceiling at CEILING for the whole footprint; walls from floor to ceiling
                boolean ceilingRing = dist <= OUTER;
                boolean wall = !interior;
                for (int dy = 1; dy <= CEILING; dy++) {
                    if (dy < CEILING && wall) {
                        set(world, origin.offset(dx, dy, dz), wallBlock(dx, dy, dz, random));
                    } else if (dy == CEILING && ceilingRing) {
                        set(world, origin.offset(dx, dy, dz), roofBlock(dx, dy, dz, random, dist));
                    }
                }
                // dome shell above the ceiling
                int domeHeight = domeHeightFor(dist);
                for (int dy = CEILING + 1; dy <= domeHeight; dy++) {
                    set(world, origin.offset(dx, dy, dz), roofBlock(dx, dy, dz, random, dist));
                }
                // make sure nothing of the old terrain pokes through the dome
                if (domeHeight >= 0) {
                    for (int dy = domeHeight + 1; dy <= DOME_TOP + 8; dy++) {
                        BlockPos pos = origin.offset(dx, dy, dz);
                        if (!world.getBlockState(pos).isAir() && world.getBlockState(pos).getBlock() != Blocks.BEDROCK
                                && dy > DOME_TOP) {
                            set(world, pos, air);
                        }
                    }
                }
            }
        }

        // 2. floor inlays: central lamp, rune rings and radial lines
        set(world, origin, GolemRegistry.LAMP.get().defaultBlockState());

        // 3. six great pillars with chiseled capitals standing on the floor
        int[][] pillars = {{8, 0}, {4, 7}, {-4, 7}, {-8, 0}, {-4, -7}, {4, -7}};
        for (int[] p : pillars) {
            set(world, origin.offset(p[0], 0, p[1]), GolemRegistry.CHISELED.get().defaultBlockState());
            for (int dy = 1; dy < CEILING - 1; dy++) {
                set(world, origin.offset(p[0], dy, p[1]), GolemRegistry.PILLAR.get().defaultBlockState());
            }
            set(world, origin.offset(p[0], CEILING - 1, p[1]), GolemRegistry.CHISELED.get().defaultBlockState());
        }

        // 4. glowing crystal clusters growing out of the floor
        for (int i = 0; i < 8; i++) {
            double angle = Math.toRadians(22.5D + i * 45.0D);
            int dx = (int) Math.round(Math.cos(angle) * 6.2D);
            int dz = (int) Math.round(Math.sin(angle) * 6.2D);
            BlockPos pos = origin.offset(dx, 1, dz);
            if (world.getBlockState(pos).isAir() && world.getBlockState(pos.below()).getMaterial().isSolid()) {
                set(world, pos, GolemRegistry.CRYSTAL.get().defaultBlockState()
                        .setValue(CrystalClusterBlock.VARIANT, i % CrystalClusterBlock.VARIANTS));
            }
        }

        // 5. soul lanterns hanging from the ceiling
        int[][] lanterns = {{0, 0}, {4, 4}, {-4, 4}, {4, -4}, {-4, -4}};
        for (int[] l : lanterns) {
            set(world, origin.offset(l[0], CEILING - 1, l[1]),
                    Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
        }

        // 6. dark throne relief on the north wall, right behind the lord
        for (int dy = 2; dy <= 4; dy++) {
            set(world, origin.offset(0, dy, -10), Blocks.CRYING_OBSIDIAN.defaultBlockState());
            set(world, origin.offset(-1, dy, -10), Blocks.GILDED_BLACKSTONE.defaultBlockState());
            set(world, origin.offset(1, dy, -10), Blocks.GILDED_BLACKSTONE.defaultBlockState());
        }

        // 7. sealed adamantium gate on the south side, with a chiseled frame
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = 1; dy <= 4; dy++) {
                set(world, origin.offset(dx, dy, 10), GolemRegistry.BRICKS.get().defaultBlockState());
                set(world, origin.offset(dx, dy, 11), GolemRegistry.BRICKS.get().defaultBlockState());
            }
            for (int dy = 5; dy <= 6; dy++) {
                set(world, origin.offset(dx, dy, 10), GolemRegistry.CHISELED.get().defaultBlockState());
                set(world, origin.offset(dx, dy, 11), GolemRegistry.CHISELED.get().defaultBlockState());
            }
        }
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = 1; dy <= 4; dy++) {
                for (int dz = 10; dz <= 11; dz++) {
                    BlockPos frame = origin.offset(dx, dy, dz);
                    if (Math.abs(dx) == 2 && dy <= 5) {
                        set(world, frame, GolemRegistry.CHISELED.get().defaultBlockState());
                    }
                }
            }
            set(world, origin.offset(dx, 5, 10), GolemRegistry.CHISELED.get().defaultBlockState());
            set(world, origin.offset(dx, 5, 11), GolemRegistry.CHISELED.get().defaultBlockState());
        }

        // 8. two loot chests in the southern corners
        int[][] chests = {{-6, 7}, {6, 7}};
        for (int[] c : chests) {
            BlockPos pos = origin.offset(c[0], 1, c[1]);
            set(world, pos, Blocks.CHEST.defaultBlockState());
            LockableLootTileEntity.setLootTable(world, random, pos, loot);
        }

        // 9. the master of the arena rises in front of his throne
        BlockPos lordPos = origin.offset(0, 1, -6);
        DungeonBuilder.spawn(world, DemonLordRegistry.LORD.get(), lordPos);

        // remember the arena so /adamantium arena can find it later
        if (world instanceof ServerWorld) {
            DemonArenaData.get((ServerWorld) world).add(origin);
        }
        return true;
    }

    /** Height of the dome shell for a given horizontal distance, or -1 if outside the dome. */
    private static int domeHeightFor(double dist) {
        // stepped rings: each ring is 2 blocks lower than the previous one
        if (dist <= 3.6D) return DOME_TOP;
        if (dist <= 6.2D) return DOME_TOP - 1;
        if (dist <= 8.4D) return DOME_TOP - 2;
        if (dist <= 10.2D) return DOME_TOP - 3;
        if (dist <= OUTER) return CEILING;
        return -1;
    }

    private BlockState foundation(Random random) {
        int roll = random.nextInt(10);
        if (roll < 6) return Blocks.BLACKSTONE.defaultBlockState();
        if (roll < 8) return Blocks.POLISHED_BLACKSTONE.defaultBlockState();
        return Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
    }

    private BlockState wallBlock(int dx, int dy, int dz, Random random) {
        int roll = random.nextInt(100);
        if (roll < 5) return Blocks.GILDED_BLACKSTONE.defaultBlockState();
        if (roll < 9) return Blocks.CRYING_OBSIDIAN.defaultBlockState();
        if (roll < 15) return Blocks.OBSIDIAN.defaultBlockState();
        if (roll < 26) return Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
        if (roll < 58) return Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
        if (roll < 76) return Blocks.POLISHED_BLACKSTONE.defaultBlockState();
        if (roll < 86) return Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState();
        return Blocks.BLACKSTONE.defaultBlockState();
    }

    private BlockState roofBlock(int dx, int dy, int dz, Random random, double dist) {
        // the dome is a little more ornate than the walls
        int roll = random.nextInt(100);
        if (roll < 4) return Blocks.CRYING_OBSIDIAN.defaultBlockState();
        if (roll < 8) return Blocks.GILDED_BLACKSTONE.defaultBlockState();
        if (roll < 16) return Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState();
        if (roll < 34) return Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
        if (roll < 52) return Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
        if (roll < 70) return Blocks.POLISHED_BLACKSTONE.defaultBlockState();
        return Blocks.BLACKSTONE.defaultBlockState();
    }

    private BlockState floorBlock(int dx, int dz, double dist, Random random) {
        double angle = Math.atan2(dz, dx);
        if (dist <= 1.6D) return GolemRegistry.CHISELED.get().defaultBlockState();
        if (dist <= 4.2D) {
            // ring of polished stone with eight crying obsidian runes
            int sector = (int) Math.floor((angle + Math.PI) / (Math.PI / 4.0D));
            if (sector % 2 == 0) {
                double off = Math.abs(((angle + Math.PI) % (Math.PI / 4.0D)) - Math.PI / 8.0D);
                if (off > 0.28D && off < 0.5D) return Blocks.CRYING_OBSIDIAN.defaultBlockState();
            }
            return Blocks.POLISHED_BLACKSTONE.defaultBlockState();
        }
        if (dist <= 7.4D) {
            // adamantium tile ring crossed by eight black rays
            double ray = Math.abs(((angle + Math.PI) % (Math.PI / 4.0D)) - Math.PI / 8.0D);
            if (ray < 0.085D) return Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
            if (ray > 0.72D) return Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState();
            return GolemRegistry.TILES.get().defaultBlockState();
        }
        if (dist <= INNER) {
            if (random.nextInt(14) == 0) return Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
            return Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
        }
        // foot of the wall
        if (dist <= 10.2D) return GolemRegistry.BRICKS.get().defaultBlockState();
        return Blocks.POLISHED_BLACKSTONE.defaultBlockState();
    }

    /** Rejects water, sand and steep slopes: the arena needs a fairly flat, dry spot. */
    private boolean flatAndDry(ISeedReader world, int x, int surface, int z) {
        BlockPos centerGround = new BlockPos(x, surface - 1, z);
        BlockState center = world.getBlockState(centerGround);
        if (!world.getFluidState(centerGround).isEmpty()) return false;
        if (center.getBlock() == Blocks.SAND || center.getBlock() == Blocks.GRAVEL
                || center.getBlock() == Blocks.WATER || center.getBlock() == Blocks.SANDSTONE) {
            return false;
        }
        for (int dx = -RADIUS - 2; dx <= RADIUS + 2; dx += 4) {
            for (int dz = -RADIUS - 2; dz <= RADIUS + 2; dz += 4) {
                if (Math.sqrt(dx * dx + dz * dz) > RADIUS + 3.0D) continue;
                int h = world.getHeight(Heightmap.Type.WORLD_SURFACE_WG, x + dx, z + dz);
                if (Math.abs(h - surface) > 2) return false;
                BlockPos ground = new BlockPos(x + dx, h - 1, z + dz);
                if (!world.getFluidState(ground).isEmpty()) return false;
                if (!world.getFluidState(new BlockPos(x + dx, h, z + dz)).isEmpty()) return false;
            }
        }
        return true;
    }

    private static void set(ISeedReader world, BlockPos pos, BlockState state) {
        if (world.getBlockState(pos).getBlock() == Blocks.BEDROCK) return;
        world.setBlock(pos, state, 2);
    }
}
