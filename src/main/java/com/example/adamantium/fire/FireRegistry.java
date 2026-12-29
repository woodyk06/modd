package com.example.adamantium.fire;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.IItemTier;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.crafting.Ingredient;
import net.minecraftforge.fml.RegistryObject;

/** The first fire set: an independent branch at absolute-adamantium power. */
public class FireRegistry {
    public static final IArmorMaterial FIRE_ARMOR = new FireArmorMaterial();

    public static final IItemTier FIRE_TIER = new IItemTier() {
        @Override public int getUses() { return 10000; }
        @Override public float getSpeed() { return 16.0F; }
        @Override public float getAttackDamageBonus() { return 3.0F; }
        @Override public int getLevel() { return 4; }
        @Override public int getEnchantmentValue() { return 18; }
        @Override public Ingredient getRepairIngredient() { return Ingredient.of(AdamantiumMod.ADAMANTIUM_INGOT.get()); }
    };

    public static final RegistryObject<Item> FIRE_SWORD = AdamantiumMod.ITEMS.register("fire_sword",
            () -> new FireSwordItem(FIRE_TIER, 16, -2.4F, new Item.Properties().tab(AdamantiumMod.TAB)));
    public static final RegistryObject<Item> FIRE_HELMET = armor("fire_helmet", EquipmentSlotType.HEAD);
    public static final RegistryObject<Item> FIRE_CHESTPLATE = armor("fire_chestplate", EquipmentSlotType.CHEST);
    public static final RegistryObject<Item> FIRE_LEGGINGS = armor("fire_leggings", EquipmentSlotType.LEGS);
    public static final RegistryObject<Item> FIRE_BOOTS = armor("fire_boots", EquipmentSlotType.FEET);

    /** Loads this class during mod construction so the deferred items register in time. */
    public static void init() { }

    private static RegistryObject<Item> armor(String name, EquipmentSlotType slot) {
        return AdamantiumMod.ITEMS.register(name,
                () -> new ArmorItem(FIRE_ARMOR, slot, new Item.Properties().tab(AdamantiumMod.TAB)));
    }

    public static boolean isFireSword(ItemStack stack) {
        return stack.getItem() == FIRE_SWORD.get();
    }

    /** How many pieces of the fire set the player is wearing. */
    public static int pieces(net.minecraft.entity.LivingEntity entity) {
        int count = 0;
        for (ItemStack stack : entity.getArmorSlots()) {
            if (stack.getItem() instanceof ArmorItem && ((ArmorItem) stack.getItem()).getMaterial() == FIRE_ARMOR) {
                count++;
            }
        }
        return count;
    }
}
