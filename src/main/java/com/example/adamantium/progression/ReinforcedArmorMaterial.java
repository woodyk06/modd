package com.example.adamantium.progression;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.SoundEvent;

public class ReinforcedArmorMaterial implements IArmorMaterial {
    // order: boots, leggings, chestplate, helmet
    private static final int[] DURABILITY = {13, 15, 16, 11};
    private static final int[] DEFENSE = {3, 6, 9, 5};

    @Override public int getDurabilityForSlot(EquipmentSlotType slot) { return DURABILITY[slot.getIndex()] * 45; }
    @Override public int getDefenseForSlot(EquipmentSlotType slot) { return DEFENSE[slot.getIndex()]; }
    @Override public int getEnchantmentValue() { return 14; }
    @Override public SoundEvent getEquipSound() { return ProgressionRegistry.EQUIP_SOUND.get(); }
    @Override public Ingredient getRepairIngredient() { return Ingredient.of(AdamantiumMod.ADAMANTIUM_INGOT.get()); }
    @Override public String getName() { return AdamantiumMod.MOD_ID + ":reinforced"; }
    @Override public float getToughness() { return 3.0F; }
    @Override public float getKnockbackResistance() { return 0.05F; }
}
