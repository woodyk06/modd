package com.example.adamantium.infection;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.world.gen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class InfectionRegistry {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITIES, AdamantiumMod.MOD_ID);

    public static final RegistryObject<EntityType<InfectedZombieEntity>> INFECTED_ZOMBIE =
            ENTITIES.register("infected_zombie", () -> EntityType.Builder
                    .of(InfectedZombieEntity::new, EntityClassification.MONSTER)
                    .sized(0.6F, 1.95F).clientTrackingRange(8).build("adamantium:infected_zombie"));
    public static final RegistryObject<EntityType<InfectedSkeletonEntity>> INFECTED_SKELETON =
            ENTITIES.register("infected_skeleton", () -> EntityType.Builder
                    .of(InfectedSkeletonEntity::new, EntityClassification.MONSTER)
                    .sized(0.6F, 1.99F).clientTrackingRange(8).build("adamantium:infected_skeleton"));
    public static final RegistryObject<EntityType<InfectedCreeperEntity>> INFECTED_CREEPER =
            ENTITIES.register("infected_creeper", () -> EntityType.Builder
                    .of(InfectedCreeperEntity::new, EntityClassification.MONSTER)
                    .sized(0.6F, 1.7F).clientTrackingRange(8).build("adamantium:infected_creeper"));
    public static final RegistryObject<EntityType<InfectedSpiderEntity>> INFECTED_SPIDER =
            ENTITIES.register("infected_spider", () -> EntityType.Builder
                    .of(InfectedSpiderEntity::new, EntityClassification.MONSTER)
                    .sized(1.4F, 0.9F).clientTrackingRange(8).build("adamantium:infected_spider"));

    private InfectionRegistry() {
    }

    public static void register(IEventBus bus) {
        ENTITIES.register(bus);
        bus.addListener(InfectionRegistry::attributes);
        bus.addListener(InfectionRegistry::setup);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(INFECTED_ZOMBIE.get(), InfectedZombieEntity.createAttributes().build());
        event.put(INFECTED_SKELETON.get(), InfectedSkeletonEntity.createAttributes().build());
        event.put(INFECTED_CREEPER.get(), InfectedCreeperEntity.createAttributes().build());
        event.put(INFECTED_SPIDER.get(), InfectedSpiderEntity.createAttributes().build());
    }

    private static void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            EntitySpawnPlacementRegistry.register(INFECTED_ZOMBIE.get(),
                    EntitySpawnPlacementRegistry.PlacementType.ON_GROUND,
                    Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::checkMonsterSpawnRules);
            EntitySpawnPlacementRegistry.register(INFECTED_SKELETON.get(),
                    EntitySpawnPlacementRegistry.PlacementType.ON_GROUND,
                    Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::checkMonsterSpawnRules);
            EntitySpawnPlacementRegistry.register(INFECTED_CREEPER.get(),
                    EntitySpawnPlacementRegistry.PlacementType.ON_GROUND,
                    Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::checkMonsterSpawnRules);
            EntitySpawnPlacementRegistry.register(INFECTED_SPIDER.get(),
                    EntitySpawnPlacementRegistry.PlacementType.ON_GROUND,
                    Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::checkMonsterSpawnRules);
        });
    }
}
