package com.example.adamantium;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Direction;
import net.minecraft.util.Direction.Axis;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.world.IWorld;

/** Finds and builds an infected-cobblestone portal frame shaped like a Nether portal. */
public class InfectedPortalShape {
    private static final Predicate<BlockState> FRAME =
            state -> state.getBlock() == AdamantiumMod.INFECTED_COBBLESTONE.get();

    private final IWorld level;
    private final Axis axis;
    private final Direction rightDir;
    private int numPortalBlocks;
    @Nullable
    private BlockPos bottomLeft;
    private int height;
    private int width;

    public static Optional<InfectedPortalShape> findEmptyPortalShape(IWorld world, BlockPos pos, Axis axis) {
        return findPortalShape(world, pos, shape -> shape.isValid() && shape.numPortalBlocks == 0, axis);
    }

    public static Optional<InfectedPortalShape> findPortalShape(IWorld world, BlockPos pos,
            Predicate<InfectedPortalShape> filter, Axis axis) {
        Optional<InfectedPortalShape> optional = Optional.of(new InfectedPortalShape(world, pos, axis)).filter(filter);
        if (optional.isPresent()) {
            return optional;
        }
        Axis other = axis == Axis.X ? Axis.Z : Axis.X;
        return Optional.of(new InfectedPortalShape(world, pos, other)).filter(filter);
    }

    public InfectedPortalShape(IWorld world, BlockPos pos, Axis axis) {
        this.level = world;
        this.axis = axis;
        this.rightDir = axis == Axis.X ? Direction.WEST : Direction.SOUTH;
        this.bottomLeft = this.calculateBottomLeft(pos);
        if (this.bottomLeft == null) {
            this.bottomLeft = pos;
            this.width = 1;
            this.height = 1;
        } else {
            this.width = this.calculateWidth();
            if (this.width > 0) {
                this.height = this.calculateHeight();
            }
        }
    }

    @Nullable
    private BlockPos calculateBottomLeft(BlockPos pos) {
        int minY = Math.max(0, pos.getY() - 21);
        while (pos.getY() > minY && isEmpty(this.level.getBlockState(pos.below()))) {
            pos = pos.below();
        }
        Direction direction = this.rightDir.getOpposite();
        int j = this.getDistanceUntilEdgeAboveFrame(pos, direction) - 1;
        return j < 0 ? null : pos.relative(direction, j);
    }

    private int calculateWidth() {
        int i = this.getDistanceUntilEdgeAboveFrame(this.bottomLeft, this.rightDir);
        return i >= 2 && i <= 21 ? i : 0;
    }

    private int getDistanceUntilEdgeAboveFrame(BlockPos pos, Direction direction) {
        Mutable mutable = new Mutable();
        for (int i = 0; i <= 21; ++i) {
            mutable.set(pos).move(direction, i);
            BlockState state = this.level.getBlockState(mutable);
            if (!isEmpty(state)) {
                if (FRAME.test(state)) {
                    return i;
                }
                break;
            }
            BlockState below = this.level.getBlockState(mutable.move(Direction.DOWN));
            if (!FRAME.test(below)) {
                break;
            }
        }
        return 0;
    }

    private int calculateHeight() {
        Mutable mutable = new Mutable();
        int i = this.getDistanceUntilTop(mutable);
        return i >= 3 && i <= 21 && this.hasTopFrame(mutable, i) ? i : 0;
    }

    private boolean hasTopFrame(Mutable mutable, int height) {
        for (int i = 0; i < this.width; ++i) {
            Mutable pos = mutable.set(this.bottomLeft).move(Direction.UP, height).move(this.rightDir, i);
            if (!FRAME.test(this.level.getBlockState(pos))) {
                return false;
            }
        }
        return true;
    }

    private int getDistanceUntilTop(Mutable mutable) {
        for (int i = 0; i < 21; ++i) {
            mutable.set(this.bottomLeft).move(Direction.UP, i).move(this.rightDir, -1);
            if (!FRAME.test(this.level.getBlockState(mutable))) {
                return i;
            }
            mutable.set(this.bottomLeft).move(Direction.UP, i).move(this.rightDir, this.width);
            if (!FRAME.test(this.level.getBlockState(mutable))) {
                return i;
            }
            for (int j = 0; j < this.width; ++j) {
                mutable.set(this.bottomLeft).move(Direction.UP, i).move(this.rightDir, j);
                BlockState state = this.level.getBlockState(mutable);
                if (!isEmpty(state)) {
                    return i;
                }
                if (state.getBlock() == AdamantiumMod.INFECTED_PORTAL.get()) {
                    ++this.numPortalBlocks;
                }
            }
        }
        return 21;
    }

    private static boolean isEmpty(BlockState state) {
        return state.isAir() || state.is(BlockTags.FIRE)
                || state.getBlock() == AdamantiumMod.INFECTED_PORTAL.get();
    }

    public boolean isValid() {
        return this.bottomLeft != null && this.width >= 2 && this.width <= 21
                && this.height >= 3 && this.height <= 21;
    }

    public void createPortalBlocks() {
        BlockState state = AdamantiumMod.INFECTED_PORTAL.get().defaultBlockState()
                .setValue(InfectedPortalBlock.AXIS, this.axis);
        BlockPos.betweenClosed(this.bottomLeft,
                this.bottomLeft.relative(Direction.UP, this.height - 1).relative(this.rightDir, this.width - 1))
                .forEach(pos -> this.level.setBlock(pos, state, 18));
    }

    public boolean isComplete() {
        return this.isValid() && this.numPortalBlocks == this.width * this.height;
    }

    /** Runs the consumer over every block occupied by the portal opening. */
    public void forEachPortalPos(Consumer<BlockPos> consumer) {
        if (this.bottomLeft == null) return;
        for (int y = 0; y < this.height; ++y) {
            for (int i = 0; i < this.width; ++i) {
                consumer.accept(this.bottomLeft.relative(Direction.UP, y).relative(this.rightDir, i));
            }
        }
    }

    public Axis getAxis() {
        return this.axis;
    }

    /** Centre of the bottom edge of the opening, where an entity should be placed. */
    public BlockPos getBottomCenter() {
        return this.bottomLeft.relative(this.rightDir, (this.width - 1) / 2);
    }

    @Nullable
    public BlockPos getBottomLeft() {
        return this.bottomLeft;
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }
}
