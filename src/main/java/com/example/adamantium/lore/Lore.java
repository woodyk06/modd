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
    /** Number of record bits: ten records for each of the three factions. */
    public static final int RECORD_BITS = RECORDS * 3;
    /** Mask with every record bit set. The closing entry opens once all of them are read. */
    public static final int ALL = (1 << RECORD_BITS) - 1;
    /** Pseudo-index of the closing entry of the chronicle: never stored as a bit, shown once ALL is read. */
    public static final int FINALE = RECORD_BITS;
    private static final String TAG = "AdamantiumChronicle";

    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, AdamantiumMod.MOD_ID);
    public static final RegistryObject<SoundEvent> DISCOVER = SOUNDS.register("lore.discover",
            () -> new SoundEvent(new ResourceLocation(AdamantiumMod.MOD_ID, "lore.discover")));
    public static final RegistryObject<SoundEvent> ECHO = SOUNDS.register("lore.echo",
            () -> new SoundEvent(new ResourceLocation(AdamantiumMod.MOD_ID, "lore.echo")));

    public static final RegistryObject<Item> WARRIOR_RECORD = record("record_warriors", 0);
    public static final RegistryObject<Item> KEEPER_RECORD = record("record_keepers", 1);
    public static final RegistryObject<Item> FACELESS_RECORD = record("record_faceless", 2);
    public static final RegistryObject<Item> CHRONICLE = AdamantiumMod.ITEMS.register("chronicle",
            () -> new ChronicleItem(new Item.Properties().stacksTo(1).tab(AdamantiumMod.TAB)));

    /** Key parts: index matches the faction (0 warriors, 1 keepers, 2 faceless). */
    public static final RegistryObject<Item>[] KEY_PARTS = new RegistryObject[] {
            AdamantiumMod.ITEMS.register("key_part_warriors",
                    () -> new Item(new Item.Properties().stacksTo(1).tab(AdamantiumMod.TAB))),
            AdamantiumMod.ITEMS.register("key_part_keepers",
                    () -> new Item(new Item.Properties().stacksTo(1).tab(AdamantiumMod.TAB))),
            AdamantiumMod.ITEMS.register("key_part_faceless",
                    () -> new Item(new Item.Properties().stacksTo(1).tab(AdamantiumMod.TAB)))
    };
    public static final RegistryObject<Item> KEY = AdamantiumMod.ITEMS.register("key_of_three_parts",
            () -> new Item(new Item.Properties().stacksTo(1).tab(AdamantiumMod.TAB)));
    public static final RegistryObject<net.minecraft.block.Block> SEALED_PASSAGE =
            AdamantiumMod.BLOCKS.register("sealed_passage", SealedPassageBlock::new);
    public static final RegistryObject<Item> SEALED_PASSAGE_ITEM = AdamantiumMod.ITEMS.register("sealed_passage",
            () -> new net.minecraft.item.BlockItem(SEALED_PASSAGE.get(),
                    new Item.Properties().tab(AdamantiumMod.TAB)));
    /**
     * The walls, floor and roof of the sealed passage: like bedrock they have hardness -1 and can never be
     * broken or blown up, in survival or in creative. Only the sealed passage gate answers to the key.
     */
    public static final RegistryObject<net.minecraft.block.Block> SEALED_STONE =
            AdamantiumMod.BLOCKS.register("sealed_stone", () -> new net.minecraft.block.Block(
                    net.minecraft.block.AbstractBlock.Properties.of(net.minecraft.block.material.Material.STONE)
                            .strength(-1.0F, 3600000.0F)
                            .sound(net.minecraft.block.SoundType.STONE)));
    public static final RegistryObject<Item> SEALED_STONE_ITEM = AdamantiumMod.ITEMS.register("sealed_stone",
            () -> new net.minecraft.item.BlockItem(SEALED_STONE.get(), new Item.Properties().tab(AdamantiumMod.TAB)));
    /** Cold amber lamps lighting the passage; unbreakable as well. */
    public static final RegistryObject<net.minecraft.block.Block> SEALED_LAMP =
            AdamantiumMod.BLOCKS.register("sealed_lamp", () -> new net.minecraft.block.Block(
                    net.minecraft.block.AbstractBlock.Properties.of(net.minecraft.block.material.Material.STONE)
                            .strength(-1.0F, 3600000.0F)
                            .lightLevel(state -> 12)
                            .sound(net.minecraft.block.SoundType.STONE)));
    public static final RegistryObject<Item> SEALED_LAMP_ITEM = AdamantiumMod.ITEMS.register("sealed_lamp",
            () -> new net.minecraft.item.BlockItem(SEALED_LAMP.get(), new Item.Properties().tab(AdamantiumMod.TAB)));
    /** The story hook of the passage: the Seal Warden's stone tablet, always dropped by him. */
    public static final RegistryObject<Item> SEALED_TABLET = AdamantiumMod.ITEMS.register("sealed_tablet",
            () -> new SealedTabletItem(new Item.Properties().stacksTo(1).tab(AdamantiumMod.TAB)
                    .rarity(net.minecraft.item.Rarity.UNCOMMON)));
    /**
     * Blocks of the Old City beyond the Seal Warden's hall: weathered grey-blue stone, its bricks
     * and its cold pale lamps. Like the sealed passage they can never be broken, even in creative.
     */
    public static final RegistryObject<net.minecraft.block.Block> OLD_CITY_STONE =
            AdamantiumMod.BLOCKS.register("old_city_stone", () -> oldCityBlock(0));
    public static final RegistryObject<Item> OLD_CITY_STONE_ITEM = AdamantiumMod.ITEMS.register("old_city_stone",
            () -> new net.minecraft.item.BlockItem(OLD_CITY_STONE.get(),
                    new Item.Properties().tab(AdamantiumMod.TAB)));
    public static final RegistryObject<net.minecraft.block.Block> OLD_CITY_BRICKS =
            AdamantiumMod.BLOCKS.register("old_city_bricks", () -> oldCityBlock(0));
    public static final RegistryObject<Item> OLD_CITY_BRICKS_ITEM = AdamantiumMod.ITEMS.register("old_city_bricks",
            () -> new net.minecraft.item.BlockItem(OLD_CITY_BRICKS.get(),
                    new Item.Properties().tab(AdamantiumMod.TAB)));
    public static final RegistryObject<net.minecraft.block.Block> OLD_CITY_LAMP =
            AdamantiumMod.BLOCKS.register("old_city_lamp", () -> oldCityBlock(13));
    public static final RegistryObject<Item> OLD_CITY_LAMP_ITEM = AdamantiumMod.ITEMS.register("old_city_lamp",
            () -> new net.minecraft.item.BlockItem(OLD_CITY_LAMP.get(),
                    new Item.Properties().tab(AdamantiumMod.TAB)));
    /** The Forgotten Sentinel's tablet: another line of the old city's story, always dropped by him. */
    public static final RegistryObject<Item> OLD_CITY_TABLET = AdamantiumMod.ITEMS.register("old_city_tablet",
            () -> new SealedTabletItem(new Item.Properties().stacksTo(1).tab(AdamantiumMod.TAB)
                    .rarity(net.minecraft.item.Rarity.UNCOMMON), "item.adamantium.old_city_tablet.tooltip"));
    /** The Sentinel's unique trophy: a seal of the Old City that no other creature carries. */
    public static final RegistryObject<Item> SENTINEL_SIGIL = AdamantiumMod.ITEMS.register("sentinel_sigil",
            () -> new Item(new Item.Properties().tab(AdamantiumMod.TAB)
                    .rarity(net.minecraft.item.Rarity.RARE).fireResistant()));

    private static net.minecraft.block.Block oldCityBlock(int light) {
        return new net.minecraft.block.Block(
                net.minecraft.block.AbstractBlock.Properties.of(net.minecraft.block.material.Material.STONE)
                        .strength(-1.0F, 3600000.0F)
                        .lightLevel(state -> light)
                        .sound(net.minecraft.block.SoundType.STONE));
    }
    /** Persistent bit per faction: set once that faction's key part has been handed out. */
    private static final String KEY_TAG = "AdamantiumKeyParts";

    private static RegistryObject<Item> record(String name, int faction) {
        return AdamantiumMod.ITEMS.register(name,
                () -> new RecordItem(faction, new Item.Properties().tab(AdamantiumMod.TAB)));
    }

    public static void register(IEventBus bus) {
        SOUNDS.register(bus);
        MinecraftForge.EVENT_BUS.addListener(Lore::onLogin);
        MinecraftForge.EVENT_BUS.addListener(Lore::onRespawn);
        MinecraftForge.EVENT_BUS.addListener(Lore::onLivingDeath);
    }

    private static final ResourceLocation OLD_CITY_ADVANCEMENT =
            new ResourceLocation(AdamantiumMod.MOD_ID, "lore/old_city");

    /** The Old City advancement is earned by the player who brings down its Forgotten Sentinel. */
    private static void onLivingDeath(net.minecraftforge.event.entity.living.LivingDeathEvent event) {
        if (!(event.getEntityLiving() instanceof com.example.adamantium.golem.ForgottenSentinelEntity)) return;
        if (!(event.getSource().getEntity() instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity player = (ServerPlayerEntity) event.getSource().getEntity();
        net.minecraft.advancements.Advancement advancement =
                player.getLevel().getServer().getAdvancements().getAdvancement(OLD_CITY_ADVANCEMENT);
        if (advancement == null) return;
        if (!player.getAdvancements().getOrStartProgress(advancement).isDone()) {
            player.getAdvancements().award(advancement, "sentinel");
        }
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
            int newMask = mask | bit;
            saveMask(player, newMask);
            giveChronicle(player);
            int factionMask = ((1 << RECORDS) - 1) << (faction * RECORDS);
            if ((newMask & factionMask) == factionMask && (mask & factionMask) != factionMask) {
                giveKeyPart(player, faction);
            }
            // The record that completes all three chronicles opens the closing entry instead of a regular page.
            boolean completes = (newMask & ALL) == ALL && (mask & ALL) != ALL;
            int found = completes ? FINALE : faction * RECORDS + index;
            player.level.playSound(null, player.blockPosition(), DISCOVER.get(), SoundCategory.PLAYERS,
                    completes ? 0.9F : 0.7F, completes ? 0.7F : 1.0F);
            PathNetwork.sendLore(player, newMask & ALL, found);
            // Every freshly opened record is followed by the echo of its narrator.
            PathNetwork.sendEcho(player, faction, found);
            return true;
        }
        player.displayClientMessage(new TranslationTextComponent("lore.adamantium.complete"), true);
        return false;
    }

    private static void giveChronicle(PlayerEntity player) {
        for (int i = 0; i < player.inventory.getContainerSize(); i++) {
            if (player.inventory.getItem(i).getItem() == CHRONICLE.get()) return;
        }
        ItemStack book = new ItemStack(CHRONICLE.get());
        if (!player.inventory.add(book)) player.drop(book, false);
    }

    /**
     * Hands out the faction's key part the first time its chronicle is completed.
     * The granted bit is stored in the player's persistent data, so the part is never duplicated
     * even if the item is later lost. If the player already carries one, only the bit is set.
     */
    private static void giveKeyPart(ServerPlayerEntity player, int faction) {
        CompoundNBT data = player.getPersistentData();
        CompoundNBT saved = data.getCompound(PlayerEntity.PERSISTED_NBT_TAG);
        int granted = saved.getInt(KEY_TAG);
        if ((granted & (1 << faction)) != 0) return;
        saved.putInt(KEY_TAG, granted | (1 << faction));
        data.put(PlayerEntity.PERSISTED_NBT_TAG, saved);
        Item part = KEY_PARTS[faction].get();
        boolean owned = false;
        for (int i = 0; i < player.inventory.getContainerSize(); i++) {
            if (player.inventory.getItem(i).getItem() == part) {
                owned = true;
                break;
            }
        }
        if (!owned) {
            ItemStack stack = new ItemStack(part);
            if (!player.inventory.add(stack)) player.drop(stack, false);
        }
        player.displayClientMessage(new TranslationTextComponent("lore.adamantium.key_part." + faction), true);
    }

    private static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        sync(event.getPlayer());
    }

    private static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        sync(event.getPlayer());
    }

    private static void sync(PlayerEntity player) {
        if (player instanceof ServerPlayerEntity) {
            PathNetwork.sendLore((ServerPlayerEntity) player, mask(player) & ALL, -1);
        }
    }
}
