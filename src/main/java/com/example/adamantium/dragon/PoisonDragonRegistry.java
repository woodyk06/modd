package com.example.adamantium.dragon;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** Registration of the poison dragon, a toxic clone of the dark dragon. */
public final class PoisonDragonRegistry {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITIES, AdamantiumMod.MOD_ID);
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, AdamantiumMod.MOD_ID);

    public static final RegistryObject<EntityType<PoisonDragonEntity>> DRAGON = ENTITIES.register("poison_dragon",
            () -> EntityType.Builder.of(PoisonDragonEntity::new, EntityClassification.CREATURE)
                    .sized(0.8F, 0.85F).fireImmune().clientTrackingRange(10).updateInterval(1)
                    .build("adamantium:poison_dragon"));

    public static final RegistryObject<Item> DRAGON_SPAWN_EGG = AdamantiumMod.ITEMS.register("poison_dragon_spawn_egg",
            () -> new ForgeSpawnEggItem(() -> DRAGON.get(), 0x173A10, 0x9CEB3A,
                    new Item.Properties().tab(AdamantiumMod.TAB)));

    /** Ice and Fire dragon sound sets, split by growth stage (child / teen / adult). */
    public static final RegistryObject<SoundEvent> DRAGON_CHILD_IDLE = sound("entity.poison_dragon.child_idle");
    public static final RegistryObject<SoundEvent> DRAGON_CHILD_HURT = sound("entity.poison_dragon.child_hurt");
    public static final RegistryObject<SoundEvent> DRAGON_CHILD_DEATH = sound("entity.poison_dragon.child_death");
    public static final RegistryObject<SoundEvent> DRAGON_CHILD_ROAR = sound("entity.poison_dragon.child_roar");
    public static final RegistryObject<SoundEvent> DRAGON_TEEN_IDLE = sound("entity.poison_dragon.teen_idle");
    public static final RegistryObject<SoundEvent> DRAGON_TEEN_HURT = sound("entity.poison_dragon.teen_hurt");
    public static final RegistryObject<SoundEvent> DRAGON_TEEN_DEATH = sound("entity.poison_dragon.teen_death");
    public static final RegistryObject<SoundEvent> DRAGON_TEEN_ROAR = sound("entity.poison_dragon.teen_roar");
    public static final RegistryObject<SoundEvent> DRAGON_ADULT_IDLE = sound("entity.poison_dragon.adult_idle");
    public static final RegistryObject<SoundEvent> DRAGON_ADULT_HURT = sound("entity.poison_dragon.adult_hurt");
    public static final RegistryObject<SoundEvent> DRAGON_ADULT_DEATH = sound("entity.poison_dragon.adult_death");
    public static final RegistryObject<SoundEvent> DRAGON_ADULT_ROAR = sound("entity.poison_dragon.adult_roar");
    /** Venom breath loop used by the mounted poison breath. */
    public static final RegistryObject<SoundEvent> DRAGON_BREATH = sound("entity.poison_dragon.breath");

    private PoisonDragonRegistry() {
    }

    private static RegistryObject<SoundEvent> sound(String id) {
        return SOUNDS.register(id, () -> new SoundEvent(new ResourceLocation(AdamantiumMod.MOD_ID, id)));
    }

    public static void register(IEventBus bus) {
        ENTITIES.register(bus);
        SOUNDS.register(bus);
        bus.addListener(PoisonDragonRegistry::attributes);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(DRAGON.get(), InfectedDragonEntity.createAttributes().build());
    }
}
