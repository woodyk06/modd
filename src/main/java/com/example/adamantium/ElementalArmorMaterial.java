package com.example.adamantium;

import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;

/** Armor material used only by the additive elemental equipment. */
public class ElementalArmorMaterial implements IArmorMaterial {
    private final String name;
    private final int durability;
    private final int[] defense;
    private final int enchantment;
    public ElementalArmorMaterial(String name, int durability, int[] defense, int enchantment) {
        this.name = name; this.durability = durability; this.defense = defense; this.enchantment = enchantment;
    }
    public int getDurabilityForSlot(EquipmentSlotType slot) { return durability * new int[]{13,15,16,11}[slot.getIndex()]; }
    public int getDefenseForSlot(EquipmentSlotType slot) { return defense[slot.getIndex()]; }
    public int getEnchantmentValue() { return enchantment; }
    public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_DIAMOND; }
    public Ingredient getRepairIngredient() { return Ingredient.of(ElementalMagic.ELEMENTAL_CORE); }
    public String getName() { return "adamantium:" + name; }
    public float getToughness() { return 2.0F; }
    public float getKnockbackResistance() { return 0.05F; }
}
