package com.example.adamantium;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.OreBlock;
import net.minecraft.item.*;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.util.SoundEvents;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.GenerationStage;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.OreFeatureConfig;
import net.minecraftforge.common.ToolType;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.RegistryObject;


@Mod(AdamantiumMod.MOD_ID)
public class AdamantiumMod {
    public static final String MOD_ID = "adamantium";

    public static final ItemGroup TAB = new ItemGroup(MOD_ID) {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(ADAMANTIUM_INGOT.get());
        }
    };

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);

    public static final RegistryObject<Block> ADAMANTIUM_ORE = BLOCKS.register("adamantium_ore",
            () -> new OreBlock(Block.Properties.copy(Blocks.DIAMOND_ORE)
                    .harvestTool(ToolType.PICKAXE).harvestLevel(2)));

    public static final RegistryObject<Item> ADAMANTIUM_ORE_ITEM = ITEMS.register("adamantium_ore",
            () -> new BlockItem(ADAMANTIUM_ORE.get(), new Item.Properties().tab(TAB)));

    public static final RegistryObject<Item> ADAMANTIUM_INGOT = ITEMS.register("adamantium_ingot",
            () -> new Item(new Item.Properties().tab(TAB)));

    public static final IItemTier ADAMANTIUM_TIER = new IItemTier() {
        public int getUses() { return 2000; }
        public float getSpeed() { return 9.0F; }
        public float getAttackDamageBonus() { return 3.0F; }
        public int getLevel() { return 3; }
        public int getEnchantmentValue() { return 10; }
        public Ingredient getRepairIngredient() { return Ingredient.of(ADAMANTIUM_INGOT.get()); }
    };

    public static final IArmorMaterial ADAMANTIUM_ARMOR = new AdamantiumArmorMaterial();

    public static final RegistryObject<Item> ADAMANTIUM_SWORD = ITEMS.register("adamantium_sword",
            () -> new SwordItem(ADAMANTIUM_TIER, 4, -2.4F, new Item.Properties().tab(TAB)));
    public static final RegistryObject<Item> ADAMANTIUM_PICKAXE = ITEMS.register("adamantium_pickaxe",
            () -> new PickaxeItem(ADAMANTIUM_TIER, 1, -2.8F, new Item.Properties().tab(TAB)));
    public static final RegistryObject<Item> ADAMANTIUM_AXE = ITEMS.register("adamantium_axe",
            () -> new AxeItem(ADAMANTIUM_TIER, 5.0F, -3.0F, new Item.Properties().tab(TAB)));
    public static final RegistryObject<Item> ADAMANTIUM_SHOVEL = ITEMS.register("adamantium_shovel",
            () -> new ShovelItem(ADAMANTIUM_TIER, 1.5F, -3.0F, new Item.Properties().tab(TAB)));
    public static final RegistryObject<Item> ADAMANTIUM_HOE = ITEMS.register("adamantium_hoe",
            () -> new HoeItem(ADAMANTIUM_TIER, -3, 0.0F, new Item.Properties().tab(TAB)));

    public static final RegistryObject<Item> ADAMANTIUM_HELMET = armor("adamantium_helmet", EquipmentSlotType.HEAD);
    public static final RegistryObject<Item> ADAMANTIUM_CHESTPLATE = armor("adamantium_chestplate", EquipmentSlotType.CHEST);
    public static final RegistryObject<Item> ADAMANTIUM_LEGGINGS = armor("adamantium_leggings", EquipmentSlotType.LEGS);
    public static final RegistryObject<Item> ADAMANTIUM_BOOTS = armor("adamantium_boots", EquipmentSlotType.FEET);

    private static RegistryObject<Item> armor(String name, EquipmentSlotType slot) {
        return ITEMS.register(name, () -> new ArmorItem(ADAMANTIUM_ARMOR, slot,
                new Item.Properties().tab(TAB)));
    }

    public AdamantiumMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        com.example.adamantium.fire.FireRegistry.init();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        BigCraft.register(bus);
        Demon.register(bus);
        GuideBook.register();
        com.example.adamantium.progression.ProgressionRegistry.register(bus);
        com.example.adamantium.perfect.PerfectRegistry.register(bus);
        com.example.adamantium.golem.GolemRegistry.register(bus);
        com.example.adamantium.path.SwordPath.register();
        com.example.adamantium.path.SwordStorm.registerSounds(bus);
        com.example.adamantium.path.ArcherPath.register(bus);
        com.example.adamantium.fire.FirePath.register();
        com.example.adamantium.artifact.ArtifactEvents.register();
        com.example.adamantium.lore.Lore.register(bus);
        com.example.adamantium.smeltery.SmelteryRegistry.register(bus);
        com.example.adamantium.creature.CreatureRegistry.register(bus);
        com.example.adamantium.demonlord.DemonLordRegistry.register(bus);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(WorldGen.class);
    }

    public static class WorldGen {
        private static final ConfiguredFeature<?, ?> ADAMANTIUM_ORE_FEATURE =
                Feature.ORE.configured(new OreFeatureConfig(
                        OreFeatureConfig.FillerBlockType.NATURAL_STONE,
                        ADAMANTIUM_ORE.get().defaultBlockState(), 4))
                        .range(32).squared().count(6);

        // one extra vein in every fourth chunk
        private static final ConfiguredFeature<?, ?> EXTRA_ORE_FEATURE =
                Feature.ORE.configured(new OreFeatureConfig(
                        OreFeatureConfig.FillerBlockType.NATURAL_STONE,
                        ADAMANTIUM_ORE.get().defaultBlockState(), 4))
                        .range(32).squared().chance(2);

        @SubscribeEvent
        public static void onBiomeLoading(BiomeLoadingEvent event) {
            if (event.getCategory() != Biome.Category.NETHER &&
                event.getCategory() != Biome.Category.THEEND) {
                event.getGeneration().addFeature(GenerationStage.Decoration.UNDERGROUND_ORES,
                        ADAMANTIUM_ORE_FEATURE);
                event.getGeneration().addFeature(GenerationStage.Decoration.UNDERGROUND_ORES,
                        EXTRA_ORE_FEATURE);
            }
        }
    }
}
