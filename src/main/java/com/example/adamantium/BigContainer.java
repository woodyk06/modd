package com.example.adamantium;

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

public class BigContainer extends Container {
    private final IInventory table;
    private final IIntArray data;
    private final IWorldPosCallable access;

    public BigContainer(int id, PlayerInventory inv) {
        this(id, inv, new Inventory(37), new IntArray(2), IWorldPosCallable.NULL);
    }

    public BigContainer(int id, PlayerInventory inv, IInventory table, IIntArray data, IWorldPosCallable access) {
        super(BigCraft.CONTAINER.get(), id);
        this.table = table;
        this.data = data;
        this.access = access;
        addDataSlots(data);

        // slot 0: result
        addSlot(new Slot(table, 36, 142, 63) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
        for (int row = 0; row < 6; row++) {
            for (int col = 0; col < 6; col++) {
                addSlot(new Slot(table, col + row * 6, 8 + col * 18, 18 + row * 18));
            }
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inv, col + row * 9 + 9, 8 + col * 18, 140 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inv, col, 8 + col * 18, 198));
        }
    }

    public int getProgress() {
        return data.get(0);
    }

    public int getSpeed() {
        return Math.max(1, data.get(1));
    }

    @Override
    public boolean stillValid(PlayerEntity player) {
        return stillValid(access, player, BigCraft.TABLE.get());
    }

    @Override
    public ItemStack quickMoveStack(PlayerEntity player, int index) {
        Slot slot = slots.get(index);
        if (slot == null || !slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        // 0 result, 1-36 grid, 37-72 player
        if (index < 37) {
            if (!moveItemStackTo(stack, 37, 73, index == 0)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 1, 37, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        if (stack.getCount() == copy.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return copy;
    }
}
