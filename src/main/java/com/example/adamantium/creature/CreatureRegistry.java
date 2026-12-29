package com.example.adamantium.creature;

import com.example.adamantium.AdamantiumMod;
import com.example.adamantium.artifact.ArtifactItem;
import com.example.adamantium.golem.GolemEggItem;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.WorldGenRegistries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.gen.GenerationStage;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.NoFeatureConfig;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class CreatureRegistry {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITIES, AdamantiumMod.MOD_ID);
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, AdamantiumMod.MOD_ID);
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(ForgeRegistries.FEATURES, AdamantiumMod.MOD_ID);

    public static final RegistryObject<EntityType<BeetleEntity>> BEETLE = ENTITIES.register("armored_beetle",
            () -> EntityType.Builder.of(BeetleEntity::new, EntityClassification.MONSTER)
                    .sized(1.1F, 0.85F).clientTrackingRange(8).build("adamantium:armored_beetle"));
    public static final RegistryObject<EntityType<SpiderEaterEntity>> EATER = ENTITIES.register("spider_eater",
            () -> EntityType.Builder.of(SpiderEaterEntity::new, EntityClassification.MONSTER)
                    .sized(1.5F, 1.0F).clientTrackingRange(10).build("adamantium:spider_eater"));
    public static final RegistryObject<EntityType<FallenChampionEntity>> CHAMPION = ENTITIES.register("fallen_champion",
            () -> EntityType.Builder.of(FallenChampionEntity::new, EntityClassification.MONSTER)
                    .sized(0.6F, 1.99F).clientTrackingRange(10).build("adamantium:fallen_champion"));

    // order: ambient, step, hurt, death
    public static final List<RegistryObject<SoundEvent>> BEETLE_SOUNDS = sounds("armored_beetle");
    public static final List<RegistryObject<SoundEvent>> EATER_SOUNDS = sounds("spider_eater");
    public static final List<RegistryObject<SoundEvent>> CHAMPION_SOUNDS = sounds("fallen_champion");

    public static final RegistryObject<Item> CARAPACE = AdamantiumMod.ITEMS.register("armored_carapace",
            () -> new Item(new Item.Properties().tab(AdamantiumMod.TAB)));
    public static final RegistryObject<Item> BEETLE_EGG = AdamantiumMod.ITEMS.register("armored_beetle_spawn_egg",
            () -> new GolemEggItem(BEETLE, new Item.Properties().tab(AdamantiumMod.TAB)));
    public static final RegistryObject<Item> EATER_EGG = AdamantiumMod.ITEMS.register("spider_eater_spawn_egg",
            () -> new GolemEggItem(EATER, new Item.Properties().tab(AdamantiumMod.TAB)));
    public static final RegistryObject<Item> CHAMPION_EGG = AdamantiumMod.ITEMS.register("fallen_champion_spawn_egg",
            () -> new GolemEggItem(CHAMPION, new Item.Properties().tab(AdamantiumMod.TAB)));
    /**
     * The champion's oathbreaker blade: the reward of the duel. Lighter than adamantium, but it strikes
     * well above its weight and is repaired with plain iron.
     */
    private static final net.minecraft.item.IItemTier OATHBREAKER_TIER = new net.minecraft.item.IItemTier() {
        @Override public int getUses() { return 4000; }
        @Override public float getSpeed() { return 12.0F; }
        @Override public float getAttackDamageBonus() { return 3.0F; }
        @Override public int getLevel() { return 3; }
        @Override public int getEnchantmentValue() { return 16; }
        @Override public net.minecraft.item.crafting.Ingredient getRepairIngredient() {
            return net.minecraft.item.crafting.Ingredient.of(net.minecraft.item.Items.IRON_INGOT);
        }
    };
    public static final RegistryObject<Item> OATHBREAKER = AdamantiumMod.ITEMS.register("oathbreaker",
            () -> new net.minecraft.item.SwordItem(OATHBREAKER_TIER, 8, -2.4F,
                    new Item.Properties().tab(AdamantiumMod.TAB).fireResistant()));
    /** Artifact of the Fallen Champion: +10% attack speed while placed in an artifact slot. */
    public static final RegistryObject<Item> CHAMPION_SWORD = AdamantiumMod.ITEMS.register("champion_sword",
            () -> new ArtifactItem(new Item.Properties().tab(AdamantiumMod.TAB).stacksTo(1)
                    .rarity(net.minecraft.item.Rarity.EPIC).fireResistant(),
                    "artifact.adamantium.champion_sword.tooltip"));
    public static final RegistryObject<RuinsFeature> RUINS = FEATURES.register("ancient_ruins", RuinsFeature::new);

    private static ConfiguredFeature<?, ?> configuredRuins;

    private static List<RegistryObject<SoundEvent>> sounds(String mob) {
        List<RegistryObject<SoundEvent>> list = new ArrayList<>();
        for (String kind : new String[] {"ambient", "step", "hurt", "death"}) {
            String id = "entity." + mob + "." + kind;
            list.add(SOUNDS.register(id, () -> new SoundEvent(new ResourceLocation(AdamantiumMod.MOD_ID, id))));
        }
        return list;
    }

    public static void register(IEventBus bus) {
        ENTITIES.register(bus);
        SOUNDS.register(bus);
        FEATURES.register(bus);
        bus.addListener(CreatureRegistry::attributes);
        bus.addListener(CreatureRegistry::setup);
        MinecraftForge.EVENT_BUS.addListener(CreatureRegistry::biomes);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(BEETLE.get(), BeetleEntity.createAttributes().build());
        event.put(EATER.get(), SpiderEaterEntity.createAttributes().build());
        event.put(CHAMPION.get(), FallenChampionEntity.createAttributes().build());
    }

    private static void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            EntitySpawnPlacementRegistry.register(BEETLE.get(), EntitySpawnPlacementRegistry.PlacementType.ON_GROUND,
                    Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, CreatureRegistry::canSpawnBeetle);
            EntitySpawnPlacementRegistry.register(EATER.get(), EntitySpawnPlacementRegistry.PlacementType.ON_GROUND,
                    Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, CreatureRegistry::canSpawnEater);
            configuredRuins = Registry.register(WorldGenRegistries.CONFIGURED_FEATURE,
                    new ResourceLocation(AdamantiumMod.MOD_ID, "ancient_ruins"),
                    RUINS.get().configured(NoFeatureConfig.INSTANCE));
        });
    }

    private static boolean inCave(EntityType<? extends MobEntity> type, IServerWorld world, SpawnReason reason,
                                  BlockPos pos, Random random) {
        return world.getDifficulty() != Difficulty.PEACEFUL && pos.getY() < 50 && !world.canSeeSky(pos)
                && MonsterEntity.isDarkEnoughToSpawn(world, pos, random)
                && MobEntity.checkMobSpawnRules(type, world, reason, pos, random);
    }

    /** Beetles like ore: near a deposit they appear much more often. */
    private static boolean canSpawnBeetle(EntityType<BeetleEntity> type, IServerWorld world, SpawnReason reason,
                                          BlockPos pos, Random random) {
        if (!inCave(type, world, reason, pos, random)) return false;
        for (int i = 0; i < 80; i++) {
            BlockPos near = pos.offset(random.nextInt(11) - 5, random.nextInt(7) - 3, random.nextInt(11) - 5);
            if (world.getBlockState(near).is(Tags.Blocks.ORES)) return true;
        }
        return random.nextInt(5) == 0;
    }

    private static boolean canSpawnEater(EntityType<SpiderEaterEntity> type, IServerWorld world, SpawnReason reason,
                                         BlockPos pos, Random random) {
        return inCave(type, world, reason, pos, random);
    }

    private static void biomes(BiomeLoadingEvent event) {
        Biome.Category category = event.getCategory();
        if (category == Biome.Category.NETHER || category == Biome.Category.THEEND
                || category == Biome.Category.MUSHROOM) {
            return;
        }
        event.getSpawns().addSpawn(EntityClassification.MONSTER, new MobSpawnInfo.Spawners(BEETLE.get(), 40, 1, 3));
        event.getSpawns().addSpawn(EntityClassification.MONSTER, new MobSpawnInfo.Spawners(EATER.get(), 3, 1, 1));
        if (category != Biome.Category.OCEAN && category != Biome.Category.RIVER && configuredRuins != null) {
            event.getGeneration().addFeature(GenerationStage.Decoration.SURFACE_STRUCTURES, configuredRuins);
        }
    }
}
