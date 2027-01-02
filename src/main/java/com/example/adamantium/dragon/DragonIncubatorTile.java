package com.example.adamantium.dragon;

import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIntArray;
import net.minecraft.util.NonNullList;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.world.server.ServerWorld;

/**
 * One egg slot. While an egg sits inside, progress climbs by one tick per game tick up to one
 * full in-game day (24000 ticks). Only then can the egg be hatched through the GUI button.
 */
public class DragonIncubatorTile extends TileEntity implements ITickableTileEntity, IInventory {
    public static final int INCUBATION_TICKS = 24000;

    private final NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);
    private int progress;
    private int readyFlag;
    private int age;

    public final IIntArray data = new IIntArray() {
        @Override
        public int get(int index) {
            return index == 0 ? progress : index == 1 ? INCUBATION_TICKS : readyFlag;
        }

        @Override
        public void set(int index, int value) {
            if (index == 0) {
                progress = value;
            } else if (index == 2) {
                readyFlag = value;
            }
        }

        @Override
        public int getCount() {
            return 3;
        }
    };

    public DragonIncubatorTile() {
        super(DragonIncubatorRegistry.TILE.get());
    }

    @Override
    public void tick() {
        if (level == null || level.isClientSide) {
            return;
        }
        ItemStack egg = items.get(0);
        boolean hasEgg = !egg.isEmpty() && egg.getItem() instanceof DragonEggItem;
        if (!hasEgg) {
            if (progress != 0 || readyFlag != 0) {
                progress = 0;
                readyFlag = 0;
                setChanged();
            }
            return;
        }
        if (progress < INCUBATION_TICKS) {
            progress++;
            age++;
            ServerWorld world = (ServerWorld) level;
            if (age % 10 == 0) {
                world.sendParticles(ParticleTypes.FLAME, worldPosition.getX() + 0.5D,
                        worldPosition.getY() + 1.02D, worldPosition.getZ() + 0.5D,
                        2, 0.25D, 0.02D, 0.25D, 0.005D);
            }
            if (age % 30 == 0) {
                world.sendParticles(ParticleTypes.PORTAL, worldPosition.getX() + 0.5D,
                        worldPosition.getY() + 1.05D, worldPosition.getZ() + 0.5D,
                        3, 0.2D, 0.05D, 0.2D, 0.02D);
            }
            if (progress == INCUBATION_TICKS) {
                level.playSound(null, worldPosition, SoundEvents.ENDER_DRAGON_AMBIENT,
                        SoundCategory.BLOCKS, 0.35F, 1.6F);
                setChanged();
            } else if (progress % 20 == 0) {
                setChanged();
            }
        }
        int ready = progress >= INCUBATION_TICKS ? 1 : 0;
        if (ready != readyFlag) {
            readyFlag = ready;
            setChanged();
        }
    }

    /** Server-side hatch. Spawns an already tamed baby owned by the egg owner and records its pedigree. */
    public boolean hatch(ServerWorld world, @Nullable UUID fallbackOwner) {
        ItemStack egg = items.get(0);
        if (progress < INCUBATION_TICKS || egg.isEmpty() || !(egg.getItem() instanceof DragonEggItem)) {
            return false;
        }
        EntityType<?> type = DragonEggItem.species(egg);
        if (type == null) {
            return false;
        }
        Entity created = type.create(world);
        if (!(created instanceof InfectedDragonEntity)) {
            return false;
        }
        InfectedDragonEntity dragon = (InfectedDragonEntity) created;
        UUID owner = DragonEggItem.owner(egg);
        if (owner == null) {
            owner = fallbackOwner;
        }
        if (owner != null) {
            dragon.setTame(true);
            dragon.setOwnerUUID(owner);
        }
        dragon.setAgeInTicks(0);
        dragon.setMutation(DragonEggItem.mutation(egg));
        dragon.setPersistenceRequired();
        dragon.moveTo(worldPosition.getX() + 0.5D, worldPosition.getY() + 1.0D, worldPosition.getZ() + 0.5D,
                world.random.nextFloat() * 360.0F, 0.0F);
        if (!world.addFreshEntity(dragon)) {
            return false;
        }
        DragonPedigree.onHatched(dragon, DragonEggItem.parentA(egg), DragonEggItem.parentB(egg));
        items.set(0, ItemStack.EMPTY);
        progress = 0;
        readyFlag = 0;
        setChanged();
        world.playSound(null, worldPosition, SoundEvents.ENDER_DRAGON_GROWL,
                SoundCategory.BLOCKS, 0.7F, 1.35F);
        world.sendParticles(ParticleTypes.END_ROD, worldPosition.getX() + 0.5D,
                worldPosition.getY() + 1.1D, worldPosition.getZ() + 0.5D,
                16, 0.3D, 0.25D, 0.3D, 0.04D);
        return true;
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
        readyFlag = isReady() ? 1 : 0;
    }

    private boolean isReady() {
        ItemStack stack = items.get(0);
        return progress >= INCUBATION_TICKS && !stack.isEmpty() && stack.getItem() instanceof DragonEggItem;
    }

    @Override
    public int getContainerSize() {
        return 1;
    }

    @Override
    public boolean isEmpty() {
        return items.get(0).isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack removed = ItemStackHelper.removeItem(items, slot, amount);
        if (slot == 0 && !removed.isEmpty()) {
            progress = 0;
            readyFlag = 0;
        }
        setChanged();
        return removed;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack removed = ItemStackHelper.takeItem(items, slot);
        if (slot == 0 && !removed.isEmpty()) {
            progress = 0;
            readyFlag = 0;
        }
        return removed;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        ItemStack previous = items.get(slot);
        boolean changed = previous.isEmpty() != stack.isEmpty()
                || !ItemStack.isSame(previous, stack)
                || !ItemStack.tagMatches(previous, stack);
        items.set(slot, stack);
        if (slot == 0 && changed) {
            progress = 0;
            readyFlag = 0;
        }
        setChanged();
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == 0 && stack.getItem() instanceof DragonEggItem;
    }

    @Override
    public boolean stillValid(PlayerEntity player) {
        return level != null && level.getBlockEntity(worldPosition) == this;
    }

    @Override
    public void clearContent() {
        items.clear();
        progress = 0;
        readyFlag = 0;
    }
}
