package com.example.adamantium.dragon;

import net.minecraft.nbt.CompoundNBT;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.storage.WorldSavedData;

/** Remembers that the single tower dragon of the Infected Wastes has already been placed. */
public class InfectedDragonSpawnData extends WorldSavedData {
    private static final String NAME = "adamantium_tower_dragon";

    private boolean spawned;

    public InfectedDragonSpawnData() {
        super(NAME);
    }

    public InfectedDragonSpawnData(String name) {
        super(name);
    }

    public static InfectedDragonSpawnData get(ServerWorld world) {
        return world.getDataStorage().computeIfAbsent(InfectedDragonSpawnData::new, NAME);
    }

    public boolean isSpawned() {
        return spawned;
    }

    public void setSpawned(boolean spawned) {
        this.spawned = spawned;
        setDirty();
    }

    @Override
    public void load(CompoundNBT nbt) {
        spawned = nbt.getBoolean("Spawned");
    }

    @Override
    public CompoundNBT save(CompoundNBT nbt) {
        nbt.putBoolean("Spawned", spawned);
        return nbt;
    }
}
