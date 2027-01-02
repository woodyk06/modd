package com.example.adamantium.path;

import com.example.adamantium.AdamantiumMod;
import com.example.adamantium.dark.DarkRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemModelsProperties;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Pull animation and zoom, the same way the vanilla bow has them. */
public class BowClient {
    public static void registerModel() {
        register(ArcherPath.BOW.get());
        register(DarkRegistry.BOW.get());
    }

    private static void register(Item bow) {
        ItemModelsProperties.register(bow, new ResourceLocation("pull"), (stack, world, entity) ->
                entity == null || entity.getUseItem() != stack ? 0.0F
                        : (stack.getUseDuration() - entity.getUseItemRemainingTicks()) / 20.0F);
        ItemModelsProperties.register(bow, new ResourceLocation("pulling"), (stack, world, entity) ->
                entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
    }

    private static boolean isArcherBow(Item item) {
        return item == ArcherPath.BOW.get() || item == DarkRegistry.BOW.get();
    }

    @Mod.EventBusSubscriber(modid = AdamantiumMod.MOD_ID, value = Dist.CLIENT)
    public static class Zoom {
        @SubscribeEvent
        public static void onFov(FOVUpdateEvent event) {
            if (!event.getEntity().isUsingItem() || !isArcherBow(event.getEntity().getUseItem().getItem())) {
                return;
            }
            float pull = Math.min(1.0F, event.getEntity().getTicksUsingItem() / 20.0F);
            event.setNewfov(event.getNewfov() * (1.0F - pull * pull * 0.15F));
        }
    }
}
