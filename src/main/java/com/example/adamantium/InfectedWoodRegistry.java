package com.example.adamantium;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** Corrupted versions of every vanilla wood family: logs, bark blocks, planks and tree leaves. */
public final class InfectedWoodRegistry {
    public static final DeferredRegister<Block> WOOD_BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, AdamantiumMod.MOD_ID);
    public static final DeferredRegister<Item> WOOD_ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, AdamantiumMod.MOD_ID);

    public static final List<WoodSet> SETS = new ArrayList<>();
    private static final Map<Block, RegistryObject<Block>> CONVERSIONS = new HashMap<>();

    static {
        add("oak", Blocks.OAK_LOG, Blocks.OAK_WOOD, Blocks.OAK_LEAVES, Blocks.OAK_PLANKS);
        add("spruce", Blocks.SPRUCE_LOG, Blocks.SPRUCE_WOOD, Blocks.SPRUCE_LEAVES, Blocks.SPRUCE_PLANKS);
        add("birch", Blocks.BIRCH_LOG, Blocks.BIRCH_WOOD, Blocks.BIRCH_LEAVES, Blocks.BIRCH_PLANKS);
        add("jungle", Blocks.JUNGLE_LOG, Blocks.JUNGLE_WOOD, Blocks.JUNGLE_LEAVES, Blocks.JUNGLE_PLANKS);
        add("acacia", Blocks.ACACIA_LOG, Blocks.ACACIA_WOOD, Blocks.ACACIA_LEAVES, Blocks.ACACIA_PLANKS);
        add("dark_oak", Blocks.DARK_OAK_LOG, Blocks.DARK_OAK_WOOD, Blocks.DARK_OAK_LEAVES, Blocks.DARK_OAK_PLANKS);
        add("crimson", Blocks.CRIMSON_STEM, Blocks.CRIMSON_HYPHAE, null, Blocks.CRIMSON_PLANKS);
        add("warped", Blocks.WARPED_STEM, Blocks.WARPED_HYPHAE, null, Blocks.WARPED_PLANKS);
    }

    private InfectedWoodRegistry() {
    }

    private static void add(String name, Block vanillaLog, Block vanillaWood, Block vanillaLeaves, Block vanillaPlanks) {
        RegistryObject<Block> log = WOOD_BLOCKS.register("infected_" + name + "_log",
                () -> new InfectedLogBlock(Block.Properties.copy(vanillaLog).lightLevel(state -> 3)));
        RegistryObject<Block> wood = WOOD_BLOCKS.register("infected_" + name + "_wood",
                () -> new InfectedLogBlock(Block.Properties.copy(vanillaWood).lightLevel(state -> 3)));
        RegistryObject<Block> planks = WOOD_BLOCKS.register("infected_" + name + "_planks",
                () -> new InfectedWoodBlock(Block.Properties.copy(vanillaPlanks).lightLevel(state -> 2)));
        RegistryObject<Block> leaves = vanillaLeaves == null ? null
                : WOOD_BLOCKS.register("infected_" + name + "_leaves",
                        () -> new InfectedLeavesBlock(Block.Properties.copy(vanillaLeaves).lightLevel(state -> 4)));
        item(log);
        item(wood);
        item(planks);
        if (leaves != null) item(leaves);
        SETS.add(new WoodSet(name, log, wood, planks, leaves));
        CONVERSIONS.put(vanillaLog, log);
        CONVERSIONS.put(vanillaWood, wood);
        if (vanillaLeaves != null) CONVERSIONS.put(vanillaLeaves, leaves);
    }

    private static void item(RegistryObject<Block> block) {
        WOOD_ITEMS.register(block.getId().getPath(),
                () -> new BlockItem(block.get(), new Item.Properties().tab(AdamantiumMod.TAB)));
    }

    /** Vanilla log/wood/leaves block mapped to its infected counterpart, or null. */
    public static RegistryObject<Block> infectedFor(Block vanilla) {
        return CONVERSIONS.get(vanilla);
    }

    public static void register(IEventBus bus) {
        WOOD_BLOCKS.register(bus);
        WOOD_ITEMS.register(bus);
    }

    public static final class WoodSet {
        public final String name;
        public final RegistryObject<Block> log;
        public final RegistryObject<Block> wood;
        public final RegistryObject<Block> planks;
        public final RegistryObject<Block> leaves;

        private WoodSet(String name, RegistryObject<Block> log, RegistryObject<Block> wood,
                        RegistryObject<Block> planks, RegistryObject<Block> leaves) {
            this.name = name;
            this.log = log;
            this.wood = wood;
            this.planks = planks;
            this.leaves = leaves;
        }

        public List<RegistryObject<Block>> allBlocks() {
            List<RegistryObject<Block>> list = new ArrayList<>();
            list.add(log);
            list.add(wood);
            list.add(planks);
            if (leaves != null) list.add(leaves);
            return list;
        }
    }

    public static List<WoodSet> sets() {
        return Collections.unmodifiableList(SETS);
    }
}
