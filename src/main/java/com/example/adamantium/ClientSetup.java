package com.example.adamantium;

import com.example.adamantium.golem.AncientGolemRenderer;
import com.example.adamantium.golem.ForgottenSentinelRenderer;
import com.example.adamantium.golem.GolemRegistry;
import com.example.adamantium.golem.GolemRenderer;
import com.example.adamantium.golem.SealWardenRenderer;
import com.example.adamantium.smeltery.SmelterScreen;
import com.example.adamantium.smeltery.SmelteryRegistry;
import com.example.adamantium.path.StormKeys;
import com.example.adamantium.creature.ChampionRenderer;
import com.example.adamantium.creature.CreatureRegistry;
import com.example.adamantium.creature.CreatureRenderer;
import com.example.adamantium.demonlord.DarkBatRenderer;
import com.example.adamantium.dragon.DragonIncubatorRegistry;
import com.example.adamantium.dragon.DragonIncubatorScreen;
import com.example.adamantium.dragon.DragonInventoryScreen;
import com.example.adamantium.dragon.DragonKeys;
import com.example.adamantium.dragon.InfectedDragonRenderer;
import com.example.adamantium.dragon.InfectedDragonRegistry;
import com.example.adamantium.dragon.FireDragonRenderer;
import com.example.adamantium.dragon.FireDragonRegistry;
import com.example.adamantium.dragon.IceDragonRenderer;
import com.example.adamantium.dragon.IceDragonRegistry;
import com.example.adamantium.dragon.LegendaryDragonRenderer;
import com.example.adamantium.dragon.LegendaryDragonRegistry;
import com.example.adamantium.dragon.PoisonDragonRenderer;
import com.example.adamantium.dragon.PoisonDragonRegistry;
import com.example.adamantium.demonlord.DemonLordRegistry;
import com.example.adamantium.demonlord.DemonLordRenderer;
import com.example.adamantium.infection.InfectionRegistry;
import com.example.adamantium.infection.InfectedCreeperRenderer;
import com.example.adamantium.infection.InfectedSkeletonRenderer;
import com.example.adamantium.infection.InfectedSpiderRenderer;
import com.example.adamantium.infection.InfectedZombieRenderer;
import com.example.adamantium.infection.InfectedHuskRenderer;
import com.example.adamantium.infection.InfectedDrownedRenderer;
import com.example.adamantium.infection.InfectedStrayRenderer;
import com.example.adamantium.infection.InfectedWitherSkeletonRenderer;
import com.example.adamantium.infection.InfectedPillagerRenderer;
import com.example.adamantium.infection.InfectedVindicatorRenderer;
import com.example.adamantium.infection.InfectedEvokerRenderer;
import com.example.adamantium.infection.InfectedWitchRenderer;
import com.example.adamantium.infection.InfectedRavagerRenderer;
import com.example.adamantium.infection.InfectedSlimeRenderer;
import com.example.adamantium.infection.InfectedEndermanRenderer;
import com.example.adamantium.infection.InfectedCowRenderer;
import com.example.adamantium.infection.InfectedPigRenderer;
import com.example.adamantium.infection.InfectedSheepRenderer;
import com.example.adamantium.infection.InfectedChickenRenderer;
import com.example.adamantium.path.BowClient;
import net.minecraft.client.gui.ScreenManager;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderTypeLookup;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = AdamantiumMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(BowClient::registerModel);
        event.enqueueWork(() -> ClientRegistry.registerKeyBinding(StormKeys.STORM));
        event.enqueueWork(() -> ClientRegistry.registerKeyBinding(DragonKeys.DOWN));
        event.enqueueWork(() -> ClientRegistry.registerKeyBinding(DragonKeys.BREATH));
        event.enqueueWork(() -> ScreenManager.register(BigCraft.CONTAINER.get(), BigScreen::new));
        event.enqueueWork(() -> ScreenManager.register(SmelteryRegistry.CONTAINER.get(), SmelterScreen::new));
        event.enqueueWork(() -> ScreenManager.register(InfectedDragonRegistry.DRAGON_INVENTORY_CONTAINER.get(), DragonInventoryScreen::new));
        event.enqueueWork(() -> ScreenManager.register(DragonIncubatorRegistry.CONTAINER.get(), DragonIncubatorScreen::new));
        // crystal clusters use an alpha-cutout texture, so they must not render on the solid layer
        event.enqueueWork(() -> RenderTypeLookup.setRenderLayer(GolemRegistry.CRYSTAL.get(), RenderType.cutout()));
        event.enqueueWork(() -> RenderTypeLookup.setRenderLayer(AdamantiumMod.INFECTED_GRASS.get(), RenderType.cutout()));
        event.enqueueWork(() -> RenderTypeLookup.setRenderLayer(AdamantiumMod.INFECTED_SAPLING.get(), RenderType.cutout()));
        event.enqueueWork(() -> RenderTypeLookup.setRenderLayer(AdamantiumMod.INFECTED_VINES.get(), RenderType.cutout()));
        event.enqueueWork(() -> RenderTypeLookup.setRenderLayer(AdamantiumMod.INFECTED_PORTAL.get(), RenderType.translucent()));
        event.enqueueWork(() -> RenderTypeLookup.setRenderLayer(AdamantiumMod.DARK_DOOR.get(), RenderType.cutout()));
        for (InfectedWoodRegistry.WoodSet set : InfectedWoodRegistry.sets()) {
            if (set.leaves != null) {
                event.enqueueWork(() -> RenderTypeLookup.setRenderLayer(set.leaves.get(), RenderType.cutoutMipped()));
            }
        }
        RenderingRegistry.registerEntityRenderingHandler(Demon.TYPE.get(), DemonRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(CreatureRegistry.BEETLE.get(),
                manager -> new CreatureRenderer<>(manager, "armored_beetle", false));
        RenderingRegistry.registerEntityRenderingHandler(CreatureRegistry.EATER.get(),
                manager -> new CreatureRenderer<>(manager, "spider_eater", true));
        RenderingRegistry.registerEntityRenderingHandler(GolemRegistry.GOLEM.get(),
                manager -> new GolemRenderer<>(manager, "adamantium_golem", 1.1F));
        RenderingRegistry.registerEntityRenderingHandler(GolemRegistry.GUARDIAN.get(),
                manager -> new GolemRenderer<>(manager, "cave_guardian", 0.95F));
        RenderingRegistry.registerEntityRenderingHandler(GolemRegistry.WARDEN.get(),
                manager -> new SealWardenRenderer(manager));
        RenderingRegistry.registerEntityRenderingHandler(GolemRegistry.SENTINEL.get(),
                manager -> new ForgottenSentinelRenderer(manager));
        RenderingRegistry.registerEntityRenderingHandler(GolemRegistry.ANCIENT.get(),
                manager -> new AncientGolemRenderer(manager));
        RenderingRegistry.registerEntityRenderingHandler(CreatureRegistry.CHAMPION.get(), ChampionRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(DemonLordRegistry.LORD.get(), DemonLordRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(InfectedDragonRegistry.DRAGON.get(), InfectedDragonRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(FireDragonRegistry.DRAGON.get(), FireDragonRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(IceDragonRegistry.DRAGON.get(), IceDragonRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(LegendaryDragonRegistry.DRAGON.get(), LegendaryDragonRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(PoisonDragonRegistry.DRAGON.get(), PoisonDragonRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(DemonLordRegistry.BAT.get(), DarkBatRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(InfectionRegistry.INFECTED_ZOMBIE.get(),
                InfectedZombieRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(InfectionRegistry.INFECTED_SKELETON.get(),
                InfectedSkeletonRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(InfectionRegistry.INFECTED_CREEPER.get(),
                InfectedCreeperRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(InfectionRegistry.INFECTED_SPIDER.get(),
                InfectedSpiderRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(InfectionRegistry.INFECTED_HUSK.get(),
                InfectedHuskRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(InfectionRegistry.INFECTED_DROWNED.get(),
                InfectedDrownedRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(InfectionRegistry.INFECTED_STRAY.get(),
                InfectedStrayRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(InfectionRegistry.INFECTED_WITHER_SKELETON.get(),
                InfectedWitherSkeletonRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(InfectionRegistry.INFECTED_PILLAGER.get(),
                InfectedPillagerRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(InfectionRegistry.INFECTED_VINDICATOR.get(),
                InfectedVindicatorRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(InfectionRegistry.INFECTED_EVOKER.get(),
                InfectedEvokerRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(InfectionRegistry.INFECTED_WITCH.get(),
                InfectedWitchRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(InfectionRegistry.INFECTED_RAVAGER.get(),
                InfectedRavagerRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(InfectionRegistry.INFECTED_SLIME.get(),
                InfectedSlimeRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(InfectionRegistry.INFECTED_ENDERMAN.get(),
                InfectedEndermanRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(InfectionRegistry.INFECTED_COW.get(),
                InfectedCowRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(InfectionRegistry.INFECTED_PIG.get(),
                InfectedPigRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(InfectionRegistry.INFECTED_SHEEP.get(),
                InfectedSheepRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(InfectionRegistry.INFECTED_CHICKEN.get(),
                InfectedChickenRenderer::new);
    }
}
