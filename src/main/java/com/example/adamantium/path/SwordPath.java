package com.example.adamantium.path;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

/** The sword branch: kills with any adamantium sword unlock damage bonuses. */
public class SwordPath {
    public static final int[] KILLS = {25, 50, 100, 200, 400};
    public static final int[] BONUS = {5, 10, 15, 20, 25}; // percent, for each stage
    private static final String TAG = "AdamantiumSwordKills";

    public static void register() {
        PathNetwork.register();
        SwordStorm.register();
        MinecraftForge.EVENT_BUS.addListener(SwordPath::onDeath);
        MinecraftForge.EVENT_BUS.addListener(SwordPath::onHurt);
        MinecraftForge.EVENT_BUS.addListener(SwordPath::onLogin);
        MinecraftForge.EVENT_BUS.addListener(SwordPath::onRespawn);
    }

    /** How many stages are open (0..5). */
    public static int stage(int kills) {
        int stage = 0;
        while (stage < KILLS.length && kills >= KILLS[stage]) stage++;
        return stage;
    }

    public static boolean isAdamantiumSword(ItemStack stack) {
        ResourceLocation name = stack.getItem().getRegistryName();
        return stack.getItem() instanceof SwordItem && name != null && name.getNamespace().equals(AdamantiumMod.MOD_ID);
    }

    static int kills(PlayerEntity player) {
        return player.getPersistentData().getCompound(PlayerEntity.PERSISTED_NBT_TAG).getInt(TAG);
    }

    private static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntityLiving() instanceof IMob)) return; // hostile mobs only
        if (!(event.getSource().getDirectEntity() instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity player = (ServerPlayerEntity) event.getSource().getDirectEntity();
        if (!isAdamantiumSword(player.getMainHandItem())) return;

        int before = kills(player);
        CompoundNBT data = player.getPersistentData();
        CompoundNBT saved = data.getCompound(PlayerEntity.PERSISTED_NBT_TAG);
        saved.putInt(TAG, before + 1);
        data.put(PlayerEntity.PERSISTED_NBT_TAG, saved);
        int unlocked = stage(before + 1) > stage(before) ? stage(before + 1) : 0;
        PathNetwork.send(player, before + 1, unlocked);
    }

    private static void onHurt(LivingHurtEvent event) {
        if (!(event.getSource().getDirectEntity() instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity player = (ServerPlayerEntity) event.getSource().getDirectEntity();
        if (!isAdamantiumSword(player.getMainHandItem())) return;
        int stage = stage(kills(player));
        if (stage > 0) event.setAmount(event.getAmount() * (1.0F + BONUS[stage - 1] / 100.0F));
    }

    private static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        sync(event.getPlayer());
    }

    private static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        sync(event.getPlayer());
    }

    private static void sync(PlayerEntity player) {
        if (player instanceof ServerPlayerEntity) PathNetwork.send((ServerPlayerEntity) player, kills(player), 0);
    }
}
