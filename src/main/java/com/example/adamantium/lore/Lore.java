package com.example.adamantium.lore;

import com.example.adamantium.AdamantiumMod;
import com.example.adamantium.path.PathNetwork;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** Progress of the lost civilisation: which records each player has read. */
public class Lore {
    public static final int RECORDS = 10;
    /** Bit of the closing entry of the chronicle, unlocked by defeating the Demon Lord. */
    public static final int FINALE = RECORDS * 3;
    /** Bits 0..29 are the records of the three factions, bit 30 is the closing entry. */
    public static final int ALL = Integer.MAX_VALUE;
    private static final String TAG = "AdamantiumChronicle";

    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, AdamantiumMod.MOD_ID);
    public static final RegistryObject<SoundEvent> DISCOVER = SOUNDS.register("lore.discover",
            () -> new SoundEvent(new ResourceLocation(AdamantiumMod.MOD_ID, "lore.discover")));

    public static final RegistryObject<Item> WARRIOR_RECORD = record("record_warriors", 0);
    public static final RegistryObject<Item> KEEPER_RECORD = record("record_keepers", 1);
    public static final RegistryObject<Item> FACELESS_RECORD = record("record_faceless", 2);
    public static final RegistryObject<Item> CHRONICLE = AdamantiumMod.ITEMS.register("chronicle",
            () -> new ChronicleItem(new Item.Properties().stacksTo(1).tab(AdamantiumMod.TAB)));

    private static RegistryObject<Item> record(String name, int faction) {
        return AdamantiumMod.ITEMS.register(name,
                () -> new RecordItem(faction, new Item.Properties().tab(AdamantiumMod.TAB)));
    }

    public static void register(IEventBus bus) {
        SOUNDS.register(bus);
        MinecraftForge.EVENT_BUS.addListener(Lore::onLogin);
        MinecraftForge.EVENT_BUS.addListener(Lore::onRespawn);
    }

    /** Bit number faction * 10 + index is set for every record that was read. */
    private static int mask(PlayerEntity player) {
        return player.getPersistentData().getCompound(PlayerEntity.PERSISTED_NBT_TAG).getInt(TAG);
    }

    private static void saveMask(ServerPlayerEntity player, int mask) {
        CompoundNBT data = player.getPersistentData();
        CompoundNBT saved = data.getCompound(PlayerEntity.PERSISTED_NBT_TAG);
        saved.putInt(TAG, mask);
        data.put(PlayerEntity.PERSISTED_NBT_TAG, saved);
    }

    /** Opens the next unread record of the faction. Returns false if there is nothing left to learn. */
    static boolean discover(ServerPlayerEntity player, int faction) {
        int mask = mask(player);
        for (int index = 0; index < RECORDS; index++) {
            int bit = 1 << (faction * RECORDS + index);
            if ((mask & bit) != 0) continue;
            saveMask(player, mask | bit);
            giveChronicle(player);
            player.level.playSound(null, player.blockPosition(), DISCOVER.get(), SoundCategory.PLAYERS, 0.7F, 1.0F);
            PathNetwork.sendLore(player, mask | bit, faction * RECORDS + index);
            return true;
        }
        player.displayClientMessage(new TranslationTextComponent("lore.adamantium.complete"), true);
        return false;
    }

    /** Unlocks the closing entry of the chronicle for everyone who stood against the Demon Lord. */
    public static void discoverFinale(ServerPlayerEntity player) {
        int mask = mask(player);
        int bit = 1 << FINALE;
        if ((mask & bit) != 0) return;
        saveMask(player, mask | bit);
        giveChronicle(player);
        player.level.playSound(null, player.blockPosition(), DISCOVER.get(), SoundCategory.PLAYERS, 0.9F, 0.7F);
        PathNetwork.sendLore(player, mask | bit, FINALE);
    }

    private static void giveChronicle(PlayerEntity player) {
        for (int i = 0; i < player.inventory.getContainerSize(); i++) {
            if (player.inventory.getItem(i).getItem() == CHRONICLE.get()) return;
        }
        ItemStack book = new ItemStack(CHRONICLE.get());
        if (!player.inventory.add(book)) player.drop(book, false);
    }

    private static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        sync(event.getPlayer());
    }

    private static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        sync(event.getPlayer());
    }

    private static void sync(PlayerEntity player) {
        if (player instanceof ServerPlayerEntity) PathNetwork.sendLore((ServerPlayerEntity) player, mask(player), -1);
    }
}
