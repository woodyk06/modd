package com.example.adamantium.dragon;

import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.registries.ForgeRegistries;

/** A dragon egg laid by a breeding pair. Carries the chosen species, the owner and both parent UUIDs. */
public class DragonEggItem extends Item {
    private static final String SPECIES = "Species";
    private static final String OWNER = "Owner";
    private static final String PARENT_A = "ParentA";
    private static final String PARENT_B = "ParentB";
    private static final String MUTATION = "Mutation";

    public DragonEggItem(Properties properties) {
        super(properties);
    }

    public static ItemStack create(EntityType<?> type, @Nullable UUID owner,
                                   @Nullable UUID parentA, @Nullable UUID parentB, int mutation) {
        ItemStack stack = new ItemStack(DragonIncubatorRegistry.DRAGON_EGG.get());
        CompoundNBT tag = new CompoundNBT();
        ResourceLocation key = ForgeRegistries.ENTITIES.getKey(type);
        if (key != null) {
            tag.putString(SPECIES, key.toString());
        }
        if (owner != null) {
            tag.putUUID(OWNER, owner);
        }
        if (parentA != null) {
            tag.putUUID(PARENT_A, parentA);
        }
        if (parentB != null) {
            tag.putUUID(PARENT_B, parentB);
        }
        if (mutation != DragonMutation.NONE) {
            tag.putInt(MUTATION, DragonMutation.clamp(mutation));
        }
        stack.setTag(tag);
        return stack;
    }

    public static int mutation(ItemStack stack) {
        CompoundNBT tag = stack.getTag();
        return tag == null ? DragonMutation.NONE : DragonMutation.clamp(tag.getInt(MUTATION));
    }

    @Nullable
    public static EntityType<?> species(ItemStack stack) {
        CompoundNBT tag = stack.getTag();
        if (tag == null || !tag.contains(SPECIES)) {
            return null;
        }
        ResourceLocation key = ResourceLocation.tryParse(tag.getString(SPECIES));
        return key == null ? null : ForgeRegistries.ENTITIES.getValue(key);
    }

    @Nullable
    public static UUID owner(ItemStack stack) {
        return uuid(stack, OWNER);
    }

    @Nullable
    public static UUID parentA(ItemStack stack) {
        return uuid(stack, PARENT_A);
    }

    @Nullable
    public static UUID parentB(ItemStack stack) {
        return uuid(stack, PARENT_B);
    }

    @Nullable
    private static UUID uuid(ItemStack stack, String key) {
        CompoundNBT tag = stack.getTag();
        return tag != null && tag.hasUUID(key) ? tag.getUUID(key) : null;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip,
                                ITooltipFlag flag) {
        EntityType<?> type = species(stack);
        if (type != null) {
            tooltip.add(new TranslationTextComponent("item.adamantium.dragon_egg.species",
                    new TranslationTextComponent(type.getDescriptionId())));
        }
        int mutation = mutation(stack);
        if (type != null && mutation != DragonMutation.NONE) {
            ResourceLocation key = ForgeRegistries.ENTITIES.getKey(type);
            String speciesId = key == null ? "" : key.toString();
            tooltip.add(new TranslationTextComponent("item.adamantium.dragon_egg.mutation",
                    DragonMutation.name(speciesId, mutation))
                    .withStyle(DragonMutation.style(speciesId, mutation)));
        }
        tooltip.add(new TranslationTextComponent("item.adamantium.dragon_egg.incubate"));
    }
}
