package com.example.adamantium.golem;

import com.example.adamantium.AdamantiumMod;
import com.example.adamantium.artifact.ArtifactItem;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.WorldGenRegistries;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.GenerationStage;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.feature.NoFeatureConfig;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.ToolType;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class GolemRegistry {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITIES, AdamantiumMod.MOD_ID);
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, AdamantiumMod.MOD_ID);
    public static final DeferredRegister<net.minecraft.world.gen.feature.Feature<?>> FEATURES =
            DeferredRegister.create(ForgeRegistries.FEATURES, AdamantiumMod.MOD_ID);

    public static final RegistryObject<EntityType<AdamantiumGolemEntity>> GOLEM = ENTITIES.register("adamantium_golem",
            () -> EntityType.Builder.of(AdamantiumGolemEntity::new, EntityClassification.MONSTER)
                    .sized(1.9F, 3.4F).fireImmune().clientTrackingRange(10).build("adamantium:adamantium_golem"));
    public static final RegistryObject<EntityType<CaveGuardianEntity>> GUARDIAN = ENTITIES.register("cave_guardian",
            () -> EntityType.Builder.of(CaveGuardianEntity::new, EntityClassification.MONSTER)
                    .sized(1.0F, 1.5F).clientTrackingRange(8).build("adamantium:cave_guardian"));
    public static final RegistryObject<EntityType<AncientGolemEntity>> ANCIENT = ENTITIES.register("ancient_golem",
            () -> EntityType.Builder.of(AncientGolemEntity::new, EntityClassification.MONSTER)
                    .sized(2.8F, 5.2F).fireImmune().clientTrackingRange(10).build("adamantium:ancient_golem"));
    public static final RegistryObject<EntityType<SealWardenEntity>> WARDEN = ENTITIES.register("seal_warden",
            () -> EntityType.Builder.of(SealWardenEntity::new, EntityClassification.MONSTER)
                    .sized(1.15F, 1.75F).clientTrackingRange(10).build("adamantium:seal_warden"));
    public static final RegistryObject<EntityType<ForgottenSentinelEntity>> SENTINEL =
            ENTITIES.register("forgotten_sentinel",
                    () -> EntityType.Builder.of(ForgottenSentinelEntity::new, EntityClassification.MONSTER)
                            .sized(1.3F, 2.0F).clientTrackingRange(10).build("adamantium:forgotten_sentinel"));

    // order: ambient, step, hurt, death, attack
    public static final List<RegistryObject<SoundEvent>> GOLEM_SOUNDS = sounds("adamantium_golem");
    public static final List<RegistryObject<SoundEvent>> GUARDIAN_SOUNDS = sounds("cave_guardian");
    public static final List<RegistryObject<SoundEvent>> ANCIENT_SOUNDS = sounds("ancient_golem");
    public static final List<RegistryObject<SoundEvent>> WARDEN_SOUNDS = sounds("seal_warden");
    public static final List<RegistryObject<SoundEvent>> SENTINEL_SOUNDS = sounds("forgotten_sentinel");

    public static final RegistryObject<Block> BRICKS = block("adamantium_bricks", 0);
    public static final RegistryObject<Block> CRACKED = block("cracked_adamantium_bricks", 0);
    public static final RegistryObject<Block> PILLAR = block("adamantium_pillar", 0);
    public static final RegistryObject<Block> CHISELED = block("chiseled_adamantium", 7);
    public static final RegistryObject<Block> TILES = block("adamantium_tiles", 0);
    public static final RegistryObject<Block> CRYSTAL = crystal("adamantium_crystal_block", 12);
    public static final RegistryObject<SoundEvent> THROW = SOUNDS.register("entity.adamantium_golem.throw",
            () -> new SoundEvent(new ResourceLocation(AdamantiumMod.MOD_ID, "entity.adamantium_golem.throw")));
    public static final RegistryObject<Block> LAMP = block("golem_lamp", 15);
    public static final RegistryObject<Item> GOLEM_EGG = AdamantiumMod.ITEMS.register("adamantium_golem_spawn_egg",
            () -> new GolemEggItem(GOLEM, new Item.Properties().tab(AdamantiumMod.TAB)));
    public static final RegistryObject<Item> GUARDIAN_EGG = AdamantiumMod.ITEMS.register("cave_guardian_spawn_egg",
            () -> new GolemEggItem(GUARDIAN, new Item.Properties().tab(AdamantiumMod.TAB)));
    public static final RegistryObject<Item> ANCIENT_EGG = AdamantiumMod.ITEMS.register("ancient_golem_spawn_egg",
            () -> new GolemEggItem(ANCIENT, new Item.Properties().tab(AdamantiumMod.TAB)));
    public static final RegistryObject<Item> WARDEN_EGG = AdamantiumMod.ITEMS.register("seal_warden_spawn_egg",
            () -> new GolemEggItem(WARDEN, new Item.Properties().tab(AdamantiumMod.TAB)));
    public static final RegistryObject<Item> SENTINEL_EGG = AdamantiumMod.ITEMS.register("forgotten_sentinel_spawn_egg",
            () -> new GolemEggItem(SENTINEL, new Item.Properties().tab(AdamantiumMod.TAB)));
    /** The crystal heart of the Ancient Golem: +1 blue heart while placed in an artifact slot. */
    public static final RegistryObject<Item> ANCIENT_CORE = AdamantiumMod.ITEMS.register("ancient_core",
            () -> new ArtifactItem(new Item.Properties().tab(AdamantiumMod.TAB).stacksTo(1)
                    .rarity(net.minecraft.item.Rarity.RARE).fireResistant(),
                    "artifact.adamantium.ancient_core.tooltip"));
    public static final RegistryObject<GolemDungeonFeature> DUNGEON =
            FEATURES.register("golem_dungeon", GolemDungeonFeature::new);
    public static final RegistryObject<AncientDungeonFeature> ANCIENT_DUNGEON =
            FEATURES.register("ancient_dungeon", AncientDungeonFeature::new);

    private static ConfiguredFeature<?, ?> configuredDungeon;
    private static ConfiguredFeature<?, ?> configuredAncientDungeon;

    private static RegistryObject<Block> block(String name, int light) {
        RegistryObject<Block> block = AdamantiumMod.BLOCKS.register(name, () -> new Block(
                AbstractBlock.Properties.of(Material.STONE).strength(3.0F, 8.0F).sound(SoundType.STONE)
                        .lightLevel(state -> light).harvestTool(ToolType.PICKAXE).harvestLevel(1)));
        AdamantiumMod.ITEMS.register(name,
                () -> new BlockItem(block.get(), new Item.Properties().tab(AdamantiumMod.TAB)));
        return block;
    }

    /** Crystal clusters are decorative: no collision and see-through so their model is never culled. */
    private static RegistryObject<Block> crystal(String name, int light) {
        RegistryObject<Block> block = AdamantiumMod.BLOCKS.register(name, () -> new CrystalClusterBlock(
                AbstractBlock.Properties.of(Material.STONE).strength(1.5F, 6.0F).sound(SoundType.GLASS)
                        .noCollission().noOcclusion()
                        .lightLevel(state -> light).harvestTool(ToolType.PICKAXE).harvestLevel(1)));
        AdamantiumMod.ITEMS.register(name,
                () -> new BlockItem(block.get(), new Item.Properties().tab(AdamantiumMod.TAB)));
        return block;
    }

    private static List<RegistryObject<SoundEvent>> sounds(String mob) {
        List<RegistryObject<SoundEvent>> list = new ArrayList<>();
        for (String kind : new String[] {"ambient", "step", "hurt", "death", "attack"}) {
            String id = "entity." + mob + "." + kind;
            list.add(SOUNDS.register(id, () -> new SoundEvent(new ResourceLocation(AdamantiumMod.MOD_ID, id))));
        }
        return list;
    }

    public static void register(IEventBus bus) {
        ENTITIES.register(bus);
        SOUNDS.register(bus);
        FEATURES.register(bus);
        bus.addListener(GolemRegistry::attributes);
        bus.addListener(GolemRegistry::setup);
        MinecraftForge.EVENT_BUS.addListener(GolemRegistry::biomes);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(GOLEM.get(), AdamantiumGolemEntity.createAttributes().build());
        event.put(GUARDIAN.get(), CaveGuardianEntity.createAttributes().build());
        event.put(ANCIENT.get(), AncientGolemEntity.createAttributes().build());
        event.put(WARDEN.get(), SealWardenEntity.createAttributes().build());
        event.put(SENTINEL.get(), ForgottenSentinelEntity.createAttributes().build());
    }

    private static void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            configuredDungeon = Registry.register(WorldGenRegistries.CONFIGURED_FEATURE,
                    new ResourceLocation(AdamantiumMod.MOD_ID, "golem_dungeon"),
                    DUNGEON.get().configured(NoFeatureConfig.INSTANCE));
            configuredAncientDungeon = Registry.register(WorldGenRegistries.CONFIGURED_FEATURE,
                    new ResourceLocation(AdamantiumMod.MOD_ID, "ancient_dungeon"),
                    ANCIENT_DUNGEON.get().configured(NoFeatureConfig.INSTANCE));
        });
    }

    private static void biomes(BiomeLoadingEvent event) {
        Biome.Category category = event.getCategory();
        if (category != Biome.Category.NETHER && category != Biome.Category.THEEND
                && category != Biome.Category.OCEAN && configuredDungeon != null) {
            event.getGeneration().addFeature(GenerationStage.Decoration.UNDERGROUND_STRUCTURES, configuredDungeon);
            if (configuredAncientDungeon != null) {
                event.getGeneration().addFeature(GenerationStage.Decoration.UNDERGROUND_STRUCTURES,
                        configuredAncientDungeon);
            }
        }
    }
}
