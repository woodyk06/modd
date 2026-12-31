package com.example.adamantium;

import com.example.adamantium.infection.InfectionRegistry;
import java.util.Optional;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityClassification;
import net.minecraft.item.FlintAndSteelItem;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.Direction.Axis;
import net.minecraft.util.RegistryKey;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeAmbience;
import net.minecraft.world.biome.BiomeGenerationSettings;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.biome.MobSpawnInfo.Spawners;
import net.minecraft.world.biome.MoodSoundAmbience;
import net.minecraft.world.biome.ParticleEffectAmbience;
import net.minecraft.world.biome.SoundAdditionsAmbience;
import net.minecraft.world.gen.surfacebuilders.ConfiguredSurfaceBuilder;
import net.minecraft.world.gen.surfacebuilders.SurfaceBuilder;
import net.minecraft.world.gen.surfacebuilders.SurfaceBuilderConfig;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** Infected Wastes dimension: biome registration, portal ignition and shared lookups. */
public final class InfectedDimension {
    public static final ResourceLocation ID = new ResourceLocation(AdamantiumMod.MOD_ID, "infected_wastes");
    public static final RegistryKey<World> DIMENSION = RegistryKey.create(Registry.DIMENSION_REGISTRY, ID);
    /** The wastes are finite: 1000 x 1000 blocks centered on the origin. */
    public static final double WORLD_SIZE = 1000.0D;

    public static final DeferredRegister<Biome> BIOMES =
            DeferredRegister.create(ForgeRegistries.BIOMES, AdamantiumMod.MOD_ID);
    public static final RegistryObject<Biome> BIOME = BIOMES.register("infected_wastes", InfectedDimension::makeBiome);

    private InfectedDimension() {
    }

    public static void register(IEventBus bus) {
        BIOMES.register(bus);
        Registry.register(Registry.CHUNK_GENERATOR, ID, InfectedWastesChunkGenerator.CODEC);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(InfectedDimension.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.example.adamantium.dragon.InfectedDragonSpawn.class);
        if (com.example.adamantium.dragon.DragonGrowthDemo.ENABLED) {
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.example.adamantium.dragon.DragonGrowthDemo.class);
        }
    }

    /** Returns the world an infected portal leads to: overworld from the wastes, wastes from anywhere else. */
    public static ServerWorld destinationFor(ServerWorld current) {
        if (current.dimension() == DIMENSION) {
            return current.getServer().getLevel(World.OVERWORLD);
        }
        return current.getServer().getLevel(DIMENSION);
    }

    /** Keeps the Infected Wastes world border tight around the finite generated area. */
    @SubscribeEvent
    public static void onWorldLoad(WorldEvent.Load event) {
        if (event.getWorld() instanceof ServerWorld && ((ServerWorld) event.getWorld()).dimension() == DIMENSION) {
            event.getWorld().getWorldBorder().setCenter(0.0D, 0.0D);
            event.getWorld().getWorldBorder().setSize(WORLD_SIZE);
        }
    }

    private static Biome makeBiome() {
        BlockState infectedDirt = AdamantiumMod.INFECTED_DIRT.get().defaultBlockState()
                .setValue(InfectedBlock.STAGE, 0);
        ConfiguredSurfaceBuilder<SurfaceBuilderConfig> surface = new ConfiguredSurfaceBuilder<>(
                SurfaceBuilder.DEFAULT, new SurfaceBuilderConfig(infectedDirt, infectedDirt, infectedDirt));

        // Sparse natural spawning: random-tick infection spawners already add a few monsters.
        MobSpawnInfo spawns = new MobSpawnInfo.Builder()
                .addSpawn(EntityClassification.MONSTER, new Spawners(InfectionRegistry.INFECTED_ZOMBIE.get(), 8, 1, 2))
                .addSpawn(EntityClassification.MONSTER, new Spawners(InfectionRegistry.INFECTED_SKELETON.get(), 6, 1, 2))
                .addSpawn(EntityClassification.MONSTER, new Spawners(InfectionRegistry.INFECTED_CREEPER.get(), 4, 1, 1))
                .addSpawn(EntityClassification.MONSTER, new Spawners(InfectionRegistry.INFECTED_SPIDER.get(), 4, 1, 2))
                .addSpawn(EntityClassification.MONSTER, new Spawners(InfectionRegistry.INFECTED_ENDERMAN.get(), 3, 1, 1))
                .addSpawn(EntityClassification.MONSTER, new Spawners(InfectionRegistry.INFECTED_SLIME.get(), 2, 1, 1))
                .addSpawn(EntityClassification.MONSTER, new Spawners(InfectionRegistry.INFECTED_WITCH.get(), 1, 1, 1))
                .addSpawn(EntityClassification.CREATURE, new Spawners(InfectionRegistry.INFECTED_COW.get(), 4, 1, 2))
                .addSpawn(EntityClassification.CREATURE, new Spawners(InfectionRegistry.INFECTED_PIG.get(), 4, 1, 2))
                .addSpawn(EntityClassification.CREATURE, new Spawners(InfectionRegistry.INFECTED_SHEEP.get(), 4, 1, 2))
                .addSpawn(EntityClassification.CREATURE, new Spawners(InfectionRegistry.INFECTED_CHICKEN.get(), 4, 1, 2))
                .creatureGenerationProbability(0.04F)
                .setPlayerCanSpawn()
                .build();

        BiomeAmbience ambience = new BiomeAmbience.Builder()
                .waterColor(0x5a2a7a)
                .waterFogColor(0x2a123a)
                .fogColor(0x2a1638)
                .skyColor(0x1b0f28)
                .foliageColorOverride(0x4a2e6b)
                .grassColorOverride(0x5c3c92)
                .ambientParticle(new ParticleEffectAmbience(ParticleTypes.PORTAL, 0.02F))
                .ambientLoopSound(SoundEvents.AMBIENT_NETHER_WASTES_LOOP)
                .ambientMoodSound(new MoodSoundAmbience(SoundEvents.AMBIENT_NETHER_WASTES_MOOD, 6000, 8, 2.0D))
                .ambientAdditionsSound(new SoundAdditionsAmbience(SoundEvents.AMBIENT_NETHER_WASTES_ADDITIONS, 0.0111D))
                .build();

        // Terrain, ores, trees and the tower are produced by InfectedWastesChunkGenerator, so the biome
        // carries no feature lists that would have to be serialized into level.dat.
        BiomeGenerationSettings generation = new BiomeGenerationSettings.Builder().surfaceBuilder(surface).build();

        return new Biome.Builder()
                .precipitation(Biome.RainType.NONE)
                .biomeCategory(Biome.Category.NETHER)
                .depth(0.1F)
                .scale(0.2F)
                .temperature(0.7F)
                .downfall(0.3F)
                .specialEffects(ambience)
                .mobSpawnSettings(spawns)
                .generationSettings(generation)
                .build();
    }

    /** Flint and steel on infected cobblestone lights an infected portal. */
    @SubscribeEvent
    public static void onRightClick(PlayerInteractEvent.RightClickBlock event) {
        if (event.getWorld().isClientSide || event.getFace() == null) {
            return;
        }
        if (!(event.getItemStack().getItem() instanceof FlintAndSteelItem)) {
            return;
        }
        if (event.getWorld().getBlockState(event.getPos()).getBlock() != AdamantiumMod.INFECTED_COBBLESTONE.get()) {
            return;
        }
        BlockPos inside = event.getPos().relative(event.getFace());
        Optional<InfectedPortalShape> shape = InfectedPortalShape.findEmptyPortalShape(event.getWorld(), inside, Axis.X);
        if (!shape.isPresent()) {
            return;
        }
        shape.get().createPortalBlocks();
        event.getPlayer().getItemInHand(event.getHand()).hurtAndBreak(1, event.getPlayer(),
                player -> player.broadcastBreakEvent(event.getHand()));
        Random random = event.getPlayer().getRandom();
        BlockPos soundPos = event.getPos();
        event.getWorld().playSound(null, soundPos, SoundEvents.FLINTANDSTEEL_USE, SoundCategory.BLOCKS, 1.0F,
                random.nextFloat() * 0.4F + 0.8F);
        event.getWorld().playSound(null, soundPos, SoundEvents.PORTAL_TRIGGER, SoundCategory.BLOCKS, 0.6F,
                random.nextFloat() * 0.4F + 0.8F);
        if (event.getWorld() instanceof ServerWorld) {
            ServerWorld server = (ServerWorld) event.getWorld();
            shape.get().forEachPortalPos(pos -> {
                for (int i = 0; i < 3; i++) {
                    double x = pos.getX() + random.nextDouble();
                    double y = pos.getY() + random.nextDouble();
                    double z = pos.getZ() + random.nextDouble();
                    server.sendParticles(ParticleTypes.DRAGON_BREATH, x, y, z, 1,
                            (random.nextDouble() - 0.5D) * 0.2D, 0.05D, (random.nextDouble() - 0.5D) * 0.2D, 0.02D);
                    server.sendParticles(ParticleTypes.PORTAL, x, y, z, 1,
                            (random.nextDouble() - 0.5D) * 0.4D, (random.nextDouble() - 0.5D) * 0.4D,
                            (random.nextDouble() - 0.5D) * 0.4D, 0.05D);
                }
            });
        }
        event.setCanceled(true);
    }
}
