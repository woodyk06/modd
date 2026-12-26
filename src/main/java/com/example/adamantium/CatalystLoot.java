package com.example.adamantium;

import com.example.adamantium.perfect.PerfectRegistry;
import net.minecraft.loot.ItemLootEntry;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.conditions.RandomChance;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** A small chance to find the Ancient Catalyst in any vanilla chest. */
@Mod.EventBusSubscriber(modid = AdamantiumMod.MOD_ID)
public class CatalystLoot {
    @SubscribeEvent
    public static void onLoad(LootTableLoadEvent event) {
        if (event.getName().getNamespace().equals("minecraft") && event.getName().getPath().startsWith("chests/")) {
            event.getTable().addPool(LootPool.lootPool()
                    .add(ItemLootEntry.lootTableItem(PerfectRegistry.ANCIENT_CATALYST.get()))
                    .when(RandomChance.randomChance(0.04F))
                    .name("adamantium_catalyst")
                    .build());
        }
    }
}
