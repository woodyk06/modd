package com.example.adamantium.fire;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;

/** Absolute-adamantium tier fire armor: same protection, but burns and shields against fire. */
public class FireArmorMaterial implements IArmorMaterial {
    private static final int[] DURABILITY = {13, 15, 16, 11};
    private static final int[] DEFENSE = {8, 11, 13, 8};

    @Override public int getDurabilityForSlot(EquipmentSlotType slot) { return DURABILITY[slot.getIndex()] * 120; }
    @Override public int getDefenseForSlot(EquipmentSlotType slot) { return DEFENSE[slot.getIndex()]; }
    @Override public int getEnchantmentValue() { return 18; }
    @Override public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_NETHERITE; }
    @Override public Ingredient getRepairIngredient() { return Ingredient.of(AdamantiumMod.ADAMANTIUM_INGOT.get()); }
    @Override public String getName() { return AdamantiumMod.MOD_ID + ":fire"; }
    @Override public float getToughness() { return 5.0F; }
    @Override public float getKnockbackResistance() { return 0.2F; }
}
