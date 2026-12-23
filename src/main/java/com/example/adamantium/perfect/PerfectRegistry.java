package com.example.adamantium.perfect;

import java.util.function.Supplier;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.AxeItem;
import net.minecraft.item.HoeItem;
import net.minecraft.item.Item;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.SwordItem;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** The perfect adamantium branch. It never needs anything from the elemental branch. */
public class PerfectRegistry {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, AdamantiumMod.MOD_ID);
    public static final RegistryObject<SoundEvent> PERFECT_EQUIP = sound("item.perfect.equip");
    public static final RegistryObject<SoundEvent> ABSOLUTE_EQUIP = sound("item.absolute.equip");
    public static final RegistryObject<SoundEvent> ABSOLUTE_CRAFT = sound("block.absolute.craft");

    public static final RegistryObject<Item> PURE_ADAMANTIUM = item("pure_adamantium", () -> new Item(props()));
    public static final RegistryObject<Item> PERFECT_CRYSTAL = item("perfect_crystal", () -> new Item(props()));
    public static final RegistryObject<Item> PERFECTION_CORE = item("perfection_core", () -> new Item(props()));
    public static final RegistryObject<Item> ANCIENT_CATALYST = item("ancient_catalyst", () -> new Item(props()));
    public static final RegistryObject<Item> INGOT = item("perfect_adamantium_ingot", () -> new Item(props()));
    public static final RegistryObject<Item> REFINED_PERFECT_CRYSTAL = item("refined_perfect_crystal", () -> new Item(props()));
    public static final RegistryObject<Item> PERFECTED_CORE = item("perfected_core", () -> new Item(props()));
    public static final RegistryObject<Item> PURE_ADAMANTIUM_PLATE = item("pure_adamantium_plate", () -> new Item(props()));
    public static final RegistryObject<Item> REFINED_PERFECT_ADAMANTIUM_INGOT = item("refined_perfect_adamantium_ingot", () -> new Item(props()));
    public static final RegistryObject<Item> ETERNAL_CRYSTAL = item("eternal_crystal", () -> new Item(props()));
    public static final RegistryObject<Item> ABSOLUTE_CORE = item("absolute_core", () -> new Item(props()));
    public static final RegistryObject<Item> ABSOLUTE_ADAMANTIUM_INGOT = item("absolute_adamantium_ingot", () -> new Item(props()));

    public static final PerfectArmorMaterial PERFECT_ARMOR = new PerfectArmorMaterial(1);
    private static final PerfectTier PERFECT_SWORD_TIER = new PerfectTier(5000, 14.0F);
    private static final PerfectTier PERFECT_TOOL_TIER = new PerfectTier(6000, 14.0F);
    public static final RegistryObject<Item> PERFECT_SWORD = item("perfect_sword",
            () -> new SwordItem(PERFECT_SWORD_TIER, 12, -2.4F, props()));
    public static final RegistryObject<Item> PERFECT_PICKAXE = item("perfect_pickaxe",
            () -> new PickaxeItem(PERFECT_TOOL_TIER, 3, -2.8F, props()));
    public static final RegistryObject<Item> PERFECT_AXE = item("perfect_axe",
            () -> new AxeItem(PERFECT_TOOL_TIER, 11.0F, -3.0F, props()));
    public static final RegistryObject<Item> PERFECT_SHOVEL = item("perfect_shovel",
            () -> new ShovelItem(PERFECT_TOOL_TIER, 3.5F, -3.0F, props()));
    public static final RegistryObject<Item> PERFECT_HOE = item("perfect_hoe",
            () -> new HoeItem(PERFECT_TOOL_TIER, -3, 0.0F, props()));
    public static final RegistryObject<Item> PERFECT_HELMET = item("perfect_helmet",
            () -> new ArmorItem(PERFECT_ARMOR, EquipmentSlotType.HEAD, props()));
    public static final RegistryObject<Item> PERFECT_CHESTPLATE = item("perfect_chestplate",
            () -> new ArmorItem(PERFECT_ARMOR, EquipmentSlotType.CHEST, props()));
    public static final RegistryObject<Item> PERFECT_LEGGINGS = item("perfect_leggings",
            () -> new ArmorItem(PERFECT_ARMOR, EquipmentSlotType.LEGS, props()));
    public static final RegistryObject<Item> PERFECT_BOOTS = item("perfect_boots",
            () -> new ArmorItem(PERFECT_ARMOR, EquipmentSlotType.FEET, props()));

    public static final PerfectArmorMaterial REFINED_ARMOR = new PerfectArmorMaterial(2);
    private static final PerfectTier REFINED_SWORD_TIER = new PerfectTier(7000, 15.0F);
    private static final PerfectTier REFINED_TOOL_TIER = new PerfectTier(7000, 15.0F);
    public static final RegistryObject<Item> REFINED_SWORD = item("refined_sword",
            () -> new SwordItem(REFINED_SWORD_TIER, 14, -2.4F, props()));
    public static final RegistryObject<Item> REFINED_PICKAXE = item("refined_pickaxe",
            () -> new PickaxeItem(REFINED_TOOL_TIER, 4, -2.8F, props()));
    public static final RegistryObject<Item> REFINED_AXE = item("refined_axe",
            () -> new AxeItem(REFINED_TOOL_TIER, 13.0F, -3.0F, props()));
    public static final RegistryObject<Item> REFINED_SHOVEL = item("refined_shovel",
            () -> new ShovelItem(REFINED_TOOL_TIER, 4.5F, -3.0F, props()));
    public static final RegistryObject<Item> REFINED_HOE = item("refined_hoe",
            () -> new HoeItem(REFINED_TOOL_TIER, -3, 0.0F, props()));
    public static final RegistryObject<Item> REFINED_HELMET = item("refined_helmet",
            () -> new ArmorItem(REFINED_ARMOR, EquipmentSlotType.HEAD, props()));
    public static final RegistryObject<Item> REFINED_CHESTPLATE = item("refined_chestplate",
            () -> new ArmorItem(REFINED_ARMOR, EquipmentSlotType.CHEST, props()));
    public static final RegistryObject<Item> REFINED_LEGGINGS = item("refined_leggings",
            () -> new ArmorItem(REFINED_ARMOR, EquipmentSlotType.LEGS, props()));
    public static final RegistryObject<Item> REFINED_BOOTS = item("refined_boots",
            () -> new ArmorItem(REFINED_ARMOR, EquipmentSlotType.FEET, props()));

    public static final PerfectArmorMaterial ABSOLUTE_ARMOR = new PerfectArmorMaterial(3);
    private static final PerfectTier ABSOLUTE_SWORD_TIER = new PerfectTier(10000, 16.0F);
    private static final PerfectTier ABSOLUTE_TOOL_TIER = new PerfectTier(10000, 16.0F);
    public static final RegistryObject<Item> ABSOLUTE_SWORD = item("absolute_sword",
            () -> new SwordItem(ABSOLUTE_SWORD_TIER, 16, -2.4F, props()));
    public static final RegistryObject<Item> ABSOLUTE_PICKAXE = item("absolute_pickaxe",
            () -> new PickaxeItem(ABSOLUTE_TOOL_TIER, 5, -2.8F, props()));
    public static final RegistryObject<Item> ABSOLUTE_AXE = item("absolute_axe",
            () -> new AxeItem(ABSOLUTE_TOOL_TIER, 15.0F, -3.0F, props()));
    public static final RegistryObject<Item> ABSOLUTE_SHOVEL = item("absolute_shovel",
            () -> new ShovelItem(ABSOLUTE_TOOL_TIER, 5.5F, -3.0F, props()));
    public static final RegistryObject<Item> ABSOLUTE_HOE = item("absolute_hoe",
            () -> new HoeItem(ABSOLUTE_TOOL_TIER, -3, 0.0F, props()));
    public static final RegistryObject<Item> ABSOLUTE_HELMET = item("absolute_helmet",
            () -> new ArmorItem(ABSOLUTE_ARMOR, EquipmentSlotType.HEAD, props()));
    public static final RegistryObject<Item> ABSOLUTE_CHESTPLATE = item("absolute_chestplate",
            () -> new ArmorItem(ABSOLUTE_ARMOR, EquipmentSlotType.CHEST, props()));
    public static final RegistryObject<Item> ABSOLUTE_LEGGINGS = item("absolute_leggings",
            () -> new ArmorItem(ABSOLUTE_ARMOR, EquipmentSlotType.LEGS, props()));
    public static final RegistryObject<Item> ABSOLUTE_BOOTS = item("absolute_boots",
            () -> new ArmorItem(ABSOLUTE_ARMOR, EquipmentSlotType.FEET, props()));

    private static Item.Properties props() {
        return new Item.Properties().tab(AdamantiumMod.TAB).fireResistant();
    }

    private static RegistryObject<Item> item(String name, Supplier<Item> supplier) {
        return AdamantiumMod.ITEMS.register(name, supplier);
    }

    private static RegistryObject<SoundEvent> sound(String id) {
        return SOUNDS.register(id, () -> new SoundEvent(new ResourceLocation(AdamantiumMod.MOD_ID, id)));
    }

    public static void register(IEventBus bus) {
        SOUNDS.register(bus);
        MinecraftForge.EVENT_BUS.register(PerfectEvents.class);
    }
}
