package com.example.adamantium.lore;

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
 * Per-world registry of the sealed passages and Old Cities built by command. The structure is a
 * world-gen feature and not a structure, so /locate cannot find it; this list remembers where the
 * command-built ones are for /adamantium sealed tp and /adamantium oldcity tp.
 */
public class SealedCityData extends WorldSavedData {
    private static final String NAME = "adamantium_sealed_cities";

    private final List<BlockPos> cities = new ArrayList<>();

    public SealedCityData() {
        super(NAME);
    }

    public SealedCityData(String name) {
        super(name);
    }

    public static SealedCityData get(ServerWorld world) {
        return world.getDataStorage().computeIfAbsent(SealedCityData::new, NAME);
    }

    public void add(BlockPos pos) {
        BlockPos stored = pos.immutable();
        if (!cities.contains(stored)) {
            cities.add(stored);
            setDirty();
        }
    }

    public List<BlockPos> getCities() {
        return Collections.unmodifiableList(cities);
    }

    /** Nearest recorded sealed city to the given position, or null if none is known yet. */
    @Nullable
    public BlockPos nearest(BlockPos from) {
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        for (BlockPos pos : cities) {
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
        cities.clear();
        long[] packed = nbt.getLongArray("Cities");
        for (long value : packed) {
            cities.add(BlockPos.of(value));
        }
    }

    @Override
    public CompoundNBT save(CompoundNBT nbt) {
        long[] packed = new long[cities.size()];
        for (int i = 0; i < packed.length; i++) {
            packed[i] = cities.get(i).asLong();
        }
        nbt.put("Cities", new LongArrayNBT(packed));
        return nbt;
    }
}
