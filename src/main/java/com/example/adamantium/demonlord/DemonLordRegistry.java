package com.example.adamantium.demonlord;

import com.example.adamantium.AdamantiumMod;
import com.example.adamantium.golem.GolemEggItem;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.WorldGenRegistries;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.GenerationStage;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.NoFeatureConfig;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class DemonLordRegistry {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITIES, AdamantiumMod.MOD_ID);
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, AdamantiumMod.MOD_ID);
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(ForgeRegistries.FEATURES, AdamantiumMod.MOD_ID);

    public static final RegistryObject<EntityType<DemonLordEntity>> LORD = ENTITIES.register("demon_lord",
            () -> EntityType.Builder.of(DemonLordEntity::new, EntityClassification.MONSTER)
                    .sized(0.9F, 2.4F).fireImmune().clientTrackingRange(10).build("adamantium:demon_lord"));
    public static final RegistryObject<EntityType<DarkBatEntity>> BAT = ENTITIES.register("dark_bat",
            () -> EntityType.Builder.of(DarkBatEntity::new, EntityClassification.MONSTER)
                    .sized(0.9F, 0.9F).fireImmune().clientTrackingRange(8).build("adamantium:dark_bat"));

    // order: ambient, emerge, hurt, death, attack
    public static final List<RegistryObject<SoundEvent>> LORD_SOUNDS =
            sounds("demon_lord", new String[] {"ambient", "emerge", "hurt", "death", "attack"});
    // order: ambient, hurt, death
    public static final List<RegistryObject<SoundEvent>> BAT_SOUNDS =
            sounds("dark_bat", new String[] {"ambient", "hurt", "death"});

    public static final RegistryObject<Item> LORD_EGG = AdamantiumMod.ITEMS.register("demon_lord_spawn_egg",
            () -> new GolemEggItem(LORD, new Item.Properties().tab(AdamantiumMod.TAB)));
    public static final RegistryObject<Item> BAT_EGG = AdamantiumMod.ITEMS.register("dark_bat_spawn_egg",
            () -> new GolemEggItem(BAT, new Item.Properties().tab(AdamantiumMod.TAB)));

    public static final RegistryObject<DemonLordDungeonFeature> ARENA =
            FEATURES.register("demon_lord_arena", DemonLordDungeonFeature::new);

    private static ConfiguredFeature<?, ?> configuredArena;

    private static List<RegistryObject<SoundEvent>> sounds(String mob, String[] kinds) {
        List<RegistryObject<SoundEvent>> list = new ArrayList<>();
        for (String kind : kinds) {
            String id = "entity." + mob + "." + kind;
            list.add(SOUNDS.register(id, () -> new SoundEvent(new ResourceLocation(AdamantiumMod.MOD_ID, id))));
        }
        return list;
    }

    public static void register(IEventBus bus) {
        ENTITIES.register(bus);
        SOUNDS.register(bus);
        FEATURES.register(bus);
        bus.addListener(DemonLordRegistry::attributes);
        bus.addListener(DemonLordRegistry::setup);
        MinecraftForge.EVENT_BUS.addListener(DemonLordRegistry::biomes);
        MinecraftForge.EVENT_BUS.addListener(DemonLordRegistry::commands);
    }

    private static void commands(RegisterCommandsEvent event) {
        DemonArenaCommand.register(event.getDispatcher());
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(LORD.get(), DemonLordEntity.createAttributes().build());
        event.put(BAT.get(), DarkBatEntity.createAttributes().build());
    }

    private static void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> configuredArena = Registry.register(WorldGenRegistries.CONFIGURED_FEATURE,
                new ResourceLocation(AdamantiumMod.MOD_ID, "demon_lord_arena"),
                ARENA.get().configured(NoFeatureConfig.INSTANCE)));
    }

    /** The arena is the rarest structure of the mod: rarer than the golem dungeon and the ruins. */
    private static void biomes(BiomeLoadingEvent event) {
        Biome.Category category = event.getCategory();
        if (category == Biome.Category.NETHER || category == Biome.Category.THEEND
                || category == Biome.Category.MUSHROOM || category == Biome.Category.OCEAN
                || category == Biome.Category.RIVER || configuredArena == null) {
            return;
        }
        event.getGeneration().addFeature(GenerationStage.Decoration.SURFACE_STRUCTURES, configuredArena);
    }
}
