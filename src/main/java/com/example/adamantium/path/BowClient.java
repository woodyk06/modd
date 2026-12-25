package com.example.adamantium.path;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.item.ItemModelsProperties;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Pull animation and zoom, the same way the vanilla bow has them. */
public class BowClient {
    public static void registerModel() {
        ItemModelsProperties.register(ArcherPath.BOW.get(), new ResourceLocation("pull"), (stack, world, entity) ->
                entity == null || entity.getUseItem() != stack ? 0.0F
                        : (stack.getUseDuration() - entity.getUseItemRemainingTicks()) / 20.0F);
        ItemModelsProperties.register(ArcherPath.BOW.get(), new ResourceLocation("pulling"), (stack, world, entity) ->
                entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
    }

    @Mod.EventBusSubscriber(modid = AdamantiumMod.MOD_ID, value = Dist.CLIENT)
    public static class Zoom {
        @SubscribeEvent
        public static void onFov(FOVUpdateEvent event) {
            if (!event.getEntity().isUsingItem() || event.getEntity().getUseItem().getItem() != ArcherPath.BOW.get()) {
                return;
            }
            float pull = Math.min(1.0F, event.getEntity().getTicksUsingItem() / 20.0F);
            event.setNewfov(event.getNewfov() * (1.0F - pull * pull * 0.15F));
        }
    }
}
