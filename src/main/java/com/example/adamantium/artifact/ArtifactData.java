package com.example.adamantium.artifact;

import com.example.adamantium.creature.CreatureRegistry;
import com.example.adamantium.demonlord.DemonLordRegistry;
import com.example.adamantium.golem.GolemRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;

/** The six artifact slots live in the player's persisted data so they survive death and respawn. */
public final class ArtifactData {
    public static final int SLOTS = 6;
    private static final String TAG = "AdamantiumArtifacts";

    private ArtifactData() { }

    public static ItemStack[] read(PlayerEntity player) {
        ItemStack[] result = new ItemStack[SLOTS];
        for (int i = 0; i < SLOTS; i++) result[i] = ItemStack.EMPTY;
        CompoundNBT saved = player.getPersistentData().getCompound(PlayerEntity.PERSISTED_NBT_TAG);
        if (!saved.contains(TAG, 9)) return result;
        ListNBT list = saved.getList(TAG, 10);
        for (int i = 0; i < SLOTS && i < list.size(); i++) {
            CompoundNBT tag = list.getCompound(i);
            ItemStack stack = tag.isEmpty() ? ItemStack.EMPTY : ItemStack.of(tag);
            if (!stack.isEmpty() && isArtifact(stack)) result[i] = stack;
        }
        return result;
    }

    public static void write(PlayerEntity player, ItemStack[] stacks) {
        CompoundNBT data = player.getPersistentData();
        CompoundNBT saved = data.getCompound(PlayerEntity.PERSISTED_NBT_TAG);
        ListNBT list = new ListNBT();
        for (int i = 0; i < SLOTS; i++) {
            ItemStack stack = i < stacks.length ? stacks[i] : ItemStack.EMPTY;
            list.add(stack.isEmpty() ? new CompoundNBT() : stack.save(new CompoundNBT()));
        }
        saved.put(TAG, list);
        data.put(PlayerEntity.PERSISTED_NBT_TAG, saved);
    }

    public static boolean isArtifact(ItemStack stack) {
        if (stack.isEmpty()) return false;
        Item item = stack.getItem();
        return item == DemonLordRegistry.CROWN.get()
                || item == DemonLordRegistry.HEART.get()
                || item == GolemRegistry.ANCIENT_CORE.get()
                || item == CreatureRegistry.CHAMPION_SWORD.get();
    }

    public static boolean contains(ItemStack[] stacks, Item wanted) {
        for (ItemStack stack : stacks) {
            if (!stack.isEmpty() && stack.getItem() == wanted) return true;
        }
        return false;
    }
}
