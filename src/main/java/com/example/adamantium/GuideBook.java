package com.example.adamantium;

import com.example.adamantium.guide.GuideItem;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraftforge.fml.RegistryObject;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.Hand;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;

/** Gives the guide on the first join. The text lives in guide/GuideScreen. */
public class GuideBook {
    private static final String MARK = "AdamantiumGuide";
    public static final RegistryObject<Item> BOOK = AdamantiumMod.ITEMS.register("guide",
            () -> new GuideItem(new Item.Properties().stacksTo(1).tab(AdamantiumMod.TAB)));

    public static void register() {
        MinecraftForge.EVENT_BUS.addListener(GuideBook::onLogin);
    }

    private static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        PlayerEntity player = event.getPlayer();

        // the old written books turn into the new guide
        IInventory inventory = player.inventory;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.getItem() == Items.WRITTEN_BOOK && stack.hasTag() && stack.getTag().getBoolean(MARK)) {
                inventory.setItem(i, new ItemStack(BOOK.get()));
            }
        }

        CompoundNBT data = player.getPersistentData();
        CompoundNBT saved = data.getCompound(PlayerEntity.PERSISTED_NBT_TAG);
        if (saved.getBoolean(MARK)) return;
        saved.putBoolean(MARK, true);
        data.put(PlayerEntity.PERSISTED_NBT_TAG, saved);

        ItemStack book = new ItemStack(BOOK.get());
        if (player.getMainHandItem().isEmpty()) {
            player.setItemInHand(Hand.MAIN_HAND, book);
        } else if (!player.inventory.add(book)) {
            player.drop(book, false);
        }
    }
}
