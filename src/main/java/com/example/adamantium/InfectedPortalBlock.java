package com.example.adamantium;

import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.NetherPortalBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.Direction;
import net.minecraft.util.Direction.Axis;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** Portal made of infected cobblestone: leads to the Infected Wastes and back. */
public class InfectedPortalBlock extends NetherPortalBlock {
    private static final String TAG_TIME = "AdamantiumPortalTime";
    private static final String TAG_TICK = "AdamantiumPortalTick";

    public InfectedPortalBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
        // Infected portals do not spawn zombified piglins.
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
            IWorld world, BlockPos pos, BlockPos neighborPos) {
        Axis dirAxis = direction.getAxis();
        Axis portalAxis = state.getValue(AXIS);
        boolean horizontal = portalAxis != dirAxis && dirAxis.isHorizontal();
        return !horizontal && neighborState.getBlock() != this
                && !(new InfectedPortalShape(world, pos, portalAxis)).isComplete()
                ? Blocks.AIR.defaultBlockState()
                : state;
    }

    @Override
    public void entityInside(BlockState state, World world, BlockPos pos, Entity entity) {
        if (world.isClientSide || !(world instanceof ServerWorld)) {
            return;
        }
        if (entity.isPassenger() || entity.isVehicle() || !entity.canChangeDimensions()) {
            return;
        }
        if (entity.isOnPortalCooldown()) {
            return;
        }
        ServerWorld server = (ServerWorld) world;
        ServerWorld destination = InfectedDimension.destinationFor(server);
        if (destination == null) {
            return;
        }
        CompoundNBT data = entity.getPersistentData();
        long now = server.getGameTime();
        long last = data.getLong(TAG_TICK);
        if (now == last) {
            return;
        }
        int time = now - last <= 4L ? data.getInt(TAG_TIME) : 0;
        time++;
        data.putLong(TAG_TICK, now);
        data.putInt(TAG_TIME, time);
        int wait = entity instanceof PlayerEntity ? 60 : 20;
        if (time < wait) {
            return;
        }
        data.putInt(TAG_TIME, 0);
        // Defer the transfer to the server task queue: teleporting in the middle of an entity tick
        // while iterating the portal block's entity list can drop or corrupt the transfer.
        entity.setPortalCooldown();
        server.getServer().execute(() -> {
            if (entity.isAlive() && !entity.removed && entity.level == server) {
                entity.changeDimension(destination, new InfectedTeleporter());
            }
        });
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void animateTick(BlockState state, World world, BlockPos pos, Random random) {
        if (random.nextInt(100) == 0) {
            world.playLocalSound(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                    SoundEvents.PORTAL_AMBIENT, SoundCategory.BLOCKS, 0.5F,
                    random.nextFloat() * 0.4F + 0.8F, false);
        }
        for (int i = 0; i < 4; ++i) {
            double x = pos.getX() + random.nextDouble();
            double y = pos.getY() + random.nextDouble();
            double z = pos.getZ() + random.nextDouble();
            double mx = (random.nextFloat() - 0.5D) * 0.5D;
            double my = (random.nextFloat() - 0.5D) * 0.5D;
            double mz = (random.nextFloat() - 0.5D) * 0.5D;
            int side = random.nextInt(2) * 2 - 1;
            if (world.getBlockState(pos.west()).is(this) || world.getBlockState(pos.east()).is(this)) {
                z = pos.getZ() + 0.5D + 0.25D * side;
                mz = random.nextFloat() * 2.0F * side;
            } else {
                x = pos.getX() + 0.5D + 0.25D * side;
                mx = random.nextFloat() * 2.0F * side;
            }
            world.addParticle(ParticleTypes.PORTAL, x, y, z, mx, my, mz);
        }
        if (random.nextFloat() < 0.3F) {
            world.addParticle(ParticleTypes.DRAGON_BREATH,
                    pos.getX() + random.nextDouble(), pos.getY() + 0.5D + random.nextDouble(),
                    pos.getZ() + random.nextDouble(),
                    (random.nextDouble() - 0.5D) * 0.04D, 0.04D, (random.nextDouble() - 0.5D) * 0.04D);
        }
    }
}
