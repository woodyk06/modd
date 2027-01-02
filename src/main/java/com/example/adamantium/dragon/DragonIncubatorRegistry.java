package com.example.adamantium.dragon;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntityType;
import net.minecraftforge.common.ToolType;
import net.minecraftforge.common.extensions.IForgeContainerType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** Registration of the dragon egg and the incubator that turns it into a tame hatchling. */
public final class DragonIncubatorRegistry {
    public static final DeferredRegister<ContainerType<?>> CONTAINERS =
            DeferredRegister.create(ForgeRegistries.CONTAINERS, AdamantiumMod.MOD_ID);
    public static final DeferredRegister<TileEntityType<?>> TILES =
            DeferredRegister.create(ForgeRegistries.TILE_ENTITIES, AdamantiumMod.MOD_ID);

    public static final RegistryObject<Block> INCUBATOR = AdamantiumMod.BLOCKS.register("dragon_incubator",
            () -> new DragonIncubatorBlock(AbstractBlock.Properties.of(Material.METAL)
                    .strength(4.0F, 6.0F).sound(SoundType.METAL)
                    .lightLevel(state -> 14)
                    .harvestTool(ToolType.PICKAXE).harvestLevel(1)));
    public static final RegistryObject<Item> INCUBATOR_ITEM = AdamantiumMod.ITEMS.register("dragon_incubator",
            () -> new BlockItem(INCUBATOR.get(), new Item.Properties().tab(AdamantiumMod.TAB)));
    public static final RegistryObject<Item> DRAGON_EGG = AdamantiumMod.ITEMS.register("dragon_egg",
            () -> new DragonEggItem(new Item.Properties().stacksTo(1).tab(AdamantiumMod.TAB)));
    public static final RegistryObject<ContainerType<DragonIncubatorContainer>> CONTAINER =
            CONTAINERS.register("dragon_incubator",
                    () -> IForgeContainerType.create((id, inv, data) -> new DragonIncubatorContainer(id, inv)));
    public static final RegistryObject<TileEntityType<DragonIncubatorTile>> TILE =
            TILES.register("dragon_incubator",
                    () -> TileEntityType.Builder.of(DragonIncubatorTile::new, INCUBATOR.get()).build(null));

    private DragonIncubatorRegistry() {
    }

    public static void register(IEventBus bus) {
        CONTAINERS.register(bus);
        TILES.register(bus);
    }
}
