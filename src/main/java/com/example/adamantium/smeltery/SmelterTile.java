package com.example.adamantium.smeltery;

import com.example.adamantium.BigCraft;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.IIntArray;
import net.minecraft.util.NonNullList;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.world.server.ServerWorld;

/** Slot 0 is the input, slot 1 the result. Works with the window closed. */
public class SmelterTile extends TileEntity implements ITickableTileEntity, IInventory {
    private final NonNullList<ItemStack> items = NonNullList.withSize(2, ItemStack.EMPTY);
    private int progress;
    private int speed = 1;
    private int total = 1200;
    private int age;

    public final IIntArray data = new IIntArray() {
        @Override public int get(int index) { return index == 0 ? progress : index == 1 ? speed : total; }
        @Override public void set(int index, int value) {
            if (index == 0) progress = value; else if (index == 1) speed = value; else total = value;
        }
        @Override public int getCount() { return 3; }
    };

    public SmelterTile() {
        super(SmelteryRegistry.TILE.get());
    }

    @Override
    public void tick() {
        if (level == null || level.isClientSide) return;
        SmelterRecipe recipe = level.getRecipeManager()
                .getRecipeFor(SmelteryRegistry.TYPE, (IInventory) this, level).orElse(null);
        if (recipe != null && !fits(recipe.getResultItem())) recipe = null;
        setLit(recipe != null);
        if (recipe == null) {
            if (progress != 0) {
                progress = 0;
                setChanged();
            }
            return;
        }
        speed = 1;
        for (Direction side : Direction.values()) {
            if (speed < 5 && level.getBlockState(worldPosition.relative(side)).is(BigCraft.ACCELERATOR.get())) speed++;
        }
        total = recipe.getTime();
        progress += speed;
        age++;
        ServerWorld world = (ServerWorld) level;
        if (age % 8 == 0) {
            world.sendParticles(ParticleTypes.FLAME, worldPosition.getX() + 0.5, worldPosition.getY() + 1.05,
                    worldPosition.getZ() + 0.5, speed, 0.25, 0.05, 0.25, 0.01);
        }
        if (age % 40 == 0) level.playSound(null, worldPosition, SoundEvents.FURNACE_FIRE_CRACKLE, SoundCategory.BLOCKS, 1.0F, 1.0F);
        if (progress >= total) {
            ItemStack result = recipe.assemble(this);
            items.get(0).shrink(recipe.getCount());
            if (items.get(1).isEmpty()) items.set(1, result);
            else items.get(1).grow(result.getCount());
            progress = 0;
            level.playSound(null, worldPosition, SoundEvents.LAVA_EXTINGUISH, SoundCategory.BLOCKS, 0.6F, 1.2F);
            world.sendParticles(ParticleTypes.LAVA, worldPosition.getX() + 0.5, worldPosition.getY() + 1.1,
                    worldPosition.getZ() + 0.5, 12, 0.3, 0.1, 0.3, 0.0);
        }
        setChanged();
    }

    private boolean fits(ItemStack result) {
        ItemStack out = items.get(1);
        return out.isEmpty() || (out.sameItem(result) && out.getCount() + result.getCount() <= out.getMaxStackSize());
    }

    private void setLit(boolean lit) {
        BlockState state = getBlockState();
        if (state.getValue(SmelterBlock.LIT) != lit) level.setBlock(worldPosition, state.setValue(SmelterBlock.LIT, lit), 3);
    }

    @Override
    public CompoundNBT save(CompoundNBT nbt) {
        super.save(nbt);
        ItemStackHelper.saveAllItems(nbt, items);
        nbt.putInt("Progress", progress);
        return nbt;
    }

    @Override
    public void load(BlockState state, CompoundNBT nbt) {
        super.load(state, nbt);
        items.clear();
        ItemStackHelper.loadAllItems(nbt, items);
        progress = nbt.getInt("Progress");
    }

    @Override public int getContainerSize() { return items.size(); }
    @Override public boolean isEmpty() { return items.get(0).isEmpty() && items.get(1).isEmpty(); }
    @Override public ItemStack getItem(int slot) { return items.get(slot); }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack stack = ItemStackHelper.removeItem(items, slot, amount);
        setChanged();
        return stack;
    }

    @Override public ItemStack removeItemNoUpdate(int slot) { return ItemStackHelper.takeItem(items, slot); }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        setChanged();
    }

    @Override public boolean canPlaceItem(int slot, ItemStack stack) { return slot == 0; }
    @Override public boolean stillValid(PlayerEntity player) { return level != null && level.getBlockEntity(worldPosition) == this; }
    @Override public void clearContent() { items.clear(); }
}
