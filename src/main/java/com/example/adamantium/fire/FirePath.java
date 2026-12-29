package com.example.adamantium.fire;

import com.example.adamantium.AdamantiumMod;
import com.example.adamantium.path.PathNetwork;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

/** The fire branch: only kills with the fire sword count; fire damage and ignition grow. */
public class FirePath {
    public static final int[] KILLS = {15, 30, 60, 120, 240};
    public static final int[] BONUS = {5, 10, 15, 20, 25}; // percent of fire damage
    private static final String TAG = "AdamantiumFireKills";

    public static void register() {
        MinecraftForge.EVENT_BUS.addListener(FirePath::onDeath);
        MinecraftForge.EVENT_BUS.addListener(FirePath::onHurt);
        MinecraftForge.EVENT_BUS.addListener(FirePath::onArmorHurt);
        MinecraftForge.EVENT_BUS.addListener(FirePath::onLogin);
        MinecraftForge.EVENT_BUS.addListener(FirePath::onRespawn);
    }

    public static int stage(int kills) {
        int stage = 0;
        while (stage < KILLS.length && kills >= KILLS[stage]) stage++;
        return stage;
    }

    public static int kills(PlayerEntity player) {
        return player.getPersistentData().getCompound(PlayerEntity.PERSISTED_NBT_TAG).getInt(TAG);
    }

    private static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntityLiving() instanceof IMob)) return;
        if (!(event.getSource().getDirectEntity() instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity player = (ServerPlayerEntity) event.getSource().getDirectEntity();
        if (!FireRegistry.isFireSword(player.getMainHandItem())) return;
        int before = kills(player);
        CompoundNBT data = player.getPersistentData();
        CompoundNBT saved = data.getCompound(PlayerEntity.PERSISTED_NBT_TAG);
        saved.putInt(TAG, before + 1);
        data.put(PlayerEntity.PERSISTED_NBT_TAG, saved);
        PathNetwork.sendFire(player, before + 1, stage(before + 1) > stage(before));
    }

    private static void onHurt(LivingHurtEvent event) {
        if (!(event.getSource().getDirectEntity() instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity player = (ServerPlayerEntity) event.getSource().getDirectEntity();
        ItemStack held = player.getMainHandItem();
        if (!FireRegistry.isFireSword(held)) return;
        int stage = stage(kills(player));
        if (stage > 0) {
            event.setAmount(event.getAmount() * (1.0F + BONUS[stage - 1] / 100.0F));
            event.getEntityLiving().setSecondsOnFire(2 + stage);
        }
    }

    /** Each fire armor piece cuts fire damage by 12%; the full set cuts it by 60%. */
    private static void onArmorHurt(LivingHurtEvent event) {
        if (!(event.getEntityLiving() instanceof PlayerEntity)) return;
        if (!event.getSource().isFire()) return;
        int pieces = FireRegistry.pieces(event.getEntityLiving());
        if (pieces > 0) event.setAmount(event.getAmount() * (1.0F - 0.12F * pieces));
    }

    private static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        sync(event.getPlayer());
    }

    private static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        sync(event.getPlayer());
    }

    private static void sync(PlayerEntity player) {
        if (player instanceof ServerPlayerEntity) PathNetwork.sendFire((ServerPlayerEntity) player, kills(player), false);
    }
}
