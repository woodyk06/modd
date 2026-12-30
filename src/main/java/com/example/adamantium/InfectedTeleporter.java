package com.example.adamantium;

import java.util.function.Function;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.PortalInfo;
import net.minecraft.entity.Entity;
import net.minecraft.util.Direction.Axis;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.util.ITeleporter;

/** Places travellers at the matching portal in the Infected Wastes (or the overworld), building one if needed. */
public class InfectedTeleporter implements ITeleporter {
    private static final int SEARCH_RADIUS = 4; // in chunks

    @Override
    public PortalInfo getPortalInfo(Entity entity, ServerWorld destWorld, Function<ServerWorld, PortalInfo> defaultPortalInfo) {
        WorldBorder border = destWorld.getWorldBorder();
        int tx = MathHelper.floor(MathHelper.clamp(entity.getX(), border.getMinX() + 8.0D, border.getMaxX() - 8.0D));
        int tz = MathHelper.floor(MathHelper.clamp(entity.getZ(), border.getMinZ() + 8.0D, border.getMaxZ() - 8.0D));
        // Never build the arrival portal inside the central tower; step aside into open terrain.
        if (destWorld.dimension() == InfectedDimension.DIMENSION && Math.abs(tx) <= 12 && Math.abs(tz) <= 12) {
            tx += 24;
        }
        destWorld.getChunk(tx >> 4, tz >> 4);
        int top = destWorld.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, tx, tz);

        double[] position = findExistingPortal(destWorld, tx, top, tz);
        if (position == null) {
            position = buildPortal(destWorld, tx, top, tz);
        }
        Vector3d speed = entity.getDeltaMovement();
        return new PortalInfo(new Vector3d(position[0], position[1], position[2]), speed, entity.yRot, entity.xRot);
    }

    private static double[] findExistingPortal(ServerWorld world, int tx, int top, int tz) {
        int minY = Math.max(1, top - 24);
        int maxY = Math.min(253, top + 16);
        int centerChunkX = tx >> 4;
        int centerChunkZ = tz >> 4;
        BlockState portal = AdamantiumMod.INFECTED_PORTAL.get().defaultBlockState();
        for (int cx = centerChunkX - SEARCH_RADIUS; cx <= centerChunkX + SEARCH_RADIUS; cx++) {
            for (int cz = centerChunkZ - SEARCH_RADIUS; cz <= centerChunkZ + SEARCH_RADIUS; cz++) {
                Chunk chunk = world.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) {
                    continue;
                }
                for (int y = maxY; y >= minY; y--) {
                    for (int lx = 0; lx < 16; lx++) {
                        for (int lz = 0; lz < 16; lz++) {
                            BlockPos pos = new BlockPos((cx << 4) + lx, y, (cz << 4) + lz);
                            BlockState state = chunk.getBlockState(pos);
                            if (state.getBlock() != portal.getBlock()) {
                                continue;
                            }
                            Axis axis = state.getValue(InfectedPortalBlock.AXIS);
                            InfectedPortalShape shape = new InfectedPortalShape(world, pos, axis);
                            BlockPos bottomLeft = shape.getBottomLeft();
                            if (!shape.isComplete() || bottomLeft == null) {
                                continue;
                            }
                            double x = bottomLeft.getX() + 0.5D;
                            double z = bottomLeft.getZ() + 0.5D;
                            if (axis == Axis.X) {
                                x -= (shape.getWidth() - 1) / 2.0D;
                            } else {
                                z += (shape.getWidth() - 1) / 2.0D;
                            }
                            return new double[] {x, bottomLeft.getY(), z};
                        }
                    }
                }
            }
        }
        return null;
    }

    /** Builds a minimal 2x3 portal with a small safe platform, facing along the X axis. */
    private static double[] buildPortal(ServerWorld world, int tx, int top, int tz) {
        int y0 = Math.min(top, 240);
        int maxY = Math.min(250, y0 + 6);
        BlockState frame = AdamantiumMod.INFECTED_COBBLESTONE.get().defaultBlockState()
                .setValue(InfectedBlock.STAGE, 0);
        BlockState portal = AdamantiumMod.INFECTED_PORTAL.get().defaultBlockState()
                .setValue(InfectedPortalBlock.AXIS, Axis.X);
        BlockState floor = AdamantiumMod.INFECTED_STONE.get().defaultBlockState()
                .setValue(InfectedBlock.STAGE, 0);
        // Clear space and lay a solid platform so the portal never ends up buried in a slope.
        for (int x = tx - 2; x <= tx + 1; x++) {
            for (int z = tz - 1; z <= tz + 1; z++) {
                world.setBlock(new BlockPos(x, y0 - 1, z), floor, 2);
                for (int y = y0; y <= maxY; y++) {
                    world.setBlock(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
        for (int y = y0; y <= y0 + 4; y++) {
            world.setBlock(new BlockPos(tx - 2, y, tz), frame, 2);
            world.setBlock(new BlockPos(tx + 1, y, tz), frame, 2);
        }
        for (int x = tx - 1; x <= tx; x++) {
            world.setBlock(new BlockPos(x, y0, tz), frame, 2);
            world.setBlock(new BlockPos(x, y0 + 4, tz), frame, 2);
            for (int y = y0 + 1; y <= y0 + 3; y++) {
                world.setBlock(new BlockPos(x, y, tz), portal, 2);
            }
        }
        return new double[] {tx, y0 + 1, tz + 0.5D};
    }
}
