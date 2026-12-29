package com.example.adamantium.demonlord;

import com.example.adamantium.AdamantiumMod;
import com.example.adamantium.artifact.ArtifactItem;
import com.example.adamantium.golem.GolemEggItem;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.advancements.Advancement;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Rarity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.WorldGenRegistries;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.GenerationStage;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.NoFeatureConfig;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class DemonLordRegistry {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITIES, AdamantiumMod.MOD_ID);
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, AdamantiumMod.MOD_ID);
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(ForgeRegistries.FEATURES, AdamantiumMod.MOD_ID);

    public static final RegistryObject<EntityType<DemonLordEntity>> LORD = ENTITIES.register("demon_lord",
            () -> EntityType.Builder.of(DemonLordEntity::new, EntityClassification.MONSTER)
                    .sized(0.9F, 2.4F).fireImmune().clientTrackingRange(10).build("adamantium:demon_lord"));
    public static final RegistryObject<EntityType<DarkBatEntity>> BAT = ENTITIES.register("dark_bat",
            () -> EntityType.Builder.of(DarkBatEntity::new, EntityClassification.MONSTER)
                    .sized(0.9F, 0.9F).fireImmune().clientTrackingRange(8).build("adamantium:dark_bat"));

    // order: ambient, emerge, hurt, death, attack
    public static final List<RegistryObject<SoundEvent>> LORD_SOUNDS =
            sounds("demon_lord", new String[] {"ambient", "emerge", "hurt", "death", "attack"});
    // order: ambient, hurt, death
    public static final List<RegistryObject<SoundEvent>> BAT_SOUNDS =
            sounds("dark_bat", new String[] {"ambient", "hurt", "death"});

    public static final RegistryObject<Item> LORD_EGG = AdamantiumMod.ITEMS.register("demon_lord_spawn_egg",
            () -> new GolemEggItem(LORD, new Item.Properties().tab(AdamantiumMod.TAB)));
    public static final RegistryObject<Item> BAT_EGG = AdamantiumMod.ITEMS.register("dark_bat_spawn_egg",
            () -> new GolemEggItem(BAT, new Item.Properties().tab(AdamantiumMod.TAB)));
    /** Artifact of the Demon Lord: +2 purple hearts while placed in an artifact slot. */
    public static final RegistryObject<Item> CROWN = AdamantiumMod.ITEMS.register("demon_lord_crown",
            () -> new ArtifactItem(new Item.Properties().tab(AdamantiumMod.TAB).stacksTo(1).rarity(Rarity.EPIC),
                    "artifact.adamantium.crown.tooltip"));
    /** The still-smouldering heart of the Lord: +1 purple heart while placed in an artifact slot. */
    public static final RegistryObject<Item> HEART = AdamantiumMod.ITEMS.register("demon_heart",
            () -> new ArtifactItem(new Item.Properties().tab(AdamantiumMod.TAB).stacksTo(1).rarity(Rarity.RARE).fireResistant(),
                    "artifact.adamantium.demon_heart.tooltip"));

    private static final ResourceLocation ARENA_ADVANCEMENT =
            new ResourceLocation(AdamantiumMod.MOD_ID, "demonlord/arena");
    /** Radius and count of the obelisk ring around the arena, matching the landmark built by the feature. */
    private static final double OBELISK_RING = DemonLordDungeonFeature.OBELISK_RING;
    private static final int OBELISKS = DemonLordDungeonFeature.OBELISKS;

    public static final RegistryObject<DemonLordDungeonFeature> ARENA =
            FEATURES.register("demon_lord_arena", DemonLordDungeonFeature::new);

    private static ConfiguredFeature<?, ?> configuredArena;

    private static List<RegistryObject<SoundEvent>> sounds(String mob, String[] kinds) {
        List<RegistryObject<SoundEvent>> list = new ArrayList<>();
        for (String kind : kinds) {
            String id = "entity." + mob + "." + kind;
            list.add(SOUNDS.register(id, () -> new SoundEvent(new ResourceLocation(AdamantiumMod.MOD_ID, id))));
        }
        return list;
    }

    public static void register(IEventBus bus) {
        ENTITIES.register(bus);
        SOUNDS.register(bus);
        FEATURES.register(bus);
        bus.addListener(DemonLordRegistry::attributes);
        bus.addListener(DemonLordRegistry::setup);
        MinecraftForge.EVENT_BUS.addListener(DemonLordRegistry::biomes);
        MinecraftForge.EVENT_BUS.addListener(DemonLordRegistry::commands);
        MinecraftForge.EVENT_BUS.addListener(DemonLordRegistry::playerTick);
    }

    /**
     * Once a second, for each recorded arena near a player: unlocks the "find the arena" advancement
     * and keeps a faint halo of purple fire dancing over the eight obelisks around the arena.
     */
    private static void playerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        PlayerEntity player = event.player;
        if (!(player instanceof ServerPlayerEntity) || player.tickCount % 20 != 0) return;
        ServerPlayerEntity sp = (ServerPlayerEntity) player;
        ServerWorld world = sp.getLevel();
        for (BlockPos arena : DemonArenaData.get(world).getArenas()) {
            double dx = arena.getX() + 0.5D - sp.getX();
            double dz = arena.getZ() + 0.5D - sp.getZ();
            if (dx * dx + dz * dz > 96.0D * 96.0D) continue;
            if (Math.abs(dx) <= 20.0D && Math.abs(dz) <= 20.0D && Math.abs(arena.getY() - sp.getY()) <= 16.0D) {
                awardArena(sp);
            }
            for (int i = 0; i < OBELISKS; i++) {
                double angle = Math.toRadians(22.5D + i * 45.0D);
                int bx = (int) Math.floor(arena.getX() + 0.5D + Math.cos(angle) * OBELISK_RING);
                int bz = (int) Math.floor(arena.getZ() + 0.5D + Math.sin(angle) * OBELISK_RING);
                // only an obelisk that is really there gets the halo: arenas built before the obelisks existed stay bare
                int topY = obeliskTop(world, bx, bz, arena.getY());
                if (topY == Integer.MIN_VALUE) continue;
                double px = bx + 0.5D;
                double pz = bz + 0.5D;
                double py = topY + 0.9D;
                world.sendParticles(sp, new RedstoneParticleData(0.72F, 0.2F, 1.0F, 1.5F), true,
                        px, py, pz, 2, 0.12D, 1.3D, 0.12D, 0.01D);
                if (i % 2 == 0) {
                    world.sendParticles(sp, ParticleTypes.PORTAL, true, px, py, pz, 2, 0.2D, 1.0D, 0.2D, 0.1D);
                }
            }
        }
    }

    /** Y of the crying obsidian tip of an obelisk at this column, or MIN_VALUE if there is none. */
    private static int obeliskTop(ServerWorld world, int x, int z, int arenaY) {
        BlockPos.Mutable pos = new BlockPos.Mutable(x, arenaY + 26, z);
        for (int dy = 0; dy <= 30; dy++) {
            if (world.getBlockState(pos).getBlock() == Blocks.CRYING_OBSIDIAN) return pos.getY();
            pos.move(0, -1, 0);
        }
        return Integer.MIN_VALUE;
    }

    private static void awardArena(ServerPlayerEntity player) {
        Advancement advancement = player.getLevel().getServer().getAdvancements().getAdvancement(ARENA_ADVANCEMENT);
        if (advancement == null) return;
        if (!player.getAdvancements().getOrStartProgress(advancement).isDone()) {
            player.getAdvancements().award(advancement, "found");
        }
    }

    private static void commands(RegisterCommandsEvent event) {
        DemonArenaCommand.register(event.getDispatcher());
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(LORD.get(), DemonLordEntity.createAttributes().build());
        event.put(BAT.get(), DarkBatEntity.createAttributes().build());
    }

    private static void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> configuredArena = Registry.register(WorldGenRegistries.CONFIGURED_FEATURE,
                new ResourceLocation(AdamantiumMod.MOD_ID, "demon_lord_arena"),
                ARENA.get().configured(NoFeatureConfig.INSTANCE)));
    }

    /** The arena is the rarest structure of the mod: rarer than the golem dungeon and the ruins. */
    private static void biomes(BiomeLoadingEvent event) {
        Biome.Category category = event.getCategory();
        if (category == Biome.Category.NETHER || category == Biome.Category.THEEND
                || category == Biome.Category.MUSHROOM || category == Biome.Category.OCEAN
                || category == Biome.Category.RIVER || configuredArena == null) {
            return;
        }
        event.getGeneration().addFeature(GenerationStage.Decoration.SURFACE_STRUCTURES, configuredArena);
    }
}
