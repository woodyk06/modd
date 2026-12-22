package com.example.adamantium;

import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIntArray;
import net.minecraft.util.NonNullList;

public class BigTableTile extends TileEntity implements ITickableTileEntity, IInventory {
    public static final int CRAFT_TICKS = 20 * 60 * 5; // 5 minutes

    private final NonNullList<ItemStack> items = NonNullList.withSize(37, ItemStack.EMPTY); // 36 = result
    private int progress;
    private String recipeId = "";

    public final IIntArray data = new IIntArray() {
        @Override public int get(int index) { return progress; }
        @Override public void set(int index, int value) { progress = value; }
        @Override public int getCount() { return 1; }
    };

    public BigTableTile() {
        super(BigCraft.TILE.get());
    }

    @Override
    public void tick() {
        if (level == null || level.isClientSide) return;
        BigRecipe recipe = items.get(36).isEmpty()
                ? level.getRecipeManager().getRecipeFor(BigCraft.TYPE, (IInventory) this, level).orElse(null)
                : null;
        if (recipe == null) {
            if (progress != 0) {
                progress = 0;
                recipeId = "";
                setChanged();
            }
            return;
        }
        String id = recipe.getId().toString();
        if (!id.equals(recipeId)) {
            recipeId = id;
            progress = 0;
        }
        progress++;
        if (progress >= CRAFT_TICKS) {
            ItemStack out = recipe.assemble(this);
            for (int i = 0; i < 36; i++) {
                if (!items.get(i).isEmpty()) items.get(i).shrink(1);
            }
            items.set(36, out);
            progress = 0;
            recipeId = "";
        }
        setChanged();
    }

    @Override
    public CompoundNBT save(CompoundNBT nbt) {
        super.save(nbt);
        ItemStackHelper.saveAllItems(nbt, items);
        nbt.putInt("Progress", progress);
        nbt.putString("Recipe", recipeId);
        return nbt;
    }

    @Override
    public void load(BlockState state, CompoundNBT nbt) {
        super.load(state, nbt);
        items.clear();
        ItemStackHelper.loadAllItems(nbt, items);
        progress = nbt.getInt("Progress");
        recipeId = nbt.getString("Recipe");
    }

    @Override public int getContainerSize() { return items.size(); }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : items) if (!stack.isEmpty()) return false;
        return true;
    }

    @Override public ItemStack getItem(int slot) { return items.get(slot); }

    @Override
    public ItemStack removeItem(int slot, int count) {
        ItemStack stack = ItemStackHelper.removeItem(items, slot, count);
        setChanged();
        return stack;
    }

    @Override public ItemStack removeItemNoUpdate(int slot) { return ItemStackHelper.takeItem(items, slot); }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        setChanged();
    }

    @Override public boolean canPlaceItem(int slot, ItemStack stack) { return slot < 36; }

    @Override public boolean stillValid(PlayerEntity player) { return level != null && level.getBlockEntity(worldPosition) == this; }

    @Override public void clearContent() { items.clear(); }
}
