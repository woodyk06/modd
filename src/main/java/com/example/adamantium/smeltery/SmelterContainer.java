package com.example.adamantium.smeltery;

import java.util.List;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIntArray;
import net.minecraft.util.IWorldPosCallable;
import net.minecraft.util.IntArray;

public class SmelterContainer extends Container {
    private final IInventory smelter;
    private final IIntArray data;
    private final IWorldPosCallable access;

    public SmelterContainer(int id, PlayerInventory inv) {
        this(id, inv, new Inventory(2), new IntArray(3), IWorldPosCallable.NULL);
    }

    public SmelterContainer(int id, PlayerInventory inv, IInventory smelter, IIntArray data, IWorldPosCallable access) {
        super(SmelteryRegistry.CONTAINER.get(), id);
        this.smelter = smelter;
        this.data = data;
        this.access = access;
        addDataSlots(data);
        addSlot(new Slot(smelter, 0, 44, 35));
        addSlot(new Slot(smelter, 1, 116, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inv, col, 8 + col * 18, 142));
        }
    }

    public int getProgress() { return data.get(0); }
    public int getSpeed() { return Math.max(1, data.get(1)); }
    public int getTotal() { return Math.max(1, data.get(2)); }

    /** Recipe book click: move the ingredient from the inventory into the input. */
    @Override
    public boolean clickMenuButton(PlayerEntity player, int id) {
        List<SmelterRecipe> recipes = SmelterRecipe.all(player.level);
        if (id < 0 || id >= recipes.size()) return false;
        ItemStack input = smelter.getItem(0);
        if (!input.isEmpty() && !recipes.get(id).getIngredient().test(input)) {
            player.inventory.add(input);
            if (!input.isEmpty()) return true;
            smelter.setItem(0, ItemStack.EMPTY);
        }
        for (ItemStack stack : player.inventory.items) {
            if (stack.isEmpty() || !recipes.get(id).getIngredient().test(stack)) continue;
            ItemStack current = smelter.getItem(0);
            if (current.isEmpty()) {
                smelter.setItem(0, stack.split(stack.getCount()));
            } else if (current.sameItem(stack)) {
                int moved = Math.min(stack.getCount(), current.getMaxStackSize() - current.getCount());
                current.grow(moved);
                stack.shrink(moved);
                smelter.setChanged();
            }
        }
        broadcastChanges();
        return true;
    }

    @Override
    public boolean stillValid(PlayerEntity player) {
        return stillValid(access, player, SmelteryRegistry.BLOCK.get());
    }

    @Override
    public ItemStack quickMoveStack(PlayerEntity player, int index) {
        Slot slot = slots.get(index);
        if (slot == null || !slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < 2) {
            if (!moveItemStackTo(stack, 2, 38, index == 1)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, 1, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        if (stack.getCount() == copy.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return copy;
    }
}
