package com.example.adamantium;

import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.gen.Heightmap;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class Demon {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITIES, AdamantiumMod.MOD_ID);

    public static final RegistryObject<EntityType<DemonEntity>> TYPE = ENTITIES.register("dark_demon",
            () -> EntityType.Builder.of(DemonEntity::new, EntityClassification.MONSTER)
                    .sized(0.6F, 2.25F).clientTrackingRange(8).build("adamantium:dark_demon"));
    public static final RegistryObject<Item> EGG = AdamantiumMod.ITEMS.register("dark_demon_spawn_egg",
            () -> new DemonEggItem(new Item.Properties().tab(AdamantiumMod.TAB)));
    public static final RegistryObject<Item> FACELESS_STONE = AdamantiumMod.ITEMS.register("faceless_stone",
            () -> new Item(new Item.Properties().tab(AdamantiumMod.TAB)));

    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, AdamantiumMod.MOD_ID);
    public static final RegistryObject<SoundEvent> AMBIENT = sound("ambient");
    public static final RegistryObject<SoundEvent> EMERGE = sound("emerge");
    public static final RegistryObject<SoundEvent> HURT = sound("hurt");
    public static final RegistryObject<SoundEvent> DEATH = sound("death");

    private static RegistryObject<SoundEvent> sound(String name) {
        String id = "entity.dark_demon." + name;
        return SOUNDS.register(id, () -> new SoundEvent(new ResourceLocation(AdamantiumMod.MOD_ID, id)));
    }

    public static void register(IEventBus bus) {
        SOUNDS.register(bus);
        ENTITIES.register(bus);
        bus.addListener(Demon::attributes);
        bus.addListener(Demon::setup);
        MinecraftForge.EVENT_BUS.addListener(Demon::spawns);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(TYPE.get(), DemonEntity.createAttributes().build());
    }

    private static void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> EntitySpawnPlacementRegistry.register(TYPE.get(),
                EntitySpawnPlacementRegistry.PlacementType.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::checkMonsterSpawnRules));
    }

    // same weight and group size as the enderman
    private static void spawns(BiomeLoadingEvent event) {
        Biome.Category category = event.getCategory();
        if (category != Biome.Category.NETHER && category != Biome.Category.THEEND
                && category != Biome.Category.MUSHROOM) {
            event.getSpawns().addSpawn(EntityClassification.MONSTER, new MobSpawnInfo.Spawners(TYPE.get(), 10, 1, 4));
        }
    }
}
