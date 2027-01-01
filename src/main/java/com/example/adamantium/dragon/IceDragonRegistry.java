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

/** Registration of the ice dragon, an icy clone of the dark dragon. */
public final class IceDragonRegistry {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITIES, AdamantiumMod.MOD_ID);
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, AdamantiumMod.MOD_ID);

    public static final RegistryObject<EntityType<IceDragonEntity>> DRAGON = ENTITIES.register("ice_dragon",
            () -> EntityType.Builder.of(IceDragonEntity::new, EntityClassification.CREATURE)
                    .sized(0.8F, 0.85F).fireImmune().clientTrackingRange(10).updateInterval(1)
                    .build("adamantium:ice_dragon"));

    public static final RegistryObject<Item> DRAGON_SPAWN_EGG = AdamantiumMod.ITEMS.register("ice_dragon_spawn_egg",
            () -> new ForgeSpawnEggItem(() -> DRAGON.get(), 0x0E2A52, 0x8FE6FF,
                    new Item.Properties().tab(AdamantiumMod.TAB)));

    /** Ice and Fire dragon sound sets, split by growth stage (child / teen / adult). */
    public static final RegistryObject<SoundEvent> DRAGON_CHILD_IDLE = sound("entity.ice_dragon.child_idle");
    public static final RegistryObject<SoundEvent> DRAGON_CHILD_HURT = sound("entity.ice_dragon.child_hurt");
    public static final RegistryObject<SoundEvent> DRAGON_CHILD_DEATH = sound("entity.ice_dragon.child_death");
    public static final RegistryObject<SoundEvent> DRAGON_CHILD_ROAR = sound("entity.ice_dragon.child_roar");
    public static final RegistryObject<SoundEvent> DRAGON_TEEN_IDLE = sound("entity.ice_dragon.teen_idle");
    public static final RegistryObject<SoundEvent> DRAGON_TEEN_HURT = sound("entity.ice_dragon.teen_hurt");
    public static final RegistryObject<SoundEvent> DRAGON_TEEN_DEATH = sound("entity.ice_dragon.teen_death");
    public static final RegistryObject<SoundEvent> DRAGON_TEEN_ROAR = sound("entity.ice_dragon.teen_roar");
    public static final RegistryObject<SoundEvent> DRAGON_ADULT_IDLE = sound("entity.ice_dragon.adult_idle");
    public static final RegistryObject<SoundEvent> DRAGON_ADULT_HURT = sound("entity.ice_dragon.adult_hurt");
    public static final RegistryObject<SoundEvent> DRAGON_ADULT_DEATH = sound("entity.ice_dragon.adult_death");
    public static final RegistryObject<SoundEvent> DRAGON_ADULT_ROAR = sound("entity.ice_dragon.adult_roar");
    /** Ice breath loop used by the mounted frost breath. */
    public static final RegistryObject<SoundEvent> DRAGON_BREATH = sound("entity.ice_dragon.breath");

    private IceDragonRegistry() {
    }

    private static RegistryObject<SoundEvent> sound(String id) {
        return SOUNDS.register(id, () -> new SoundEvent(new ResourceLocation(AdamantiumMod.MOD_ID, id)));
    }

    public static void register(IEventBus bus) {
        ENTITIES.register(bus);
        SOUNDS.register(bus);
        bus.addListener(IceDragonRegistry::attributes);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(DRAGON.get(), InfectedDragonEntity.createAttributes().build());
    }
}
