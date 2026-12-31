package com.example.adamantium.dragon;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;

/** Horse-style dragon menu: three armor slots on top of the regular player inventory. */
public class DragonInventoryContainer extends Container {
    private final InfectedDragonEntity dragon;
    private final IInventory armorInventory;

    public DragonInventoryContainer(int id, PlayerInventory playerInventory, InfectedDragonEntity dragon) {
        super(InfectedDragonRegistry.DRAGON_INVENTORY_CONTAINER.get(), id);
        this.dragon = dragon;
        this.armorInventory = new DragonArmorInventory(dragon);
        for (DragonArmorSlot slot : DragonArmorSlot.values()) {
            addSlot(new Slot(armorInventory, slot.index, 8, 18 + slot.index * 18) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return armorInventory.canPlaceItem(slot.index, stack);
                }

                @Override
                public int getMaxStackSize() {
                    return 1;
                }
            });
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }
    }

    public static DragonInventoryContainer fromNetwork(int id, PlayerInventory playerInventory, PacketBuffer data) {
        int entityId = data.readVarInt();
        Entity entity = playerInventory.player.level.getEntity(entityId);
        if (!(entity instanceof InfectedDragonEntity)) {
            throw new IllegalStateException("Dragon inventory opened for non-dragon entity " + entityId);
        }
        return new DragonInventoryContainer(id, playerInventory, (InfectedDragonEntity) entity);
    }

    public InfectedDragonEntity getDragon() {
        return dragon;
    }

    @Override
    public boolean stillValid(PlayerEntity player) {
        return armorInventory.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(PlayerEntity player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < 3) {
            if (!moveItemStackTo(stack, 3, 39, true)) {
                return ItemStack.EMPTY;
            }
        } else if (stack.getItem() instanceof DragonArmorItem) {
            if (!moveItemStackTo(stack, 0, 3, false)) {
                if (index < 30) {
                    if (!moveItemStackTo(stack, 30, 39, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (!moveItemStackTo(stack, 3, 30, false)) {
                    return ItemStack.EMPTY;
                }
            }
        } else if (index < 30) {
            if (!moveItemStackTo(stack, 30, 39, false)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(stack, 3, 30, false)) {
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
