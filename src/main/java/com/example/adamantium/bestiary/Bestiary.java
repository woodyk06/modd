package com.example.adamantium.bestiary;

import com.example.adamantium.AdamantiumMod;
import com.example.adamantium.infection.InfectedMob;
import com.example.adamantium.path.PathNetwork;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.ForgeRegistries;

/** The bestiary journal: a persistent per-player discovery mask and the entries themselves. */
public final class Bestiary {
    /** Entry keys, in display order: custom creatures first, then the infected ones. */
    public static final String[] KEYS = {
            "dark_demon",
            "armored_beetle",
            "spider_eater",
            "fallen_champion",
            "cave_guardian",
            "adamantium_golem",
            "ancient_golem",
            "seal_warden",
            "forgotten_sentinel",
            "dark_bat",
            "demon_lord",
            "infected_zombie",
            "infected_skeleton",
            "infected_husk",
            "infected_drowned",
            "infected_stray",
            "infected_wither_skeleton",
            "infected_creeper",
            "infected_spider",
            "infected_enderman",
            "infected_slime",
            "infected_pillager",
            "infected_vindicator",
            "infected_evoker",
            "infected_witch",
            "infected_ravager",
            "infected_cow",
            "infected_pig",
            "infected_sheep",
            "infected_chicken",
            "infected_dragon"
    };
    public static final int ALL = (1 << KEYS.length) - 1;
    /** Boss entries, marked on the bestiary page and in its title. */
    private static final java.util.Set<String> BOSSES = new java.util.HashSet<>(java.util.Arrays.asList(
            "dark_demon", "fallen_champion", "cave_guardian", "adamantium_golem", "ancient_golem",
            "seal_warden", "forgotten_sentinel", "demon_lord"));
    private static final String TAG = "AdamantiumBestiary";
    private static final String BOOK_TAG = "AdamantiumBestiaryBook";
    private static final Map<String, Integer> INDEX = new HashMap<>();

    public static boolean isBoss(String key) {
        return BOSSES.contains(key);
    }

    public static final RegistryObject<Item> JOURNAL = AdamantiumMod.ITEMS.register("bestiary",
            () -> new BestiaryItem(new Item.Properties().stacksTo(1).tab(AdamantiumMod.TAB)));

    static {
        for (int i = 0; i < KEYS.length; i++) {
            INDEX.put(KEYS[i], i);
        }
    }

    private Bestiary() {
    }

    public static void register() {
        MinecraftForge.EVENT_BUS.addListener(Bestiary::onLogin);
        MinecraftForge.EVENT_BUS.addListener(Bestiary::onRespawn);
        MinecraftForge.EVENT_BUS.addListener(Bestiary::onLivingDeath);
        MinecraftForge.EVENT_BUS.addListener(Bestiary::onLivingHurt);
    }

    public static int mask(PlayerEntity player) {
        return player.getPersistentData().getCompound(PlayerEntity.PERSISTED_NBT_TAG).getInt(TAG) & ALL;
    }

    private static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity player = (ServerPlayerEntity) event.getPlayer();
        sync(player);
        giveJournal(player);
    }

    private static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getPlayer() instanceof ServerPlayerEntity) {
            sync((ServerPlayerEntity) event.getPlayer());
        }
    }

    private static void sync(ServerPlayerEntity player) {
        PathNetwork.sendBestiary(player, mask(player), -1);
    }

    private static void giveJournal(ServerPlayerEntity player) {
        CompoundNBT data = player.getPersistentData();
        CompoundNBT saved = data.getCompound(PlayerEntity.PERSISTED_NBT_TAG);
        if (saved.getBoolean(BOOK_TAG)) return;
        saved.putBoolean(BOOK_TAG, true);
        data.put(PlayerEntity.PERSISTED_NBT_TAG, saved);
        ItemStack book = new ItemStack(JOURNAL.get());
        if (!player.inventory.add(book)) player.drop(book, false);
    }

    private static void onLivingDeath(LivingDeathEvent event) {
        Entity killer = event.getSource().getEntity();
        if (killer instanceof ServerPlayerEntity) {
            discover((ServerPlayerEntity) killer, event.getEntityLiving());
        }
    }

    /** A creature is recorded the first time the player fights it, whether they strike or are struck. */
    private static void onLivingHurt(LivingHurtEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayerEntity) {
            discover((ServerPlayerEntity) event.getSource().getEntity(), event.getEntityLiving());
        }
        if (event.getEntityLiving() instanceof ServerPlayerEntity && event.getSource().getEntity() != null) {
            discover((ServerPlayerEntity) event.getEntityLiving(), event.getSource().getEntity());
        }
        // Infection hates fire: every infected creature takes half again as much fire damage.
        if (event.getEntityLiving() instanceof InfectedMob && event.getSource().isFire()) {
            event.setAmount(event.getAmount() * 1.5F);
        }
    }

    private static void discover(ServerPlayerEntity player, Entity creature) {
        ResourceLocation id = ForgeRegistries.ENTITIES.getKey(creature.getType());
        if (id == null || !AdamantiumMod.MOD_ID.equals(id.getNamespace())) return;
        Integer index = INDEX.get(id.getPath());
        if (index == null) return;
        int bit = 1 << index;
        int current = mask(player);
        if ((current & bit) != 0) return;
        int updated = current | bit;
        CompoundNBT data = player.getPersistentData();
        CompoundNBT saved = data.getCompound(PlayerEntity.PERSISTED_NBT_TAG);
        saved.putInt(TAG, updated);
        data.put(PlayerEntity.PERSISTED_NBT_TAG, saved);
        PathNetwork.sendBestiary(player, updated, index);
    }
}
