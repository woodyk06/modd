package com.example.adamantium.perfect;

import net.minecraft.item.IItemTier;
import net.minecraft.item.crafting.Ingredient;

public class PerfectTier implements IItemTier {
    private final int uses;
    private final float speed;

    public PerfectTier(int uses, float speed) {
        this.uses = uses;
        this.speed = speed;
    }

    @Override public int getUses() { return uses; }
    @Override public float getSpeed() { return speed; }
    @Override public float getAttackDamageBonus() { return 3.0F; }
    @Override public int getLevel() { return 4; }
    @Override public int getEnchantmentValue() { return 18; }
    @Override public Ingredient getRepairIngredient() { return Ingredient.of(PerfectRegistry.INGOT.get()); }
}
