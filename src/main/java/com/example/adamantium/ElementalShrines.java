package com.example.adamantium;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.gen.GenerationStage;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.NoFeatureConfig;
import net.minecraft.world.gen.placement.ChanceConfig;
import net.minecraft.world.gen.placement.Placement;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.world.gen.placement.FrequencyConfig;
import net.minecraft.world.gen.placement.NoPlacementConfig;

/** Small rare surface shrines; generated additively without replacing vanilla terrain. */
@Mod.EventBusSubscriber(modid = AdamantiumMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ElementalShrines {
    private ElementalShrines() {}
    public static ShrineFeature SHRINE;
    @SubscribeEvent public static void register(RegistryEvent.Register<Feature<?>> event) {
        SHRINE = new ShrineFeature(); SHRINE.setRegistryName(AdamantiumMod.MOD_ID, "elemental_shrine");
        event.getRegistry().register(SHRINE);
    }
    @Mod.EventBusSubscriber(modid = AdamantiumMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static class ForgeEvents {
        @SubscribeEvent public static void biome(BiomeLoadingEvent event) {
            if (event.getCategory() == net.minecraft.world.biome.Biome.Category.NETHER || event.getCategory() == net.minecraft.world.biome.Biome.Category.THEEND || event.getCategory() == net.minecraft.world.biome.Biome.Category.MUSHROOM) return;
            ConfiguredFeature<?, ?> configured = SHRINE.configured(NoFeatureConfig.INSTANCE)
                    .decorated(Placement.CHANCE.configured(new ChanceConfig(700)))
.decorated(Placement.SQUARE.configured(NoPlacementConfig.INSTANCE))
.decorated(Placement.COUNT.configured(NoPlacementConfig.INSTANCE));
            event.getGeneration().addFeature(GenerationStage.Decoration.SURFACE_STRUCTURES, configured);
        }
    }
    public static class ShrineFeature extends Feature<NoFeatureConfig> {
        public ShrineFeature() { super(NoFeatureConfig.CODEC); }
        @Override public boolean place(ISeedReader world, ChunkGenerator generator, Random random, BlockPos origin, NoFeatureConfig config) {
            int x = origin.getX(), z = origin.getZ();
            int y = world.getHeight(Heightmap.Type.WORLD_SURFACE_WG, x, z);
            if (y < 55 || y > 150) return false;
            BlockPos base = new BlockPos(x, y, z);
            if (!world.getBlockState(base.below()).getMaterial().isSolid() || !world.isEmptyBlock(base)) return false;
            int element = random.nextInt(4);
            net.minecraft.block.BlockState accent = element == 0 ? Blocks.RED_STAINED_GLASS.defaultBlockState() : element == 1 ? Blocks.BLUE_STAINED_GLASS.defaultBlockState() : element == 2 ? Blocks.YELLOW_STAINED_GLASS.defaultBlockState() : Blocks.GREEN_STAINED_GLASS.defaultBlockState();
            for (int dx=-3; dx<=3; dx++) for (int dz=-3; dz<=3; dz++) {
                world.setBlock(base.offset(dx,0,dz), (Math.abs(dx)==3 || Math.abs(dz)==3) ? Blocks.CHISELED_STONE_BRICKS.defaultBlockState() : Blocks.POLISHED_ANDESITE.defaultBlockState(), 2);
            }
            for (int dx : new int[]{-2,2}) for (int dz : new int[]{-2,2}) {
                for (int dy=1; dy<=3; dy++) world.setBlock(base.offset(dx,dy,dz), Blocks.STONE_BRICKS.defaultBlockState(), 2);
                world.setBlock(base.offset(dx,4,dz), accent, 2);
            }
            world.setBlock(base.above(), Blocks.GOLD_BLOCK.defaultBlockState(), 2);
            world.setBlock(base.above(2), accent, 2);
            EntityType<ElementalGuardianEntity> type = element == 0 ? ElementalGuardians.FIRE : element == 1 ? ElementalGuardians.ICE : element == 2 ? ElementalGuardians.LIGHTNING : ElementalGuardians.NATURE;
            ElementalGuardianEntity guardian = type.create(world.getLevel());
            if (guardian != null) { guardian.moveTo(x + 0.5D, y + 1.0D, z + 0.5D, random.nextFloat()*360.0F, 0.0F); world.addFreshEntity(guardian); }
            return true;
        }
    }
}
