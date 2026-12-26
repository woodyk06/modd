package com.example.adamantium.demonlord;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.LongArrayNBT;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.storage.WorldSavedData;

/**
 * Per-world registry of the Demon Lord arenas that were generated or built.
 * The arena is a world-gen feature, not a structure, so /locate cannot find it;
 * this list remembers where every arena of this world is.
 */
public class DemonArenaData extends WorldSavedData {
    private static final String NAME = "adamantium_demon_arenas";

    private final List<BlockPos> arenas = new ArrayList<>();

    public DemonArenaData() {
        super(NAME);
    }

    public DemonArenaData(String name) {
        super(name);
    }

    public static DemonArenaData get(ServerWorld world) {
        return world.getDataStorage().computeIfAbsent(DemonArenaData::new, NAME);
    }

    public void add(BlockPos pos) {
        BlockPos stored = pos.immutable();
        if (!arenas.contains(stored)) {
            arenas.add(stored);
            setDirty();
        }
    }

    public List<BlockPos> getArenas() {
        return Collections.unmodifiableList(arenas);
    }

    /** Nearest recorded arena to the given position, or null if none is known yet. */
    @Nullable
    public BlockPos nearest(BlockPos from) {
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        for (BlockPos pos : arenas) {
            double dist = pos.distSqr(from);
            if (dist < bestDist) {
                bestDist = dist;
                best = pos;
            }
        }
        return best;
    }

    @Override
    public void load(CompoundNBT nbt) {
        arenas.clear();
        long[] packed = nbt.getLongArray("Arenas");
        for (long value : packed) {
            arenas.add(BlockPos.of(value));
        }
    }

    @Override
    public CompoundNBT save(CompoundNBT nbt) {
        long[] packed = new long[arenas.size()];
        for (int i = 0; i < packed.length; i++) {
            packed[i] = arenas.get(i).asLong();
        }
        nbt.put("Arenas", new LongArrayNBT(packed));
        return nbt;
    }
}
