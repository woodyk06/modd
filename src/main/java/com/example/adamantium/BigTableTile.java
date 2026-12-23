package com.example.adamantium;

import com.example.adamantium.perfect.PerfectRegistry;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.Direction;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIntArray;
import net.minecraft.util.NonNullList;

public class BigTableTile extends TileEntity implements ITickableTileEntity, IInventory {
    public static final int CRAFT_TICKS = 20 * 60 * 5; // 5 minutes

    private final NonNullList<ItemStack> items = NonNullList.withSize(37, ItemStack.EMPTY); // 36 = result
    private int progress;
    private String recipeId = "";
    private int speed = 1;
    private int age;
    private int total = CRAFT_TICKS;

    public final IIntArray data = new IIntArray() {
        @Override public int get(int index) { return index == 0 ? progress : index == 1 ? speed : total; }
        @Override public void set(int index, int value) { if (index == 0) progress = value; else if (index == 1) speed = value; else total = value; }
        @Override public int getCount() { return 3; }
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
        speed = 1;
        for (Direction side : Direction.values()) {
            if (speed < 5 && level.getBlockState(worldPosition.relative(side)).is(BigCraft.ACCELERATOR.get())) speed++;
        }
        if (progress == 0) sound(SoundEvents.BEACON_ACTIVATE, 0.6F, 1.4F);
        total = recipe.getTime();
        boolean absolute = recipe.getResultItem().getItem().getRegistryName().getPath().startsWith("absolute_");
        progress += speed;
        if (absolute) {
            // its own animation: two rings of light spiralling above the table
            double angle = age * 0.3;
            for (int side = 0; side < 2; side++) {
                double a = angle + side * Math.PI;
                ((ServerWorld) level).sendParticles(ParticleTypes.END_ROD, worldPosition.getX() + 0.5 + Math.cos(a) * 0.8,
                        worldPosition.getY() + 1.0 + (age % 40) * 0.035, worldPosition.getZ() + 0.5 + Math.sin(a) * 0.8,
                        1, 0.0, 0.0, 0.0, 0.0);
            }
            if (age % 60 == 0) sound(PerfectRegistry.ABSOLUTE_CRAFT.get(), 0.8F, 1.0F);
        }
        age++;
        if (age % 4 == 0) particles(ParticleTypes.ENCHANT, 6, 0.4, 0.2);
        if (age % 10 == 0) particles(ParticleTypes.FLAME, speed, 0.3, 0.01);
        if (age % Math.max(10, 40 / speed) == 0) sound(SoundEvents.SMITHING_TABLE_USE, 0.35F, 0.9F + level.random.nextFloat() * 0.3F);
        if (progress >= total) {
            ItemStack out = recipe.assemble(this);
            for (int i = 0; i < 36; i++) {
                if (!items.get(i).isEmpty()) items.get(i).shrink(1);
            }
            items.set(36, out);
            sound(SoundEvents.PLAYER_LEVELUP, 1.0F, 1.0F);
            particles(ParticleTypes.TOTEM_OF_UNDYING, 60, 0.4, 0.4);
            progress = 0;
            recipeId = "";
        }
        setChanged();
    }

    private void sound(SoundEvent sound, float volume, float pitch) {
        level.playSound(null, worldPosition, sound, SoundCategory.BLOCKS, volume, pitch);
    }

    private void particles(IParticleData type, int count, double spread, double velocity) {
        ((ServerWorld) level).sendParticles(type, worldPosition.getX() + 0.5, worldPosition.getY() + 1.15,
                worldPosition.getZ() + 0.5, count, spread, 0.15, spread, velocity);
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
