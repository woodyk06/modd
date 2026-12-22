package com.example.adamantium.elemental;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.Item;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.MobEffects;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Random;

@Mod.EventBusSubscriber(modid = AdamantiumMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ElementalEvents {
    private static final Random RNG = new Random();

    /** true, если перезарядка прошла; одновременно записывает время использования. */
    private static boolean ready(LivingEntity e, String key, long cooldownTicks) {
        CompoundNBT data = e.getPersistentData();
        long now = e.level.getGameTime();
        long last = data.getLong(key);
        if (last != 0 && (now - last) < cooldownTicks) return false;
        data.putLong(key, now);
        return true;
    }

    private static boolean wearingFull(LivingEntity e, Item helm, Item chest, Item legs, Item boots) {
        return e.getItemBySlot(EquipmentSlotType.HEAD).getItem() == helm
            && e.getItemBySlot(EquipmentSlotType.CHEST).getItem() == chest
            && e.getItemBySlot(EquipmentSlotType.LEGS).getItem() == legs
            && e.getItemBySlot(EquipmentSlotType.FEET).getItem() == boots;
    }

    // =====================================================================
    //  При получении урона: бонусы комплектов + эффекты мечей
    // =====================================================================
    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        LivingEntity victim = event.getEntityLiving();
        DamageSource src = event.getSource();

        // --- Бонусы брони (жертва — игрок в полном комплекте) ---
        if (victim instanceof PlayerEntity) {
            PlayerEntity p = (PlayerEntity) victim;

            // FIRE: огонь/лава -50%, поджечь атакующего
            if (wearingFull(p, ElementalItems.FIRE_HELMET.get(), ElementalItems.FIRE_CHESTPLATE.get(),
                               ElementalItems.FIRE_LEGGINGS.get(), ElementalItems.FIRE_BOOTS.get())) {
                if (src.isFire() || src == DamageSource.LAVA) {
                    event.setAmount(event.getAmount() * 0.5F);
                }
                Entity atk = src.getEntity();
                if (atk instanceof LivingEntity) {
                    ((LivingEntity) atk).setSecondsOnFire(3);
                }
            }

            // ICE: снять замедление с себя, замедлить атакующего
            if (wearingFull(p, ElementalItems.ICE_HELMET.get(), ElementalItems.ICE_CHESTPLATE.get(),
                               ElementalItems.ICE_LEGGINGS.get(), ElementalItems.ICE_BOOTS.get())) {
                p.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
                Entity atk = src.getEntity();
                if (atk instanceof LivingEntity) {
                    ((LivingEntity) atk).addEffect(
                            new EffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0));
                }
            }

            // STORM: оглушить атакующего (Slowness II)
            if (wearingFull(p, ElementalItems.STORM_HELMET.get(), ElementalItems.STORM_CHESTPLATE.get(),
                               ElementalItems.STORM_LEGGINGS.get(), ElementalItems.STORM_BOOTS.get())) {
                Entity atk = src.getEntity();
                if (atk instanceof LivingEntity) {
                    ((LivingEntity) atk).addEffect(
                            new EffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
                }
            }

            // NATURE: -30% от «природных» источников
            if (wearingFull(p, ElementalItems.NATURE_HELMET.get(), ElementalItems.NATURE_CHESTPLATE.get(),
                               ElementalItems.NATURE_LEGGINGS.get(), ElementalItems.NATURE_BOOTS.get())) {
                if (src == DamageSource.FALL || src == DamageSource.CACTUS
                        || src == DamageSource.DROWN || src == DamageSource.STARVE
                        || src.isFire()) {
                    event.setAmount(event.getAmount() * 0.7F);
                }
            }
        }

        // --- Эффекты оружия (атакующий — игрок) ---
        Entity attacker = src.getEntity();
        if (attacker instanceof PlayerEntity) {
            PlayerEntity p = (PlayerEntity) attacker;
            Item main = p.getMainHandItem().getItem();

            if (main == ElementalItems.FIRE_SWORD.get() && ready(p, "fire_sword_cd", 40)) {
                victim.setSecondsOnFire(4);
            }
            if (main == ElementalItems.ICE_SWORD.get() && ready(p, "ice_sword_cd", 40)) {
                victim.addEffect(new EffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1));
            }
            if (main == ElementalItems.STORM_SWORD.get() && ready(p, "storm_sword_cd", 50)) {
                if (RNG.nextFloat() < 0.3F) {
                    victim.hurt(DamageSource.LIGHTNING_BOLT, 4.0F);
                }
            }
            if (main == ElementalItems.NATURE_SWORD.get() && ready(p, "nature_sword_cd", 60)) {
                if (RNG.nextFloat() < 0.25F && p.getHealth() < p.getMaxHealth()) {
                    p.heal(2.0F);
                }
            }
        }
    }

    // =====================================================================
    //  Тик игрока: длительные бонусы (раз в секунду)
    // =====================================================================
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        PlayerEntity p = event.player;
        if (p.level.isClientSide) return;
        if (p.level.getGameTime() % 20 != 0) return; // раз в секунду

        // FIRE: ограничить горение 1 секундой
        if (wearingFull(p, ElementalItems.FIRE_HELMET.get(), ElementalItems.FIRE_CHESTPLATE.get(),
                           ElementalItems.FIRE_LEGGINGS.get(), ElementalItems.FIRE_BOOTS.get())) {
            if (p.isOnFire() && p.getRemainingFireTicks() > 20) {
                p.setRemainingFireTicks(20);
            }
        }

        // STORM: постоянная скорость (только если нет уже более сильной)
        if (wearingFull(p, ElementalItems.STORM_HELMET.get(), ElementalItems.STORM_CHESTPLATE.get(),
                           ElementalItems.STORM_LEGGINGS.get(), ElementalItems.STORM_BOOTS.get())) {
            if (!p.hasEffect(MobEffects.MOVEMENT_SPEED)) {
                p.addEffect(new EffectInstance(MobEffects.MOVEMENT_SPEED, 40, 0, true, false));
            }
        }

        // NATURE: регенерация + снятие негативных эффектов
        if (wearingFull(p, ElementalItems.NATURE_HELMET.get(), ElementalItems.NATURE_CHESTPLATE.get(),
                           ElementalItems.NATURE_LEGGINGS.get(), ElementalItems.NATURE_BOOTS.get())) {
            if (!p.hasEffect(MobEffects.REGENERATION)) {
                p.addEffect(new EffectInstance(MobEffects.REGENERATION, 100, 0, true, false));
            }
            if (p.hasEffect(MobEffects.POISON)) p.removeEffect(MobEffects.POISON);
            if (p.hasEffect(MobEffects.WITHER)) p.removeEffect(MobEffects.WITHER);
            if (p.hasEffect(MobEffects.HUNGER)) p.removeEffect(MobEffects.HUNGER);
        }
    }
}
