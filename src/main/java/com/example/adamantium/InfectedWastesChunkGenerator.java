package com.example.adamantium;

import com.mojang.serialization.Codec;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.RotatedPillarBlock;
import net.minecraft.state.properties.DoorHingeSide;
import net.minecraft.state.properties.DoubleBlockHalf;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.WorldGenRegistries;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.IWorld;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeContainer;
import net.minecraft.world.biome.provider.SingleBiomeProvider;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.chunk.IChunk;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.gen.WorldGenRegion;
import net.minecraft.world.gen.feature.structure.StructureManager;
import net.minecraft.world.gen.settings.DimensionStructuresSettings;

/**
 * Finite (1000 x 1000) Infected Wastes world: rolling infected terrain, diverse infected trees
 * and a single very tall tower with a closed dark-doored chamber on top.
 */
public class InfectedWastesChunkGenerator extends ChunkGenerator {
    public static final Codec<InfectedWastesChunkGenerator> CODEC =
            Codec.unit(() -> new InfectedWastesChunkGenerator(0L));
    /** World spans block coordinates [-500, 500) on both horizontal axes. */
    public static final int HALF_SIZE = 500;
    private static final int ROOM_HEIGHT = 112;

    private final long seed;

    public InfectedWastesChunkGenerator(long seed) {
        super(new SingleBiomeProvider(InfectedDimension.BIOME::get), new DimensionStructuresSettings(false));
        this.seed = seed;
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    @Override
    public ChunkGenerator withSeed(long seed) {
        return new InfectedWastesChunkGenerator(seed);
    }

    /** Highest solid terrain block (without trees/buildings) for a column. */
    public static int height(long seed, int x, int z) {
        double a = x * 0.021D + z * 0.013D;
        double b = x * 0.047D - z * 0.039D;
        double c = x * 0.008D - z * 0.010D + (seed % 1000L) * 0.0011D;
        double value = 62.0D + 7.0D * Math.sin(c * 6.0D) * Math.cos(a * 3.0D)
                + 4.0D * Math.sin(a + b * 0.7D) + 2.0D * Math.cos(b * 1.7D);
        int top = (int) Math.floor(value);
        return Math.max(46, Math.min(82, top));
    }

    private static long hash(long seed, int x, int y, int z) {
        long h = seed + x * 0x9E3779B97F4A7C15L + y * 0xC2B2AE3D27D4EB4FL + z * 0x165667B19E3779F9L;
        h ^= h >>> 33;
        h *= 0xFF51AFD7ED558CCDL;
        h ^= h >>> 33;
        h *= 0xC4CEB9FE1A85EC53L;
        h ^= h >>> 33;
        return h;
    }

    private static BlockState infected(Block block, int stage) {
        return block.defaultBlockState().setValue(InfectedBlock.STAGE, stage);
    }

    private static int stageAt(long seed, int x, int z) {
        // Only a few pockets glow and call monsters, so the wastes stay calm and quiet.
        return (hash(seed, x >> 4, 77, z >> 4) & 15L) == 15L ? 1 : 0;
    }

    private static BlockState groundState(long seed, int x, int y, int z) {
        int top = height(seed, x, z);
        if (y > top) {
            return Blocks.AIR.defaultBlockState();
        }
        if (y == 0) {
            return Blocks.BEDROCK.defaultBlockState();
        }
        int depth = top - y;
        if (depth <= 3) {
            return infected(AdamantiumMod.INFECTED_DIRT.get(), stageAt(seed, x, z));
        }
        long r = hash(seed, x, y, z) % 1000L;
        if (r < 14L) {
            return infected(AdamantiumMod.INFECTED_ORE.get(), 0);
        }
        if (r < 34L) {
            return infected(AdamantiumMod.INFECTED_COBBLESTONE.get(), 0);
        }
        return infected(AdamantiumMod.INFECTED_STONE.get(), stageAt(seed, x, z));
    }

    @Override
    public void createBiomes(Registry<Biome> registry, IChunk chunk) {
        // The modded biome lives in the global Forge biome registry. Using the registry supplied by
        // the datapack-loaded world would write id -1 for it and leave clients with an invalid biome.
        ChunkPrimer primer = (ChunkPrimer) chunk;
        primer.setBiomes(new BiomeContainer(WorldGenRegistries.BIOME, chunk.getPos(), getBiomeSource()));
    }

    @Override
    public void fillFromNoise(IWorld world, StructureManager structures, IChunk chunk) {
        long s = world instanceof net.minecraft.world.ISeedReader
                ? ((net.minecraft.world.ISeedReader) world).getSeed() : this.seed;
        ChunkPos cp = chunk.getPos();
        int baseX = cp.x << 4;
        int baseZ = cp.z << 4;
        BlockPos.Mutable pos = new BlockPos.Mutable();

        // Chunks completely outside the finite 1000x1000 world stay empty void.
        if (baseX + 15 < -HALF_SIZE || baseX >= HALF_SIZE || baseZ + 15 < -HALF_SIZE || baseZ >= HALF_SIZE) {
            return;
        }

        for (int lx = 0; lx < 16; lx++) {
            int x = baseX + lx;
            for (int lz = 0; lz < 16; lz++) {
                int z = baseZ + lz;
                if (x < -HALF_SIZE || x >= HALF_SIZE || z < -HALF_SIZE || z >= HALF_SIZE) {
                    continue;
                }
                int top = height(s, x, z);
                for (int y = 0; y <= top; y++) {
                    pos.set(x, y, z);
                    chunk.setBlockState(pos, groundState(s, x, y, z), false);
                }
                // Sparse infected grass cover with a few energy growths.
                long r = hash(s, x, 13, z) & 1023L;
                if (r < 52L) {
                    pos.set(x, top + 1, z);
                    chunk.setBlockState(pos, AdamantiumMod.INFECTED_GRASS.get().defaultBlockState(), false);
                } else if (r < 58L) {
                    pos.set(x, top + 1, z);
                    chunk.setBlockState(pos, AdamantiumMod.ENERGY_GROWTH.get().defaultBlockState(), false);
                }
            }
        }

        // Trees: kept away from chunk borders so canopies never need to spill into neighbours.
        Random random = new Random(hash(s, cp.x, 31, cp.z));
        for (int lx = 4; lx <= 11; lx++) {
            for (int lz = 4; lz <= 11; lz++) {
                if (random.nextFloat() < 0.028F) {
                    placeTree(chunk, baseX, baseZ, s, baseX + lx, baseZ + lz, random);
                }
            }
        }

        // The single tower occupies a 13x13 area in the very centre of the world.
        int base = height(s, 0, 0);
        int roomY = base + ROOM_HEIGHT;
        for (int x = -6; x <= 6; x++) {
            int lx = x - baseX;
            if (lx < 0 || lx > 15 || x < -HALF_SIZE || x >= HALF_SIZE) {
                continue;
            }
            for (int z = -6; z <= 6; z++) {
                int lz = z - baseZ;
                if (lz < 0 || lz > 15 || z < -HALF_SIZE || z >= HALF_SIZE) {
                    continue;
                }
                for (int y = 0; y <= roomY + 16; y++) {
                    BlockState state = towerBlock(x, y, z, base, roomY);
                    if (state != null) {
                        pos.set(x, y, z);
                        chunk.setBlockState(pos, state, false);
                    }
                }
            }
        }

        Heightmap.primeHeightmaps(chunk, EnumSet.of(Heightmap.Type.WORLD_SURFACE_WG,
                Heightmap.Type.WORLD_SURFACE, Heightmap.Type.MOTION_BLOCKING,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES));
    }

    private static void setTree(IChunk chunk, int baseX, int baseZ, BlockPos.Mutable pos,
            int x, int y, int z, BlockState state, boolean onlyAir) {
        int lx = x - baseX;
        int lz = z - baseZ;
        if (lx < 0 || lx > 15 || lz < 0 || lz > 15 || y < 1 || y > 240) {
            return;
        }
        pos.set(x, y, z);
        if (onlyAir && !chunk.getBlockState(pos).isAir()) {
            return;
        }
        chunk.setBlockState(pos, state, false);
    }

    private static void placeTree(IChunk chunk, int baseX, int baseZ, long seed, int x, int z, Random random) {
        // Keep the tower surroundings clear.
        if (Math.abs(x) <= 8 && Math.abs(z) <= 8) {
            return;
        }
        if (x < -HALF_SIZE + 4 || x > HALF_SIZE - 5 || z < -HALF_SIZE + 4 || z > HALF_SIZE - 5) {
            return;
        }
        int ground = height(seed, x, z) + 1;
        List<InfectedWoodRegistry.WoodSet> sets = InfectedWoodRegistry.sets();
        int kind = random.nextInt(100);
        int wood;
        if (kind < 24) {
            wood = 0; // oak
        } else if (kind < 44) {
            wood = 1; // spruce
        } else if (kind < 60) {
            wood = 2; // birch
        } else if (kind < 74) {
            wood = 3; // jungle
        } else if (kind < 88) {
            wood = 4; // acacia
        } else {
            wood = 5; // dark oak
        }
        Block logBlock = sets.get(wood).log.get();
        Block leafBlock = sets.get(wood).leaves.get();
        BlockState log = logBlock.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState leaves = leafBlock.defaultBlockState()
                .setValue(LeavesBlock.PERSISTENT, true).setValue(LeavesBlock.DISTANCE, 1);
        BlockPos.Mutable pos = new BlockPos.Mutable();

        switch (wood) {
            case 0: { // oak
                int h = 4 + random.nextInt(3);
                for (int dy = 0; dy < h; dy++) {
                    setTree(chunk, baseX, baseZ, pos, x, ground + dy, z, log, false);
                }
                int topY = ground + h;
                for (int dy = -2; dy <= 1; dy++) {
                    int r = dy <= -1 ? 2 : 1;
                    for (int dx = -r; dx <= r; dx++) {
                        for (int dz = -r; dz <= r; dz++) {
                            if (r == 2 && Math.abs(dx) == 2 && Math.abs(dz) == 2
                                    && (dy == -2 || random.nextBoolean())) {
                                continue;
                            }
                            setTree(chunk, baseX, baseZ, pos, x + dx, topY + dy, z + dz, leaves, true);
                        }
                    }
                }
                break;
            }
            case 1: { // spruce, conical
                int h = 8 + random.nextInt(4);
                for (int dy = 0; dy < h; dy++) {
                    setTree(chunk, baseX, baseZ, pos, x, ground + dy, z, log, false);
                }
                for (int dy = 2; dy <= h; dy++) {
                    int r = Math.max(0, (h + 1 - dy) / 2);
                    for (int dx = -r; dx <= r; dx++) {
                        for (int dz = -r; dz <= r; dz++) {
                            if (r > 0 && Math.abs(dx) == r && Math.abs(dz) == r) {
                                continue;
                            }
                            setTree(chunk, baseX, baseZ, pos, x + dx, ground + dy, z + dz, leaves, true);
                        }
                    }
                }
                break;
            }
            case 2: { // birch
                int h = 5 + random.nextInt(2);
                for (int dy = 0; dy < h; dy++) {
                    setTree(chunk, baseX, baseZ, pos, x, ground + dy, z, log, false);
                }
                int topY = ground + h;
                for (int dy = -2; dy <= 1; dy++) {
                    int r = dy <= -1 ? 2 : 1;
                    for (int dx = -r; dx <= r; dx++) {
                        for (int dz = -r; dz <= r; dz++) {
                            if (r == 2 && Math.abs(dx) == 2 && Math.abs(dz) == 2) {
                                continue;
                            }
                            setTree(chunk, baseX, baseZ, pos, x + dx, topY + dy, z + dz, leaves, true);
                        }
                    }
                }
                break;
            }
            case 3: { // jungle, tall and broad
                int h = 9 + random.nextInt(4);
                for (int dy = 0; dy < h; dy++) {
                    setTree(chunk, baseX, baseZ, pos, x, ground + dy, z, log, false);
                }
                int topY = ground + h;
                for (int dy = -1; dy <= 2; dy++) {
                    int r = dy <= 0 ? 3 : dy == 1 ? 2 : 1;
                    for (int dx = -r; dx <= r; dx++) {
                        for (int dz = -r; dz <= r; dz++) {
                            if (r == 3 && Math.abs(dx) == 3 && Math.abs(dz) == 3 && (dy < 0 || random.nextBoolean())) {
                                continue;
                            }
                            setTree(chunk, baseX, baseZ, pos, x + dx, topY + dy, z + dz, leaves, true);
                        }
                    }
                }
                break;
            }
            case 4: { // acacia, leaning branch with a flat crown
                int h = 5 + random.nextInt(2);
                for (int dy = 0; dy < h; dy++) {
                    setTree(chunk, baseX, baseZ, pos, x, ground + dy, z, log, false);
                }
                int bx = x;
                int bz = z;
                int by = ground + h - 1;
                int dirX = random.nextBoolean() ? 1 : -1;
                int dirZ = random.nextBoolean() ? 1 : -1;
                int len = 1 + random.nextInt(2);
                for (int i = 0; i < len; i++) {
                    if (random.nextBoolean()) {
                        bx += dirX;
                    } else {
                        bz += dirZ;
                    }
                    by++;
                    setTree(chunk, baseX, baseZ, pos, bx, by, bz, log, false);
                }
                for (int dy = 0; dy <= 1; dy++) {
                    int r = dy == 0 ? 2 : 1;
                    for (int dx = -r; dx <= r; dx++) {
                        for (int dz = -r; dz <= r; dz++) {
                            if (r == 2 && Math.abs(dx) == 2 && Math.abs(dz) == 2 && (dy == 0 || random.nextBoolean())) {
                                continue;
                            }
                            setTree(chunk, baseX, baseZ, pos, bx + dx, by + 1 + dy, bz + dz, leaves, true);
                        }
                    }
                }
                break;
            }
            default: { // dark oak, massive crown
                int h = 6 + random.nextInt(2);
                for (int dy = 0; dy < h; dy++) {
                    setTree(chunk, baseX, baseZ, pos, x, ground + dy, z, log, false);
                    if (dy < 2) {
                        setTree(chunk, baseX, baseZ, pos, x + 1, ground + dy, z, log, false);
                        setTree(chunk, baseX, baseZ, pos, x, ground + dy, z + 1, log, false);
                        setTree(chunk, baseX, baseZ, pos, x + 1, ground + dy, z + 1, log, false);
                    }
                }
                int topY = ground + h;
                for (int dy = -1; dy <= 2; dy++) {
                    int r = dy <= 0 ? 3 : dy == 1 ? 2 : 1;
                    for (int dx = -r; dx <= r; dx++) {
                        for (int dz = -r; dz <= r; dz++) {
                            if (r == 3 && Math.abs(dx) == 3 && Math.abs(dz) == 3 && (dy < 0 || random.nextBoolean())) {
                                continue;
                            }
                            setTree(chunk, baseX, baseZ, pos, x + dx, topY + dy, z + dz, leaves, true);
                        }
                    }
                }
                break;
            }
        }
    }

    private static BlockState doorState(boolean lower, int ox, int oz) {
        BlockState state = AdamantiumMod.DARK_DOOR.get().defaultBlockState()
                .setValue(DoorBlock.FACING, Direction.NORTH)
                .setValue(DoorBlock.OPEN, false)
                .setValue(DoorBlock.POWERED, false)
                .setValue(DoorBlock.HINGE, ox == -1 ? DoorHingeSide.RIGHT : DoorHingeSide.LEFT);
        return state.setValue(DoorBlock.HALF, lower ? DoubleBlockHalf.LOWER : DoubleBlockHalf.UPPER);
    }

    /** Block of the central tower at world coordinates, or null when the tower does not occupy that spot. */
    private static BlockState towerBlock(int x, int y, int z, int base, int roomY) {
        int roofY = roomY + 8;
        boolean inRoom = Math.abs(x) <= 6 && Math.abs(z) <= 6;
        if (inRoom && y >= roomY && y <= roofY) {
            if (y == roomY || y == roofY) {
                if (y == roofY && Math.abs(x) == 4 && Math.abs(z) == 4) {
                    return Blocks.GLOWSTONE.defaultBlockState();
                }
                return infected(AdamantiumMod.INFECTED_COBBLESTONE.get(), 1);
            }
            boolean wall = Math.abs(x) == 6 || Math.abs(z) == 6;
            if (!wall) {
                return Blocks.AIR.defaultBlockState();
            }
            if (z == 6 && (x == -1 || x == 0) && (y == roomY + 1 || y == roomY + 2)) {
                return doorState(y == roomY + 1, x, z);
            }
            if (Math.abs(x) == 6 && Math.abs(z) == 6) {
                return AdamantiumMod.DARK_ORE.get().defaultBlockState();
            }
            // Dark frame around the doorway.
            if (z == 6 && (x == -2 || x == 1) && y >= roomY + 1 && y <= roomY + 3) {
                return AdamantiumMod.DARK_ORE.get().defaultBlockState();
            }
            if (z == 6 && (x == -1 || x == 0) && y == roomY + 3) {
                return AdamantiumMod.DARK_ORE.get().defaultBlockState();
            }
            return infected(AdamantiumMod.INFECTED_COBBLESTONE.get(), 2);
        }
        if (inRoom && y > roofY) {
            int dy = y - roofY;
            int r = 3 - (dy - 1) / 2;
            if (r < 0) {
                return null;
            }
            if (Math.abs(x) <= r && Math.abs(z) <= r) {
                if (r == 0) {
                    return AdamantiumMod.DARK_ORE.get().defaultBlockState();
                }
                return infected(AdamantiumMod.INFECTED_COBBLESTONE.get(), 2);
            }
            return null;
        }
        if (Math.abs(x) <= 4 && Math.abs(z) <= 4 && y >= 0 && y < roomY) {
            boolean edge = Math.abs(x) == 4 || Math.abs(z) == 4;
            if (!edge) {
                return infected(AdamantiumMod.INFECTED_STONE.get(), 1);
            }
            if (Math.abs(x) == 4 && Math.abs(z) == 4) {
                return AdamantiumMod.DARK_ORE.get().defaultBlockState();
            }
            boolean band = ((y - base) / 10) % 2 == 0;
            return infected(band ? AdamantiumMod.INFECTED_STONE.get() : AdamantiumMod.INFECTED_COBBLESTONE.get(), 2);
        }
        return null;
    }

    @Override
    public void buildSurfaceAndBedrock(WorldGenRegion region, IChunk chunk) {
        // Terrain and bedrock are written in one pass by fillFromNoise.
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Type type) {
        return height(this.seed, x, z) + 1;
    }

    @Override
    public IBlockReader getBaseColumn(int x, int z) {
        final long s = this.seed;
        final int top = height(s, x, z);
        return new IBlockReader() {
            @Override
            public BlockState getBlockState(BlockPos pos) {
                int y = pos.getY();
                if (y > top || y < 0) {
                    return Blocks.AIR.defaultBlockState();
                }
                return groundState(s, x, y, pos.getZ());
            }

            @Override
            public net.minecraft.fluid.FluidState getFluidState(BlockPos pos) {
                return net.minecraft.fluid.Fluids.EMPTY.defaultFluidState();
            }

            @Override
            public net.minecraft.tileentity.TileEntity getBlockEntity(BlockPos pos) {
                return null;
            }
        };
    }
}
