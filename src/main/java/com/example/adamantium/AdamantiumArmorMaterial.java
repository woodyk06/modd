package com.example.adamantium;

import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.LazyValue;


public class AdamantiumArmorMaterial implements IArmorMaterial {
    private static final int[] DURABILITY = {13, 15, 16, 11};
    private static final int[] DEFENSE = {3, 6, 8, 5};
    private final LazyValue<Ingredient> repair = new LazyValue<>(
            () -> Ingredient.of(AdamantiumMod.ADAMANTIUM_INGOT.get()));

    public int getDurabilityForSlot(EquipmentSlotType slot) {
        return DURABILITY[slot.getIndex()] * 33;
    }
    public int getDefenseForSlot(EquipmentSlotType slot) { return DEFENSE[slot.getIndex()]; }
    public int getEnchantmentValue() { return 10; }
    public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_DIAMOND; }
    public Ingredient getRepairIngredient() { return repair.get(); }
    public String getName() { return AdamantiumMod.MOD_ID + ":adamantium"; }
    public float getToughness() { return 2.0F; }
    public float getKnockbackResistance() { return 0.0F; }
}
