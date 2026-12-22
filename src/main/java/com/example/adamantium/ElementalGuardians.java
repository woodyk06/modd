package com.example.adamantium;

import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.gen.Heightmap;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod.EventBusSubscriber(modid = AdamantiumMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ElementalGuardians {
    private ElementalGuardians() {}
    public static EntityType<ElementalGuardianEntity> FIRE, ICE, LIGHTNING, NATURE;

    private static EntityType<ElementalGuardianEntity> make(String id, int element) {
        return EntityType.Builder.<ElementalGuardianEntity>of(
                (type, world) -> new ElementalGuardianEntity(type, world, element),
                EntityClassification.MONSTER
        ).sized(0.7F, 2.1F).clientTrackingRange(8).build(AdamantiumMod.MOD_ID + ":" + id);
    }

    @Mod.EventBusSubscriber(modid = AdamantiumMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static class ForgeEvents {
        @SubscribeEvent
        public static void drops(LivingDropsEvent event) {
            if (event.getEntityLiving().level.isClientSide
                    || !(event.getEntityLiving() instanceof ElementalGuardianEntity)) return;
            ElementalGuardianEntity guardian = (ElementalGuardianEntity) event.getEntityLiving();
            net.minecraft.item.Item shard = guardian.getType() == FIRE ? ElementalMagic.FIRE_SHARD
                    : guardian.getType() == ICE ? ElementalMagic.ICE_SHARD
                    : guardian.getType() == LIGHTNING ? ElementalMagic.LIGHTNING_SHARD
                    : ElementalMagic.NATURE_SHARD;
            event.getDrops().add(new net.minecraft.entity.item.ItemEntity(
                    guardian.level, guardian.getX(), guardian.getY(), guardian.getZ(),
                    new ItemStack(shard, 1 + guardian.getRandom().nextInt(2))));
            if (guardian.getRandom().nextFloat() < 0.25F) {
                event.getDrops().add(new net.minecraft.entity.item.ItemEntity(
                        guardian.level, guardian.getX(), guardian.getY(), guardian.getZ(),
                        new ItemStack(ElementalItems.ELEMENTAL_CORE.get())));
            }
        }
    }

    @SubscribeEvent
    public static void register(RegistryEvent.Register<EntityType<?>> event) {
        FIRE = make("fire_guardian", 0);
        FIRE.setRegistryName(AdamantiumMod.MOD_ID, "fire_guardian");
        ICE = make("ice_guardian", 1);
        ICE.setRegistryName(AdamantiumMod.MOD_ID, "ice_guardian");
        LIGHTNING = make("lightning_guardian", 2);
        LIGHTNING.setRegistryName(AdamantiumMod.MOD_ID, "lightning_guardian");
        NATURE = make("nature_guardian", 3);
        NATURE.setRegistryName(AdamantiumMod.MOD_ID, "nature_guardian");
        event.getRegistry().registerAll(FIRE, ICE, LIGHTNING, NATURE);
    }

    @SubscribeEvent
    public static void attributes(EntityAttributeCreationEvent event) {
        event.put(FIRE, ElementalGuardianEntity.attributes(100, 9).build());
        event.put(ICE, ElementalGuardianEntity.attributes(100, 8).build());
        event.put(LIGHTNING, ElementalGuardianEntity.attributes(90, 10).build());
        event.put(NATURE, ElementalGuardianEntity.attributes(120, 7).build());
    }

    @SubscribeEvent
    public static void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            EntitySpawnPlacementRegistry.register(FIRE,
                    EntitySpawnPlacementRegistry.PlacementType.ON_GROUND,
                    Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::checkMonsterSpawnRules);
            EntitySpawnPlacementRegistry.register(ICE,
                    EntitySpawnPlacementRegistry.PlacementType.ON_GROUND,
                    Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::checkMonsterSpawnRules);
            EntitySpawnPlacementRegistry.register(LIGHTNING,
                    EntitySpawnPlacementRegistry.PlacementType.ON_GROUND,
                    Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::checkMonsterSpawnRules);
            EntitySpawnPlacementRegistry.register(NATURE,
                    EntitySpawnPlacementRegistry.PlacementType.ON_GROUND,
                    Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::checkMonsterSpawnRules);
        });
    }

    @Mod.EventBusSubscriber(modid = AdamantiumMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class Client {
        @SubscribeEvent
        public static void renderers(FMLClientSetupEvent event) {
            event.enqueueWork(() -> {
                RenderingRegistry.registerEntityRenderingHandler(FIRE, m -> new GuardianRenderer(m, "fire_guardian"));
                RenderingRegistry.registerEntityRenderingHandler(ICE, m -> new GuardianRenderer(m, "ice_guardian"));
                RenderingRegistry.registerEntityRenderingHandler(LIGHTNING, m -> new GuardianRenderer(m, "lightning_guardian"));
                RenderingRegistry.registerEntityRenderingHandler(NATURE, m -> new GuardianRenderer(m, "nature_guardian"));
            });
        }
    }

    private static class GuardianRenderer extends MobRenderer<ElementalGuardianEntity, BipedModel<ElementalGuardianEntity>> {
        private final ResourceLocation texture;

        GuardianRenderer(EntityRendererManager manager, String name) {
            super(manager, new BipedModel<ElementalGuardianEntity>(0.0F), 0.5F);
            texture = new ResourceLocation(AdamantiumMod.MOD_ID, "textures/entity/" + name + ".png");
        }

        @Override
        public ResourceLocation getTextureLocation(ElementalGuardianEntity entity) {
            return texture;
        }
    }
}
