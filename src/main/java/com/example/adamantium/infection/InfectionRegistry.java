package com.example.adamantium.infection;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.passive.AnimalEntity;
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
    public static final RegistryObject<EntityType<InfectedHuskEntity>> INFECTED_HUSK =
            ENTITIES.register("infected_husk", () -> EntityType.Builder
                    .of(InfectedHuskEntity::new, EntityClassification.MONSTER)
                    .sized(0.6F, 1.95F).clientTrackingRange(8).build("adamantium:infected_husk"));
    public static final RegistryObject<EntityType<InfectedDrownedEntity>> INFECTED_DROWNED =
            ENTITIES.register("infected_drowned", () -> EntityType.Builder
                    .of(InfectedDrownedEntity::new, EntityClassification.MONSTER)
                    .sized(0.6F, 1.95F).clientTrackingRange(8).build("adamantium:infected_drowned"));
    public static final RegistryObject<EntityType<InfectedStrayEntity>> INFECTED_STRAY =
            ENTITIES.register("infected_stray", () -> EntityType.Builder
                    .of(InfectedStrayEntity::new, EntityClassification.MONSTER)
                    .sized(0.6F, 1.99F).clientTrackingRange(8).build("adamantium:infected_stray"));
    public static final RegistryObject<EntityType<InfectedWitherSkeletonEntity>> INFECTED_WITHER_SKELETON =
            ENTITIES.register("infected_wither_skeleton", () -> EntityType.Builder
                    .of(InfectedWitherSkeletonEntity::new, EntityClassification.MONSTER)
                    .sized(0.7F, 2.4F).clientTrackingRange(8).build("adamantium:infected_wither_skeleton"));
    public static final RegistryObject<EntityType<InfectedPillagerEntity>> INFECTED_PILLAGER =
            ENTITIES.register("infected_pillager", () -> EntityType.Builder
                    .of(InfectedPillagerEntity::new, EntityClassification.MONSTER)
                    .sized(0.6F, 1.95F).clientTrackingRange(8).build("adamantium:infected_pillager"));
    public static final RegistryObject<EntityType<InfectedVindicatorEntity>> INFECTED_VINDICATOR =
            ENTITIES.register("infected_vindicator", () -> EntityType.Builder
                    .of(InfectedVindicatorEntity::new, EntityClassification.MONSTER)
                    .sized(0.6F, 1.95F).clientTrackingRange(8).build("adamantium:infected_vindicator"));
    public static final RegistryObject<EntityType<InfectedEvokerEntity>> INFECTED_EVOKER =
            ENTITIES.register("infected_evoker", () -> EntityType.Builder
                    .of(InfectedEvokerEntity::new, EntityClassification.MONSTER)
                    .sized(0.6F, 1.95F).clientTrackingRange(8).build("adamantium:infected_evoker"));
    public static final RegistryObject<EntityType<InfectedWitchEntity>> INFECTED_WITCH =
            ENTITIES.register("infected_witch", () -> EntityType.Builder
                    .of(InfectedWitchEntity::new, EntityClassification.MONSTER)
                    .sized(0.6F, 1.95F).clientTrackingRange(8).build("adamantium:infected_witch"));
    public static final RegistryObject<EntityType<InfectedRavagerEntity>> INFECTED_RAVAGER =
            ENTITIES.register("infected_ravager", () -> EntityType.Builder
                    .of(InfectedRavagerEntity::new, EntityClassification.MONSTER)
                    .sized(1.95F, 2.2F).clientTrackingRange(10).build("adamantium:infected_ravager"));
    public static final RegistryObject<EntityType<InfectedSlimeEntity>> INFECTED_SLIME =
            ENTITIES.register("infected_slime", () -> EntityType.Builder
                    .of(InfectedSlimeEntity::new, EntityClassification.MONSTER)
                    .sized(2.04F, 2.04F).clientTrackingRange(10).build("adamantium:infected_slime"));
    public static final RegistryObject<EntityType<InfectedEndermanEntity>> INFECTED_ENDERMAN =
            ENTITIES.register("infected_enderman", () -> EntityType.Builder
                    .of(InfectedEndermanEntity::new, EntityClassification.MONSTER)
                    .sized(0.6F, 2.9F).clientTrackingRange(8).build("adamantium:infected_enderman"));
    public static final RegistryObject<EntityType<InfectedCowEntity>> INFECTED_COW =
            ENTITIES.register("infected_cow", () -> EntityType.Builder
                    .of(InfectedCowEntity::new, EntityClassification.CREATURE)
                    .sized(0.9F, 1.4F).clientTrackingRange(10).build("adamantium:infected_cow"));
    public static final RegistryObject<EntityType<InfectedPigEntity>> INFECTED_PIG =
            ENTITIES.register("infected_pig", () -> EntityType.Builder
                    .of(InfectedPigEntity::new, EntityClassification.CREATURE)
                    .sized(0.9F, 0.9F).clientTrackingRange(10).build("adamantium:infected_pig"));
    public static final RegistryObject<EntityType<InfectedSheepEntity>> INFECTED_SHEEP =
            ENTITIES.register("infected_sheep", () -> EntityType.Builder
                    .of(InfectedSheepEntity::new, EntityClassification.CREATURE)
                    .sized(0.9F, 1.3F).clientTrackingRange(10).build("adamantium:infected_sheep"));
    public static final RegistryObject<EntityType<InfectedChickenEntity>> INFECTED_CHICKEN =
            ENTITIES.register("infected_chicken", () -> EntityType.Builder
                    .of(InfectedChickenEntity::new, EntityClassification.CREATURE)
                    .sized(0.4F, 0.7F).clientTrackingRange(10).build("adamantium:infected_chicken"));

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
        event.put(INFECTED_HUSK.get(), InfectedHuskEntity.createAttributes().build());
        event.put(INFECTED_DROWNED.get(), InfectedDrownedEntity.createAttributes().build());
        event.put(INFECTED_STRAY.get(), InfectedStrayEntity.createAttributes().build());
        event.put(INFECTED_WITHER_SKELETON.get(), InfectedWitherSkeletonEntity.createAttributes().build());
        event.put(INFECTED_PILLAGER.get(), InfectedPillagerEntity.createAttributes().build());
        event.put(INFECTED_VINDICATOR.get(), InfectedVindicatorEntity.createAttributes().build());
        event.put(INFECTED_EVOKER.get(), InfectedEvokerEntity.createAttributes().build());
        event.put(INFECTED_WITCH.get(), InfectedWitchEntity.createAttributes().build());
        event.put(INFECTED_RAVAGER.get(), InfectedRavagerEntity.createAttributes().build());
        event.put(INFECTED_SLIME.get(), InfectedSlimeEntity.createAttributes().build());
        event.put(INFECTED_ENDERMAN.get(), InfectedEndermanEntity.createAttributes().build());
        event.put(INFECTED_COW.get(), InfectedCowEntity.createAttributes().build());
        event.put(INFECTED_PIG.get(), InfectedPigEntity.createAttributes().build());
        event.put(INFECTED_SHEEP.get(), InfectedSheepEntity.createAttributes().build());
        event.put(INFECTED_CHICKEN.get(), InfectedChickenEntity.createAttributes().build());
    }

    private static void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            monster(INFECTED_ZOMBIE);
            monster(INFECTED_SKELETON);
            monster(INFECTED_CREEPER);
            monster(INFECTED_SPIDER);
            monster(INFECTED_HUSK);
            monster(INFECTED_DROWNED);
            monster(INFECTED_STRAY);
            monster(INFECTED_WITHER_SKELETON);
            monster(INFECTED_PILLAGER);
            monster(INFECTED_VINDICATOR);
            monster(INFECTED_EVOKER);
            monster(INFECTED_WITCH);
            monster(INFECTED_RAVAGER);
            mob(INFECTED_SLIME);
            monster(INFECTED_ENDERMAN);
            animal(INFECTED_COW);
            animal(INFECTED_PIG);
            animal(INFECTED_SHEEP);
            animal(INFECTED_CHICKEN);
        });
    }

    private static <T extends MonsterEntity> void monster(RegistryObject<EntityType<T>> type) {
        EntitySpawnPlacementRegistry.register(type.get(),
                EntitySpawnPlacementRegistry.PlacementType.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::checkMonsterSpawnRules);
    }

    private static <T extends net.minecraft.entity.MobEntity> void mob(RegistryObject<EntityType<T>> type) {
        EntitySpawnPlacementRegistry.register(type.get(),
                EntitySpawnPlacementRegistry.PlacementType.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, net.minecraft.entity.MobEntity::checkMobSpawnRules);
    }

    private static <T extends AnimalEntity> void animal(RegistryObject<EntityType<T>> type) {
        EntitySpawnPlacementRegistry.register(type.get(),
                EntitySpawnPlacementRegistry.PlacementType.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, AnimalEntity::checkAnimalSpawnRules);
    }
}
