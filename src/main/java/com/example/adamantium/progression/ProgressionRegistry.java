package com.example.adamantium.progression;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** Stage 1 of the update: reinforced armor, the step before the two branches. */
public class ProgressionRegistry {
    private static final float REDUCTION_PER_PIECE = 0.02F;

    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, AdamantiumMod.MOD_ID);
    public static final RegistryObject<SoundEvent> EQUIP_SOUND = SOUNDS.register("item.reinforced.equip",
            () -> new SoundEvent(new ResourceLocation(AdamantiumMod.MOD_ID, "item.reinforced.equip")));

    public static final IArmorMaterial REINFORCED = new ReinforcedArmorMaterial();

    public static final RegistryObject<Item> HELMET = armor("reinforced_helmet", EquipmentSlotType.HEAD);
    public static final RegistryObject<Item> CHESTPLATE = armor("reinforced_chestplate", EquipmentSlotType.CHEST);
    public static final RegistryObject<Item> LEGGINGS = armor("reinforced_leggings", EquipmentSlotType.LEGS);
    public static final RegistryObject<Item> BOOTS = armor("reinforced_boots", EquipmentSlotType.FEET);

    private static RegistryObject<Item> armor(String name, EquipmentSlotType slot) {
        return AdamantiumMod.ITEMS.register(name,
                () -> new ArmorItem(REINFORCED, slot, new Item.Properties().tab(AdamantiumMod.TAB)));
    }

    public static void register(IEventBus bus) {
        SOUNDS.register(bus);
        MinecraftForge.EVENT_BUS.addListener(ProgressionRegistry::onHurt);
    }

    /** Every reinforced piece takes off a little more damage (8% for the full set). */
    private static void onHurt(LivingHurtEvent event) {
        if (!(event.getEntityLiving() instanceof PlayerEntity)) return;
        if (event.getSource() == DamageSource.OUT_OF_WORLD || event.getSource() == DamageSource.STARVE) return;
        int pieces = 0;
        for (ItemStack stack : event.getEntityLiving().getArmorSlots()) {
            if (stack.getItem() instanceof ArmorItem && ((ArmorItem) stack.getItem()).getMaterial() == REINFORCED) {
                pieces++;
            }
        }
        event.setAmount(event.getAmount() * (1.0F - REDUCTION_PER_PIECE * pieces));
    }
}
