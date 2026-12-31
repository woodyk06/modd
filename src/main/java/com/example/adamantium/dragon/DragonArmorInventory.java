package com.example.adamantium.dragon;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

/**
 * Three-slot armor inventory backed by the dragon's synced armor state.
 * Each slot holds at most one DragonArmorItem of its matching slot; removing it unequips the piece.
 */
public class DragonArmorInventory implements IInventory {
    private final InfectedDragonEntity dragon;

    public DragonArmorInventory(InfectedDragonEntity dragon) {
        this.dragon = dragon;
    }

    private static DragonArmorSlot slotAt(int index) {
        DragonArmorSlot[] slots = DragonArmorSlot.values();
        return slots[Math.max(0, Math.min(index, slots.length - 1))];
    }

    @Override
    public int getContainerSize() {
        return DragonArmorSlot.values().length;
    }

    @Override
    public boolean isEmpty() {
        for (DragonArmorSlot slot : DragonArmorSlot.values()) {
            if (dragon.getArmorTier(slot) >= 0) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int index) {
        DragonArmorSlot slot = slotAt(index);
        DragonArmorTier tier = DragonArmorTier.byIndex(dragon.getArmorTier(slot));
        return tier == null ? ItemStack.EMPTY : new ItemStack(InfectedDragonRegistry.armorItem(tier, slot));
    }

    @Override
    public ItemStack removeItem(int index, int count) {
        ItemStack stack = getItem(index);
        if (stack.isEmpty() || count <= 0) {
            return ItemStack.EMPTY;
        }
        dragon.setArmorTier(slotAt(index), -1);
        return stack;
    }

    @Override
    public ItemStack removeItemNoUpdate(int index) {
        ItemStack stack = getItem(index);
        if (!stack.isEmpty()) {
            dragon.setArmorTier(slotAt(index), -1);
        }
        return stack;
    }

    @Override
    public void setItem(int index, ItemStack stack) {
        DragonArmorSlot slot = slotAt(index);
        if (stack.isEmpty()) {
            dragon.setArmorTier(slot, -1);
            return;
        }
        if (stack.getItem() instanceof DragonArmorItem) {
            DragonArmorItem item = (DragonArmorItem) stack.getItem();
            if (item.getSlot() == slot) {
                dragon.setArmorTier(slot, item.getTier().index);
            }
        }
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public void setChanged() {
    }

    @Override
    public boolean stillValid(PlayerEntity player) {
        return dragon.isAlive() && dragon.isTame() && dragon.isOwnedBy(player) && player.getVehicle() == dragon;
    }

    @Override
    public boolean canPlaceItem(int index, ItemStack stack) {
        if (!(stack.getItem() instanceof DragonArmorItem)) {
            return false;
        }
        return ((DragonArmorItem) stack.getItem()).getSlot() == slotAt(index);
    }

    @Override
    public void clearContent() {
        for (DragonArmorSlot slot : DragonArmorSlot.values()) {
            dragon.setArmorTier(slot, -1);
        }
    }
}
