package com.example.adamantium.elemental;

import net.minecraft.item.IItemTier;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.LazyValue;

public final class ElementalTiers {
    private ElementalTiers() {}

    private static final LazyValue<Ingredient> REPAIR = new LazyValue<>(
            () -> Ingredient.of(ElementalItems.ELEMENTAL_INGOT.get()));

    public static final IItemTier FIRE   = make(3500, 10.0F, 4, 4, 15);
    public static final IItemTier ICE    = make(3500, 10.0F, 4, 4, 15);
    public static final IItemTier STORM  = make(3500, 10.0F, 5, 4, 15);
    public static final IItemTier NATURE = make(4000, 10.0F, 3, 4, 15);

    private static IItemTier make(int uses, float speed, int dmgBonus, int level, int ench) {
        return new IItemTier() {
            public int getUses() { return uses; }
            public float getSpeed() { return speed; }
            public float getAttackDamageBonus() { return dmgBonus; }
            public int getLevel() { return level; }
            public int getEnchantmentValue() { return ench; }
            public Ingredient getRepairIngredient() { return REPAIR.get(); }
        };
    }
}
