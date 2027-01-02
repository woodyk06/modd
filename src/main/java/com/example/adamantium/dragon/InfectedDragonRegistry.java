package com.example.adamantium.dragon;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.common.extensions.IForgeContainerType;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** Registration of the small dark dragon that lives on top of the Infected Wastes tower. */
public final class InfectedDragonRegistry {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITIES, AdamantiumMod.MOD_ID);
    public static final DeferredRegister<ContainerType<?>> CONTAINERS =
            DeferredRegister.create(ForgeRegistries.CONTAINERS, AdamantiumMod.MOD_ID);

    /** Horse-style armor window opened with the inventory key while riding a tamed dragon. */
    public static final RegistryObject<ContainerType<DragonInventoryContainer>> DRAGON_INVENTORY_CONTAINER =
            CONTAINERS.register("dragon_inventory",
                    () -> IForgeContainerType.create(DragonInventoryContainer::fromNetwork));

    public static final RegistryObject<EntityType<InfectedDragonEntity>> DRAGON = ENTITIES.register("infected_dragon",
            () -> EntityType.Builder.of(InfectedDragonEntity::new, EntityClassification.CREATURE)
                    .sized(0.8F, 0.85F).fireImmune().clientTrackingRange(10).updateInterval(1)
                    .build("adamantium:infected_dragon"));

    public static final RegistryObject<Item> DRAGON_SPAWN_EGG = AdamantiumMod.ITEMS.register("infected_dragon_spawn_egg",
            () -> new ForgeSpawnEggItem(() -> DRAGON.get(), 0x1B1026, 0x8C4BD6,
                    new Item.Properties().tab(AdamantiumMod.TAB)));

    /** Craftable horn: right-click opens the tamed-dragon list and the pedigree tree. */
    public static final RegistryObject<Item> DRAGON_HORN = AdamantiumMod.ITEMS.register("dragon_horn",
            () -> new DragonHornItem(new Item.Properties().stacksTo(1).tab(AdamantiumMod.TAB)));

    /** Dragon armor pieces indexed by [tier index][slot index]: adamantium, reinforced and ancient. */
    @SuppressWarnings("unchecked")
    public static final RegistryObject<Item>[][] DRAGON_ARMOR = new RegistryObject[3][3];

    static {
        for (DragonArmorTier tier : DragonArmorTier.values()) {
            for (DragonArmorSlot slot : DragonArmorSlot.values()) {
                String id = tier.id + "_dragon_" + slot.itemPart;
                DRAGON_ARMOR[tier.index][slot.index] = AdamantiumMod.ITEMS.register(id,
                        () -> new DragonArmorItem(new Item.Properties().tab(AdamantiumMod.TAB), tier, slot));
            }
        }
    }

    public static Item armorItem(DragonArmorTier tier, DragonArmorSlot slot) {
        return DRAGON_ARMOR[tier.index][slot.index].get();
    }

    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, AdamantiumMod.MOD_ID);

    /** Real Ice and Fire ice dragon sound sets, split by growth stage (child / teen / adult). */
    public static final RegistryObject<SoundEvent> DRAGON_CHILD_IDLE = sound("entity.infected_dragon.child_idle");
    public static final RegistryObject<SoundEvent> DRAGON_CHILD_HURT = sound("entity.infected_dragon.child_hurt");
    public static final RegistryObject<SoundEvent> DRAGON_CHILD_DEATH = sound("entity.infected_dragon.child_death");
    public static final RegistryObject<SoundEvent> DRAGON_CHILD_ROAR = sound("entity.infected_dragon.child_roar");
    public static final RegistryObject<SoundEvent> DRAGON_TEEN_IDLE = sound("entity.infected_dragon.teen_idle");
    public static final RegistryObject<SoundEvent> DRAGON_TEEN_HURT = sound("entity.infected_dragon.teen_hurt");
    public static final RegistryObject<SoundEvent> DRAGON_TEEN_DEATH = sound("entity.infected_dragon.teen_death");
    public static final RegistryObject<SoundEvent> DRAGON_TEEN_ROAR = sound("entity.infected_dragon.teen_roar");
    public static final RegistryObject<SoundEvent> DRAGON_ADULT_IDLE = sound("entity.infected_dragon.adult_idle");
    public static final RegistryObject<SoundEvent> DRAGON_ADULT_HURT = sound("entity.infected_dragon.adult_hurt");
    public static final RegistryObject<SoundEvent> DRAGON_ADULT_DEATH = sound("entity.infected_dragon.adult_death");
    public static final RegistryObject<SoundEvent> DRAGON_ADULT_ROAR = sound("entity.infected_dragon.adult_roar");
    /** Ice and Fire adult ice dragon breath loop, used by the mounted purple fire breath. */
    public static final RegistryObject<SoundEvent> DRAGON_BREATH = sound("entity.infected_dragon.breath");

    private InfectedDragonRegistry() {
    }

    private static RegistryObject<SoundEvent> sound(String id) {
        return SOUNDS.register(id, () -> new SoundEvent(new ResourceLocation(AdamantiumMod.MOD_ID, id)));
    }

    public static void register(IEventBus bus) {
        ENTITIES.register(bus);
        CONTAINERS.register(bus);
        SOUNDS.register(bus);
        bus.addListener(InfectedDragonRegistry::attributes);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(DRAGON.get(), InfectedDragonEntity.createAttributes().build());
    }
}
