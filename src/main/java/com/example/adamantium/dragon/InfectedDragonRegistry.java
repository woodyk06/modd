package com.example.adamantium.dragon;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** Registration of the small dark dragon that lives on top of the Infected Wastes tower. */
public final class InfectedDragonRegistry {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITIES, AdamantiumMod.MOD_ID);

    public static final RegistryObject<EntityType<InfectedDragonEntity>> DRAGON = ENTITIES.register("infected_dragon",
            () -> EntityType.Builder.of(InfectedDragonEntity::new, EntityClassification.CREATURE)
                    .sized(0.8F, 0.85F).fireImmune().clientTrackingRange(10).updateInterval(2)
                    .build("adamantium:infected_dragon"));

    public static final RegistryObject<Item> DRAGON_SPAWN_EGG = AdamantiumMod.ITEMS.register("infected_dragon_spawn_egg",
            () -> new ForgeSpawnEggItem(() -> DRAGON.get(), 0x1B1026, 0x8C4BD6,
                    new Item.Properties().tab(AdamantiumMod.TAB)));

    private InfectedDragonRegistry() {
    }

    public static void register(IEventBus bus) {
        ENTITIES.register(bus);
        bus.addListener(InfectedDragonRegistry::attributes);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(DRAGON.get(), InfectedDragonEntity.createAttributes().build());
    }
}
