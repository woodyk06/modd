package com.example.adamantium.dragon;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;

/** Client-side view of the tamed dragon list and pedigree sent by the server. */
public final class DragonHornData {
    private DragonHornData() {
    }

    public static List<Entry> entries(CompoundNBT root, String key) {
        List<Entry> result = new ArrayList<>();
        if (root == null) {
            return result;
        }
        ListNBT list = root.getList(key, 10);
        for (int i = 0; i < list.size(); i++) {
            CompoundNBT tag = list.getCompound(i);
            Entry entry = new Entry();
            entry.uuid = tag.getUUID("UUID");
            entry.name = tag.getString("Name");
            entry.species = tag.getString("Species");
            entry.mutation = DragonMutation.clamp(tag.getInt("Mutation"));
            entry.parentA = tag.contains("ParentA") ? tag.getUUID("ParentA") : null;
            entry.parentB = tag.contains("ParentB") ? tag.getUUID("ParentB") : null;
            entry.born = tag.getBoolean("Born");
            entry.alive = tag.getBoolean("Alive");
            if (entry.uuid != null) {
                result.add(entry);
            }
        }
        return result;
    }

    public static final class Entry {
        public UUID uuid;
        public String name = "";
        public String species = "adamantium:infected_dragon";
        public int mutation;
        public UUID parentA;
        public UUID parentB;
        public boolean born;
        public boolean alive = true;
    }
}
