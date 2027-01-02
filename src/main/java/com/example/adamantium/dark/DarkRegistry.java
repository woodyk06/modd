package com.example.adamantium.dark;

import java.util.function.Supplier;

import com.example.adamantium.AdamantiumMod;
import com.example.adamantium.path.DarkBowItem;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.AxeItem;
import net.minecraft.item.HoeItem;
import net.minecraft.item.Item;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.SwordItem;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;

/** Dark adamantium gear, crafted at the 6x6 table from adamantium gear and dark ingots. */
public class DarkRegistry {
    public static final DarkArmorMaterial ARMOR = new DarkArmorMaterial();
    private static final DarkTier SWORD_TIER = new DarkTier(5600, 14.5F);
    private static final DarkTier TOOL_TIER = new DarkTier(6500, 14.5F);

    public static final RegistryObject<Item> BOW = item("dark_adamantium_bow",
            () -> new DarkBowItem(new Item.Properties().durability(1100).tab(AdamantiumMod.TAB)));
    public static final RegistryObject<Item> SWORD = item("dark_adamantium_sword",
            () -> new SwordItem(SWORD_TIER, 13, -2.4F, props()));
    public static final RegistryObject<Item> PICKAXE = item("dark_adamantium_pickaxe",
            () -> new PickaxeItem(TOOL_TIER, 3, -2.8F, props()));
    public static final RegistryObject<Item> AXE = item("dark_adamantium_axe",
            () -> new AxeItem(TOOL_TIER, 12.0F, -3.0F, props()));
    public static final RegistryObject<Item> SHOVEL = item("dark_adamantium_shovel",
            () -> new ShovelItem(TOOL_TIER, 4.0F, -3.0F, props()));
    public static final RegistryObject<Item> HOE = item("dark_adamantium_hoe",
            () -> new HoeItem(TOOL_TIER, -3, 0.0F, props()));

    public static final RegistryObject<Item> HELMET = item("dark_adamantium_helmet",
            () -> new ArmorItem(ARMOR, EquipmentSlotType.HEAD, props()));
    public static final RegistryObject<Item> CHESTPLATE = item("dark_adamantium_chestplate",
            () -> new ArmorItem(ARMOR, EquipmentSlotType.CHEST, props()));
    public static final RegistryObject<Item> LEGGINGS = item("dark_adamantium_leggings",
            () -> new ArmorItem(ARMOR, EquipmentSlotType.LEGS, props()));
    public static final RegistryObject<Item> BOOTS = item("dark_adamantium_boots",
            () -> new ArmorItem(ARMOR, EquipmentSlotType.FEET, props()));

    private static Item.Properties props() {
        return new Item.Properties().tab(AdamantiumMod.TAB).fireResistant();
    }

    private static RegistryObject<Item> item(String name, Supplier<Item> supplier) {
        return AdamantiumMod.ITEMS.register(name, supplier);
    }

    public static void register(IEventBus bus) {
        MinecraftForge.EVENT_BUS.register(DarkEvents.class);
    }
}
