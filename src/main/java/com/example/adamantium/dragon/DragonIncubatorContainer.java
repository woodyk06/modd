package com.example.adamantium.dragon;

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
import net.minecraft.world.server.ServerWorld;

public class DragonIncubatorContainer extends Container {
    private final IInventory incubator;
    private final IIntArray data;
    private final IWorldPosCallable access;

    public DragonIncubatorContainer(int id, PlayerInventory inv) {
        this(id, inv, new Inventory(1), new IntArray(3), IWorldPosCallable.NULL);
    }

    public DragonIncubatorContainer(int id, PlayerInventory inv, IInventory incubator, IIntArray data,
                                    IWorldPosCallable access) {
        super(DragonIncubatorRegistry.CONTAINER.get(), id);
        this.incubator = incubator;
        this.data = data;
        this.access = access;
        addDataSlots(data);
        addSlot(new Slot(incubator, 0, 80, 26) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof DragonEggItem;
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

    public int getProgress() {
        return data.get(0);
    }

    public int getTotal() {
        return Math.max(1, data.get(1));
    }

    public boolean isReady() {
        return data.get(2) != 0;
    }

    /** Button 0: "Hatch" - only works once the progress bar is full and an egg is present. */
    @Override
    public boolean clickMenuButton(PlayerEntity player, int id) {
        if (id != 0 || player.level.isClientSide || !isReady()) {
            return false;
        }
        if (!(incubator instanceof DragonIncubatorTile)
                || !(player.level instanceof ServerWorld)) {
            return false;
        }
        return ((DragonIncubatorTile) incubator).hatch((ServerWorld) player.level, player.getUUID());
    }

    @Override
    public boolean stillValid(PlayerEntity player) {
        return stillValid(access, player, DragonIncubatorRegistry.INCUBATOR.get());
    }

    @Override
    public ItemStack quickMoveStack(PlayerEntity player, int index) {
        Slot slot = slots.get(index);
        if (slot == null || !slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < 1) {
            if (!moveItemStackTo(stack, 1, 37, false)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(stack, 0, 1, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == copy.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return copy;
    }
}
