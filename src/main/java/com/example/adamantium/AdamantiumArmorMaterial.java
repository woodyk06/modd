package com.example.adamantium;

import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.LazyValue;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;

public class ElementalArmorMaterial implements IArmorMaterial {
    private static final int[] DURABILITY = {13, 15, 16, 11};

    private final String id;
    private final int[] defense;
    private final int mult;
    private final int enchantability;

    private ElementalArmorMaterial(String id, int[] defense, int mult) {
        this(id, mult, defense, 15);
    }

    public ElementalArmorMaterial(String id, int mult, int[] defense, int enchantability) {
        this.id = id;
        this.mult = mult;
        this.defense = defense;
        this.enchantability = enchantability;
    }

    public static final ElementalArmorMaterial FIRE   = new ElementalArmorMaterial("fire",   new int[]{4, 7, 9, 4}, 35);
    public static final ElementalArmorMaterial ICE    = new ElementalArmorMaterial("ice",    new int[]{4, 7, 9, 4}, 35);
    public static final ElementalArmorMaterial STORM  = new ElementalArmorMaterial("storm",  new int[]{4, 6, 9, 4}, 35);
    public static final ElementalArmorMaterial NATURE = new ElementalArmorMaterial("nature", new int[]{4, 7, 10, 4}, 40);

    private final LazyValue<Ingredient> repair = new LazyValue<>(
            () -> Ingredient.of(ElementalItems.ELEMENTAL_INGOT.get()));

    @Override
    public int getDurabilityForSlot(EquipmentSlotType slot) { return DURABILITY[slot.getIndex()] * mult; }

    @Override
    public int getDefenseForSlot(EquipmentSlotType slot) { return defense[slot.getIndex()]; }

    @Override
    public int getEnchantmentValue() { return enchantability; }

    @Override
    public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_DIAMOND; }

    @Override
    public Ingredient getRepairIngredient() { return repair.get(); }

    @Override
    public String getName() { return "adamantium:elemental_" + id; }

    @Override
    public float getToughness() { return 2.5F; }

    @Override
    public float getKnockbackResistance() { return 0.0F; }
}
