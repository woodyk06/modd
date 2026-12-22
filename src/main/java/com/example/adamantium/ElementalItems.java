package com.example.adamantium.elemental;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.SwordItem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ElementalItems {
    private ElementalItems() {}

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, AdamantiumMod.MOD_ID);

    private static RegistryObject<Item> simple(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties().tab(AdamantiumMod.TAB)));
    }

    private static RegistryObject<Item> armor(String name,
                                              net.minecraft.item.IArmorMaterial material,
                                              EquipmentSlotType slot) {
        return ITEMS.register(name, () -> new ArmorItem(material, slot,
                new Item.Properties().tab(AdamantiumMod.TAB)));
    }

    // --- Материалы (§3.2 + улучшенный слиток для рецепта) ---
    public static final RegistryObject<Item> IMPROVED_INGOT           = simple("improved_adamantium_ingot");
    public static final RegistryObject<Item> FIRE_CRYSTAL             = simple("fire_crystal");
    public static final RegistryObject<Item> ICE_CRYSTAL              = simple("ice_crystal");
    public static final RegistryObject<Item> STORM_CRYSTAL            = simple("storm_crystal");
    public static final RegistryObject<Item> NATURE_CRYSTAL           = simple("nature_crystal");
    public static final RegistryObject<Item> ELEMENTAL_CORE           = simple("elemental_core");
    public static final RegistryObject<Item> ELEMENTAL_DUST           = simple("elemental_dust");
    public static final RegistryObject<Item> ELEMENTAL_INGOT          = simple("elemental_adamantium_ingot");
    public static final RegistryObject<Item> PERFECT_ELEMENTAL_CRYSTAL = simple("perfect_elemental_crystal");

    // --- Мечи (§3.5): 12 / 12 / 13 / 11 урона ---
    public static final RegistryObject<Item> FIRE_SWORD = ITEMS.register("fire_sword",
            () -> new SwordItem(ElementalTiers.FIRE, 7, -2.4F, new Item.Properties().tab(AdamantiumMod.TAB)));
    public static final RegistryObject<Item> ICE_SWORD = ITEMS.register("ice_sword",
            () -> new SwordItem(ElementalTiers.ICE, 7, -2.4F, new Item.Properties().tab(AdamantiumMod.TAB)));
    public static final RegistryObject<Item> STORM_SWORD = ITEMS.register("storm_sword",
            () -> new SwordItem(ElementalTiers.STORM, 7, -2.4F, new Item.Properties().tab(AdamantiumMod.TAB)));
    public static final RegistryObject<Item> NATURE_SWORD = ITEMS.register("nature_sword",
            () -> new SwordItem(ElementalTiers.NATURE, 7, -2.4F, new Item.Properties().tab(AdamantiumMod.TAB)));

    // --- Броня: Огонь (24) ---
    public static final RegistryObject<Item> FIRE_HELMET     = armor("fire_helmet",     ElementalArmorMaterial.FIRE, EquipmentSlotType.HEAD);
    public static final RegistryObject<Item> FIRE_CHESTPLATE = armor("fire_chestplate", ElementalArmorMaterial.FIRE, EquipmentSlotType.CHEST);
    public static final RegistryObject<Item> FIRE_LEGGINGS   = armor("fire_leggings",   ElementalArmorMaterial.FIRE, EquipmentSlotType.LEGS);
    public static final RegistryObject<Item> FIRE_BOOTS      = armor("fire_boots",      ElementalArmorMaterial.FIRE, EquipmentSlotType.FEET);

    // --- Броня: Лёд (24) ---
    public static final RegistryObject<Item> ICE_HELMET     = armor("ice_helmet",     ElementalArmorMaterial.ICE, EquipmentSlotType.HEAD);
    public static final RegistryObject<Item> ICE_CHESTPLATE = armor("ice_chestplate", ElementalArmorMaterial.ICE, EquipmentSlotType.CHEST);
    public static final RegistryObject<Item> ICE_LEGGINGS   = armor("ice_leggings",   ElementalArmorMaterial.ICE, EquipmentSlotType.LEGS);
    public static final RegistryObject<Item> ICE_BOOTS      = armor("ice_boots",      ElementalArmorMaterial.ICE, EquipmentSlotType.FEET);

    // --- Броня: Гроза (23) ---
    public static final RegistryObject<Item> STORM_HELMET     = armor("storm_helmet",     ElementalArmorMaterial.STORM, EquipmentSlotType.HEAD);
    public static final RegistryObject<Item> STORM_CHESTPLATE = armor("storm_chestplate", ElementalArmorMaterial.STORM, EquipmentSlotType.CHEST);
    public static final RegistryObject<Item> STORM_LEGGINGS   = armor("storm_leggings",   ElementalArmorMaterial.STORM, EquipmentSlotType.LEGS);
    public static final RegistryObject<Item> STORM_BOOTS      = armor("storm_boots",      ElementalArmorMaterial.STORM, EquipmentSlotType.FEET);

    // --- Броня: Природа (25) ---
    public static final RegistryObject<Item> NATURE_HELMET     = armor("nature_helmet",     ElementalArmorMaterial.NATURE, EquipmentSlotType.HEAD);
    public static final RegistryObject<Item> NATURE_CHESTPLATE = armor("nature_chestplate", ElementalArmorMaterial.NATURE, EquipmentSlotType.CHEST);
    public static final RegistryObject<Item> NATURE_LEGGINGS   = armor("nature_leggings",   ElementalArmorMaterial.NATURE, EquipmentSlotType.LEGS);
    public static final RegistryObject<Item> NATURE_BOOTS      = armor("nature_boots",      ElementalArmorMaterial.NATURE, EquipmentSlotType.FEET);

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}
