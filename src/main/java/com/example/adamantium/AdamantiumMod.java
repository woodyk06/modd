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
import net.minecraftforge.common.ForgeSpawnEggItem;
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

    public static final RegistryObject<Block> DARK_ORE = BLOCKS.register("dark_ore",
            () -> new OreBlock(Block.Properties.copy(Blocks.DIAMOND_ORE)
                    .harvestTool(ToolType.PICKAXE).harvestLevel(2)));

    public static final RegistryObject<Item> DARK_ORE_ITEM = ITEMS.register("dark_ore",
            () -> new BlockItem(DARK_ORE.get(), new Item.Properties().tab(TAB)));

    public static final RegistryObject<Block> INFECTED_STONE = BLOCKS.register("infected_stone",
            () -> new InfectedBlock(Block.Properties.copy(Blocks.STONE).randomTicks()
                    .lightLevel(state -> InfectedBlock.lightFor(state.getValue(InfectedBlock.STAGE)))
                    .harvestTool(ToolType.PICKAXE).harvestLevel(1), InfectedBlock.Kind.STONE));
    public static final RegistryObject<Block> INFECTED_DIRT = BLOCKS.register("infected_dirt",
            () -> new InfectedBlock(Block.Properties.copy(Blocks.DIRT).randomTicks()
                    .lightLevel(state -> InfectedBlock.lightFor(state.getValue(InfectedBlock.STAGE)))
                    .harvestTool(ToolType.SHOVEL).harvestLevel(0), InfectedBlock.Kind.DIRT));
    public static final RegistryObject<Block> INFECTED_ORE = BLOCKS.register("infected_ore",
            () -> new InfectedBlock(Block.Properties.copy(Blocks.DIAMOND_ORE).randomTicks()
                    .lightLevel(state -> InfectedBlock.lightFor(state.getValue(InfectedBlock.STAGE)))
                    .harvestTool(ToolType.PICKAXE).harvestLevel(2), InfectedBlock.Kind.ORE));
    public static final RegistryObject<Block> INFECTED_COBBLESTONE = BLOCKS.register("infected_cobblestone",
            () -> new InfectedBlock(Block.Properties.copy(Blocks.COBBLESTONE).randomTicks()
                    .lightLevel(state -> InfectedBlock.lightFor(state.getValue(InfectedBlock.STAGE)))
                    .harvestTool(ToolType.PICKAXE).harvestLevel(1), InfectedBlock.Kind.COBBLESTONE));
    public static final RegistryObject<Block> INFECTED_PORTAL = BLOCKS.register("infected_portal",
            () -> new InfectedPortalBlock(Block.Properties.copy(Blocks.NETHER_PORTAL)));
    public static final RegistryObject<Block> INFECTION_CORE = BLOCKS.register("infection_core",
            () -> new InfectionCoreBlock(Block.Properties.copy(Blocks.DIAMOND_BLOCK).strength(3.0F, 6.0F)
                    .randomTicks().lightLevel(state -> 12).harvestTool(ToolType.PICKAXE).harvestLevel(2)));
    public static final RegistryObject<Item> INFECTION_CORE_ITEM = ITEMS.register("infection_core",
            () -> new BlockItem(INFECTION_CORE.get(), new Item.Properties().tab(TAB)));
    public static final RegistryObject<Block> ENERGY_GROWTH = BLOCKS.register("energy_growth",
            () -> new Block(Block.Properties.copy(Blocks.GLASS)
                    .strength(0.6F).lightLevel(state -> 8).noOcclusion()));
    public static final RegistryObject<Block> INFECTED_GRASS = BLOCKS.register("infected_grass",
            () -> new InfectedGrassBlock(Block.Properties.copy(Blocks.GRASS)
                    .lightLevel(state -> 2)));
    public static final RegistryObject<Block> INFECTED_SAPLING = BLOCKS.register("infected_sapling",
            () -> new InfectedSaplingBlock(Block.Properties.copy(Blocks.OAK_SAPLING)
                    .lightLevel(state -> 2)));
    public static final RegistryObject<Block> INFECTED_VINES = BLOCKS.register("infected_vines",
            () -> new InfectedVinesBlock(Block.Properties.copy(Blocks.VINE)
                    .lightLevel(state -> 3)));
    public static final RegistryObject<Block> DARK_DOOR = BLOCKS.register("dark_door",
            () -> new net.minecraft.block.DoorBlock(Block.Properties.copy(Blocks.DARK_OAK_DOOR)
                    .strength(3.0F, 6.0F)));

    public static final RegistryObject<Item> INFECTED_STONE_ITEM = ITEMS.register("infected_stone",
            () -> new BlockItem(INFECTED_STONE.get(), new Item.Properties().tab(TAB)));
    public static final RegistryObject<Item> INFECTED_DIRT_ITEM = ITEMS.register("infected_dirt",
            () -> new BlockItem(INFECTED_DIRT.get(), new Item.Properties().tab(TAB)));
    public static final RegistryObject<Item> INFECTED_ORE_ITEM = ITEMS.register("infected_ore",
            () -> new BlockItem(INFECTED_ORE.get(), new Item.Properties().tab(TAB)));
    public static final RegistryObject<Item> INFECTED_COBBLESTONE_ITEM = ITEMS.register("infected_cobblestone",
            () -> new BlockItem(INFECTED_COBBLESTONE.get(), new Item.Properties().tab(TAB)));
    public static final RegistryObject<Item> ENERGY_GROWTH_ITEM = ITEMS.register("energy_growth",
            () -> new BlockItem(ENERGY_GROWTH.get(), new Item.Properties().tab(TAB)));
    public static final RegistryObject<Item> INFECTED_GRASS_ITEM = ITEMS.register("infected_grass",
            () -> new BlockItem(INFECTED_GRASS.get(), new Item.Properties().tab(TAB)));
    public static final RegistryObject<Item> INFECTED_SAPLING_ITEM = ITEMS.register("infected_sapling",
            () -> new BlockItem(INFECTED_SAPLING.get(), new Item.Properties().tab(TAB)));
    public static final RegistryObject<Item> INFECTED_VINES_ITEM = ITEMS.register("infected_vines",
            () -> new BlockItem(INFECTED_VINES.get(), new Item.Properties().tab(TAB)));
    public static final RegistryObject<Item> DARK_DOOR_ITEM = ITEMS.register("dark_door",
            () -> new BlockItem(DARK_DOOR.get(), new Item.Properties().tab(TAB)));

    public static final RegistryObject<Item> DARK_ADAMANTIUM_SHARD = ITEMS.register("dark_adamantium_shard",
            () -> new Item(new Item.Properties().tab(TAB)));
    public static final RegistryObject<Item> DARK_INGOT = ITEMS.register("dark_ingot",
            () -> new Item(new Item.Properties().tab(TAB)));
    public static final RegistryObject<Item> INFECTED_DUST = ITEMS.register("infected_dust",
            () -> new Item(new Item.Properties().tab(TAB)));

    // spawn eggs for infected mobs
    public static final RegistryObject<Item> INFECTED_ZOMBIE_SPAWN_EGG = ITEMS.register("infected_zombie_spawn_egg",
            () -> new ForgeSpawnEggItem(() -> com.example.adamantium.infection.InfectionRegistry.INFECTED_ZOMBIE.get(),
                    0x2A1638, 0x4C8A3A, new Item.Properties().tab(TAB)));
    public static final RegistryObject<Item> INFECTED_SKELETON_SPAWN_EGG = ITEMS.register("infected_skeleton_spawn_egg",
            () -> new ForgeSpawnEggItem(() -> com.example.adamantium.infection.InfectionRegistry.INFECTED_SKELETON.get(),
                    0x2A1638, 0xB9B39F, new Item.Properties().tab(TAB)));
    public static final RegistryObject<Item> INFECTED_CREEPER_SPAWN_EGG = ITEMS.register("infected_creeper_spawn_egg",
            () -> new ForgeSpawnEggItem(() -> com.example.adamantium.infection.InfectionRegistry.INFECTED_CREEPER.get(),
                    0x2A1638, 0x4FA34F, new Item.Properties().tab(TAB)));
    public static final RegistryObject<Item> INFECTED_SPIDER_SPAWN_EGG = ITEMS.register("infected_spider_spawn_egg",
            () -> new ForgeSpawnEggItem(() -> com.example.adamantium.infection.InfectionRegistry.INFECTED_SPIDER.get(),
                    0x2A1638, 0x5A2E6B, new Item.Properties().tab(TAB)));
    public static final RegistryObject<Item> INFECTED_HUSK_SPAWN_EGG = ITEMS.register("infected_husk_spawn_egg",
            () -> new ForgeSpawnEggItem(() -> com.example.adamantium.infection.InfectionRegistry.INFECTED_HUSK.get(),
                    0x2A1638, 0x8C7B52, new Item.Properties().tab(TAB)));
    public static final RegistryObject<Item> INFECTED_DROWNED_SPAWN_EGG = ITEMS.register("infected_drowned_spawn_egg",
            () -> new ForgeSpawnEggItem(() -> com.example.adamantium.infection.InfectionRegistry.INFECTED_DROWNED.get(),
                    0x2A1638, 0x2E7F82, new Item.Properties().tab(TAB)));
    public static final RegistryObject<Item> INFECTED_STRAY_SPAWN_EGG = ITEMS.register("infected_stray_spawn_egg",
            () -> new ForgeSpawnEggItem(() -> com.example.adamantium.infection.InfectionRegistry.INFECTED_STRAY.get(),
                    0x2A1638, 0x7FA6B8, new Item.Properties().tab(TAB)));
    public static final RegistryObject<Item> INFECTED_WITHER_SKELETON_SPAWN_EGG = ITEMS.register("infected_wither_skeleton_spawn_egg",
            () -> new ForgeSpawnEggItem(() -> com.example.adamantium.infection.InfectionRegistry.INFECTED_WITHER_SKELETON.get(),
                    0x2A1638, 0x7A3F9A, new Item.Properties().tab(TAB)));
    public static final RegistryObject<Item> INFECTED_PILLAGER_SPAWN_EGG = ITEMS.register("infected_pillager_spawn_egg",
            () -> new ForgeSpawnEggItem(() -> com.example.adamantium.infection.InfectionRegistry.INFECTED_PILLAGER.get(),
                    0x2A1638, 0x5E6E8C, new Item.Properties().tab(TAB)));
    public static final RegistryObject<Item> INFECTED_VINDICATOR_SPAWN_EGG = ITEMS.register("infected_vindicator_spawn_egg",
            () -> new ForgeSpawnEggItem(() -> com.example.adamantium.infection.InfectionRegistry.INFECTED_VINDICATOR.get(),
                    0x2A1638, 0x6E7F9E, new Item.Properties().tab(TAB)));
    public static final RegistryObject<Item> INFECTED_EVOKER_SPAWN_EGG = ITEMS.register("infected_evoker_spawn_egg",
            () -> new ForgeSpawnEggItem(() -> com.example.adamantium.infection.InfectionRegistry.INFECTED_EVOKER.get(),
                    0x2A1638, 0x8A5AA8, new Item.Properties().tab(TAB)));
    public static final RegistryObject<Item> INFECTED_WITCH_SPAWN_EGG = ITEMS.register("infected_witch_spawn_egg",
            () -> new ForgeSpawnEggItem(() -> com.example.adamantium.infection.InfectionRegistry.INFECTED_WITCH.get(),
                    0x2A1638, 0x6B3F8A, new Item.Properties().tab(TAB)));
    public static final RegistryObject<Item> INFECTED_RAVAGER_SPAWN_EGG = ITEMS.register("infected_ravager_spawn_egg",
            () -> new ForgeSpawnEggItem(() -> com.example.adamantium.infection.InfectionRegistry.INFECTED_RAVAGER.get(),
                    0x2A1638, 0x8C4F4F, new Item.Properties().tab(TAB)));
    public static final RegistryObject<Item> INFECTED_SLIME_SPAWN_EGG = ITEMS.register("infected_slime_spawn_egg",
            () -> new ForgeSpawnEggItem(() -> com.example.adamantium.infection.InfectionRegistry.INFECTED_SLIME.get(),
                    0x2A1638, 0x5FBF3F, new Item.Properties().tab(TAB)));
    public static final RegistryObject<Item> INFECTED_ENDERMAN_SPAWN_EGG = ITEMS.register("infected_enderman_spawn_egg",
            () -> new ForgeSpawnEggItem(() -> com.example.adamantium.infection.InfectionRegistry.INFECTED_ENDERMAN.get(),
                    0x2A1638, 0x8A4FD0, new Item.Properties().tab(TAB)));
    public static final RegistryObject<Item> INFECTED_COW_SPAWN_EGG = ITEMS.register("infected_cow_spawn_egg",
            () -> new ForgeSpawnEggItem(() -> com.example.adamantium.infection.InfectionRegistry.INFECTED_COW.get(),
                    0x2A1638, 0x7B5A4A, new Item.Properties().tab(TAB)));
    public static final RegistryObject<Item> INFECTED_PIG_SPAWN_EGG = ITEMS.register("infected_pig_spawn_egg",
            () -> new ForgeSpawnEggItem(() -> com.example.adamantium.infection.InfectionRegistry.INFECTED_PIG.get(),
                    0x2A1638, 0x9A6A7A, new Item.Properties().tab(TAB)));
    public static final RegistryObject<Item> INFECTED_SHEEP_SPAWN_EGG = ITEMS.register("infected_sheep_spawn_egg",
            () -> new ForgeSpawnEggItem(() -> com.example.adamantium.infection.InfectionRegistry.INFECTED_SHEEP.get(),
                    0x2A1638, 0xA89A8A, new Item.Properties().tab(TAB)));
    public static final RegistryObject<Item> INFECTED_CHICKEN_SPAWN_EGG = ITEMS.register("infected_chicken_spawn_egg",
            () -> new ForgeSpawnEggItem(() -> com.example.adamantium.infection.InfectionRegistry.INFECTED_CHICKEN.get(),
                    0x2A1638, 0xB8A65A, new Item.Properties().tab(TAB)));

    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(ForgeRegistries.FEATURES, MOD_ID);
    public static final RegistryObject<Feature<net.minecraft.world.gen.feature.NoFeatureConfig>> INFECTED_SURFACE =
            FEATURES.register("infected_surface", () -> new InfectedPatchFeature(true));
    public static final RegistryObject<Feature<net.minecraft.world.gen.feature.NoFeatureConfig>> INFECTED_UNDERGROUND =
            FEATURES.register("infected_underground", () -> new InfectedPatchFeature(false));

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
        FEATURES.register(bus);
        BigCraft.register(bus);
        Demon.register(bus);
        GuideBook.register();
        com.example.adamantium.progression.ProgressionRegistry.register(bus);
        com.example.adamantium.perfect.PerfectRegistry.register(bus);
        com.example.adamantium.dark.DarkRegistry.register(bus);
        com.example.adamantium.golem.GolemRegistry.register(bus);
        com.example.adamantium.path.SwordPath.register();
        com.example.adamantium.path.SwordStorm.registerSounds(bus);
        com.example.adamantium.path.ArcherPath.register(bus);
        com.example.adamantium.fire.FirePath.register();
        com.example.adamantium.artifact.ArtifactEvents.register();
        com.example.adamantium.bestiary.Bestiary.register();
        com.example.adamantium.lore.Lore.register(bus);
        com.example.adamantium.smeltery.SmelteryRegistry.register(bus);
        com.example.adamantium.creature.CreatureRegistry.register(bus);
        com.example.adamantium.demonlord.DemonLordRegistry.register(bus);
        com.example.adamantium.dragon.InfectedDragonRegistry.register(bus);
        com.example.adamantium.dragon.FireDragonRegistry.register(bus);
        com.example.adamantium.dragon.IceDragonRegistry.register(bus);
        com.example.adamantium.dragon.LegendaryDragonRegistry.register(bus);
        com.example.adamantium.dragon.PoisonDragonRegistry.register(bus);
        com.example.adamantium.dragon.DragonIncubatorRegistry.register(bus);
        com.example.adamantium.dragon.DragonPedigree.register();
        com.example.adamantium.infection.InfectionRegistry.register(bus);
        InfectedWoodRegistry.register(bus);
        InfectedWaterFluid.register(bus);
        InfectedDimension.register(bus);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(WorldGen.class);
    }

    public static class WorldGen {
        public static final ConfiguredFeature<?, ?> ADAMANTIUM_ORE_FEATURE =
                Feature.ORE.configured(new OreFeatureConfig(
                        OreFeatureConfig.FillerBlockType.NATURAL_STONE,
                        ADAMANTIUM_ORE.get().defaultBlockState(), 4))
                        .range(32).squared().count(6);

        // one extra vein in every fourth chunk
        public static final ConfiguredFeature<?, ?> EXTRA_ORE_FEATURE =
                Feature.ORE.configured(new OreFeatureConfig(
                        OreFeatureConfig.FillerBlockType.NATURAL_STONE,
                        ADAMANTIUM_ORE.get().defaultBlockState(), 4))
                        .range(32).squared().chance(2);

        // by far the rarest ore: one tiny vein in every eighth chunk, deep down
        public static final ConfiguredFeature<?, ?> DARK_ORE_FEATURE =
                Feature.ORE.configured(new OreFeatureConfig(
                        OreFeatureConfig.FillerBlockType.NATURAL_STONE,
                        DARK_ORE.get().defaultBlockState(), 2))
                        .range(16).squared().chance(8);

        public static final ConfiguredFeature<?, ?> INFECTED_SURFACE_FEATURE =
                INFECTED_SURFACE.get().configured(net.minecraft.world.gen.feature.NoFeatureConfig.INSTANCE);
        public static final ConfiguredFeature<?, ?> INFECTED_UNDERGROUND_FEATURE =
                INFECTED_UNDERGROUND.get().configured(net.minecraft.world.gen.feature.NoFeatureConfig.INSTANCE);

        @SubscribeEvent
        public static void onBiomeLoading(BiomeLoadingEvent event) {
            if (event.getCategory() != Biome.Category.NETHER &&
                event.getCategory() != Biome.Category.THEEND) {
                event.getGeneration().addFeature(GenerationStage.Decoration.UNDERGROUND_ORES,
                        ADAMANTIUM_ORE_FEATURE);
                event.getGeneration().addFeature(GenerationStage.Decoration.UNDERGROUND_ORES,
                        EXTRA_ORE_FEATURE);
                event.getGeneration().addFeature(GenerationStage.Decoration.UNDERGROUND_ORES,
                        DARK_ORE_FEATURE);
                event.getGeneration().addFeature(GenerationStage.Decoration.UNDERGROUND_ORES,
                        INFECTED_SURFACE_FEATURE);
                event.getGeneration().addFeature(GenerationStage.Decoration.UNDERGROUND_ORES,
                        INFECTED_UNDERGROUND_FEATURE);
            }
        }
    }
}
