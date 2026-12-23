package com.example.adamantium.smeltery;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.crafting.IRecipeSerializer;
import net.minecraft.item.crafting.IRecipeType;
import net.minecraft.tileentity.TileEntityType;
import net.minecraftforge.common.ToolType;
import net.minecraftforge.common.extensions.IForgeContainerType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class SmelteryRegistry {
    public static final IRecipeType<SmelterRecipe> TYPE = IRecipeType.register("adamantium:smelter");

    public static final DeferredRegister<ContainerType<?>> CONTAINERS =
            DeferredRegister.create(ForgeRegistries.CONTAINERS, AdamantiumMod.MOD_ID);
    public static final DeferredRegister<TileEntityType<?>> TILES =
            DeferredRegister.create(ForgeRegistries.TILE_ENTITIES, AdamantiumMod.MOD_ID);
    public static final DeferredRegister<IRecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, AdamantiumMod.MOD_ID);

    public static final RegistryObject<Block> BLOCK = AdamantiumMod.BLOCKS.register("smeltery",
            () -> new SmelterBlock(AbstractBlock.Properties.of(Material.METAL)
                    .strength(4.0F, 6.0F).sound(SoundType.METAL)
                    .lightLevel(state -> state.getValue(SmelterBlock.LIT) ? 13 : 0)
                    .harvestTool(ToolType.PICKAXE).harvestLevel(1)));
    public static final RegistryObject<Item> ITEM = AdamantiumMod.ITEMS.register("smeltery",
            () -> new BlockItem(BLOCK.get(), new Item.Properties().tab(AdamantiumMod.TAB)));
    public static final RegistryObject<ContainerType<SmelterContainer>> CONTAINER = CONTAINERS.register("smeltery",
            () -> IForgeContainerType.create((id, inv, data) -> new SmelterContainer(id, inv)));
    public static final RegistryObject<TileEntityType<SmelterTile>> TILE = TILES.register("smeltery",
            () -> TileEntityType.Builder.of(SmelterTile::new, BLOCK.get()).build(null));
    public static final RegistryObject<IRecipeSerializer<SmelterRecipe>> SERIALIZER =
            SERIALIZERS.register("smelter", SmelterRecipe.Serializer::new);

    public static void register(IEventBus bus) {
        CONTAINERS.register(bus);
        TILES.register(bus);
        SERIALIZERS.register(bus);
    }
}
