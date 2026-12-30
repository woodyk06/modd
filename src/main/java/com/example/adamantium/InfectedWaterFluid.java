package com.example.adamantium;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowingFluidBlock;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.FlowingFluid;
import net.minecraft.item.Rarity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvents;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.FluidAttributes;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** Corrupted purple water that replaces vanilla water inside infected territories. */
public final class InfectedWaterFluid {
    public static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(ForgeRegistries.FLUIDS, AdamantiumMod.MOD_ID);
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, AdamantiumMod.MOD_ID);

    public static final RegistryObject<FlowingFluid> STILL =
            FLUIDS.register("infected_water", InfectedWaterFluid.Source::new);
    public static final RegistryObject<FlowingFluid> FLOWING =
            FLUIDS.register("flowing_infected_water", InfectedWaterFluid.Flowing::new);
    public static final RegistryObject<FlowingFluidBlock> BLOCK = BLOCKS.register("infected_water",
            () -> new FlowingFluidBlock(STILL, Block.Properties.copy(Blocks.WATER)));

    private static final ForgeFlowingFluid.Properties PROPERTIES =
            new ForgeFlowingFluid.Properties(STILL, FLOWING, FluidAttributes.builder(
                    new ResourceLocation(AdamantiumMod.MOD_ID, "block/infected_water_still"),
                    new ResourceLocation(AdamantiumMod.MOD_ID, "block/infected_water_flow"))
                    .overlay(new ResourceLocation("minecraft", "block/water_overlay"))
                    .color(0xFFFFFFFF)
                    .rarity(Rarity.UNCOMMON)
                    .sound(SoundEvents.BUCKET_FILL, SoundEvents.BUCKET_EMPTY))
                    .block(BLOCK)
                    .tickRate(10)
                    .slopeFindDistance(4)
                    .levelDecreasePerBlock(2)
                    .explosionResistance(100.0F);

    private InfectedWaterFluid() {
    }

    public static void register(IEventBus bus) {
        FLUIDS.register(bus);
        BLOCKS.register(bus);
    }

    /** Source block state of corrupted water, safe to pass straight to {@code setBlock}. */
    public static BlockState sourceState() {
        return BLOCK.get().defaultBlockState();
    }

    public static class Source extends ForgeFlowingFluid {
        public Source() {
            super(PROPERTIES);
        }

        @Override
        public int getAmount(net.minecraft.fluid.FluidState state) {
            return 8;
        }

        @Override
        public boolean isSource(net.minecraft.fluid.FluidState state) {
            return true;
        }
    }

    public static class Flowing extends ForgeFlowingFluid {
        public Flowing() {
            super(PROPERTIES);
        }

        @Override
        protected void createFluidStateDefinition(
                net.minecraft.state.StateContainer.Builder<Fluid, net.minecraft.fluid.FluidState> builder) {
            super.createFluidStateDefinition(builder);
            builder.add(LEVEL);
        }

        @Override
        public int getAmount(net.minecraft.fluid.FluidState state) {
            return state.getValue(LEVEL);
        }

        @Override
        public boolean isSource(net.minecraft.fluid.FluidState state) {
            return false;
        }
    }
}
