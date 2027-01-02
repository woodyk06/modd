package com.example.adamantium.dark;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;

public class DarkArmorMaterial implements IArmorMaterial {
    private static final int[] DURABILITY = {13, 15, 16, 11};
    // order: boots, leggings, chestplate, helmet (total 34: above perfect 32, below refined 36)
    private static final int[] DEFENSE = {7, 9, 12, 6};

    @Override public int getDurabilityForSlot(EquipmentSlotType slot) { return DURABILITY[slot.getIndex()] * 90; }
    @Override public int getDefenseForSlot(EquipmentSlotType slot) { return DEFENSE[slot.getIndex()]; }
    @Override public int getEnchantmentValue() { return 18; }
    @Override public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_NETHERITE; }
    @Override public Ingredient getRepairIngredient() { return Ingredient.of(AdamantiumMod.DARK_INGOT.get()); }
    @Override public String getName() { return AdamantiumMod.MOD_ID + ":dark_adamantium"; }
    @Override public float getToughness() { return 3.5F; }
    @Override public float getKnockbackResistance() { return 0.125F; }
}
