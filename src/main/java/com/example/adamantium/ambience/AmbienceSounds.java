package com.example.adamantium.ambience;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** Looping ambience beds for the ruins, the golem vault and the arena, plus the Demon Lord fight theme. */
public final class AmbienceSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, AdamantiumMod.MOD_ID);

    public static final RegistryObject<SoundEvent> RUINS = register("ambience.ruins");
    public static final RegistryObject<SoundEvent> DUNGEON = register("ambience.dungeon");
    public static final RegistryObject<SoundEvent> ARENA = register("ambience.arena");
    public static final RegistryObject<SoundEvent> FIGHT = register("music.demon_lord");

    private AmbienceSounds() {
    }

    private static RegistryObject<SoundEvent> register(String id) {
        return SOUNDS.register(id, () -> new SoundEvent(new ResourceLocation(AdamantiumMod.MOD_ID, id)));
    }

    public static void register(IEventBus bus) {
        SOUNDS.register(bus);
    }
}
