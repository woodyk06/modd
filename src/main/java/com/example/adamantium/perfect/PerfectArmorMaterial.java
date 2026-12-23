package com.example.adamantium.perfect;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.SoundEvent;

public class PerfectArmorMaterial implements IArmorMaterial {
    private static final int[] DURABILITY = {13, 15, 16, 11};
    // order: boots, leggings, chestplate, helmet (totals 32, 36, 40)
    private static final int[][] DEFENSE = {{6, 9, 11, 6}, {7, 10, 12, 7}, {8, 11, 13, 8}};
    public final int level; // 1..3

    public PerfectArmorMaterial(int level) {
        this.level = level;
    }

    @Override public int getDurabilityForSlot(EquipmentSlotType slot) { return DURABILITY[slot.getIndex()] * (60 + level * 20); }
    @Override public int getDefenseForSlot(EquipmentSlotType slot) { return DEFENSE[level - 1][slot.getIndex()]; }
    @Override public int getEnchantmentValue() { return 18; }
    @Override public SoundEvent getEquipSound() {
        return level == 3 ? PerfectRegistry.ABSOLUTE_EQUIP.get() : PerfectRegistry.PERFECT_EQUIP.get();
    }
    @Override public Ingredient getRepairIngredient() { return Ingredient.of(PerfectRegistry.INGOT.get()); }
    @Override public String getName() { return AdamantiumMod.MOD_ID + ":" + new String[]{"perfect", "refined", "absolute"}[level - 1]; }
    @Override public float getToughness() { return 2.0F + level; }
    @Override public float getKnockbackResistance() { return 0.05F + 0.05F * level; }
}
