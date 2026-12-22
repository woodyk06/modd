package com.example.adamantium;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.IItemTier;
import net.minecraft.item.HoeItem;
import net.minecraft.item.AxeItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.crafting.IRecipeSerializer;
import net.minecraft.item.crafting.IRecipeType;
import net.minecraftforge.common.ToolType;
import net.minecraftforge.common.extensions.IForgeContainerType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class BigCraft {
    public static final IRecipeType<BigRecipe> TYPE = IRecipeType.register("adamantium:big");

    public static final IItemTier REINFORCED_TIER = new IItemTier() {
        @Override public int getUses() { return 3000; }
        @Override public float getSpeed() { return 11.0F; }
        @Override public float getAttackDamageBonus() { return AdamantiumMod.ADAMANTIUM_TIER.getAttackDamageBonus(); }
        @Override public int getLevel() { return AdamantiumMod.ADAMANTIUM_TIER.getLevel(); }
        @Override public int getEnchantmentValue() { return AdamantiumMod.ADAMANTIUM_TIER.getEnchantmentValue(); }
        @Override public Ingredient getRepairIngredient() { return AdamantiumMod.ADAMANTIUM_TIER.getRepairIngredient(); }
    };

    public static final DeferredRegister<ContainerType<?>> CONTAINERS =
            DeferredRegister.create(ForgeRegistries.CONTAINERS, AdamantiumMod.MOD_ID);
    public static final DeferredRegister<TileEntityType<?>> TILES =
            DeferredRegister.create(ForgeRegistries.TILE_ENTITIES, AdamantiumMod.MOD_ID);
    public static final DeferredRegister<IRecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, AdamantiumMod.MOD_ID);

    public static final RegistryObject<Block> TABLE = AdamantiumMod.BLOCKS.register("big_table",
            () -> new BigTableBlock(AbstractBlock.Properties.of(Material.METAL)
                    .strength(4.0F, 6.0F).sound(SoundType.METAL)
                    .harvestTool(ToolType.PICKAXE).harvestLevel(1)));
    public static final RegistryObject<Item> TABLE_ITEM = AdamantiumMod.ITEMS.register("big_table",
            () -> new BlockItem(TABLE.get(), new Item.Properties().tab(AdamantiumMod.TAB)));
    public static final RegistryObject<Item> REINFORCED_SWORD = AdamantiumMod.ITEMS.register("reinforced_sword",
            () -> new SwordItem(REINFORCED_TIER, 6, -2.4F,
                    new Item.Properties().tab(AdamantiumMod.TAB)));
    public static final RegistryObject<Item> REINFORCED_PICKAXE = AdamantiumMod.ITEMS.register("reinforced_pickaxe",
            () -> new PickaxeItem(REINFORCED_TIER, 2, -2.8F,
                    new Item.Properties().tab(AdamantiumMod.TAB)));
    public static final RegistryObject<Item> REINFORCED_AXE = AdamantiumMod.ITEMS.register("reinforced_axe",
            () -> new AxeItem(REINFORCED_TIER, 7.0F, -3.0F,
                    new Item.Properties().tab(AdamantiumMod.TAB)));
    public static final RegistryObject<Item> REINFORCED_SHOVEL = AdamantiumMod.ITEMS.register("reinforced_shovel",
            () -> new ShovelItem(REINFORCED_TIER, 2.5F, -3.0F,
                    new Item.Properties().tab(AdamantiumMod.TAB)));
    public static final RegistryObject<Item> REINFORCED_HOE = AdamantiumMod.ITEMS.register("reinforced_hoe",
            () -> new HoeItem(REINFORCED_TIER, -3, 0.0F,
                    new Item.Properties().tab(AdamantiumMod.TAB)));

    public static final RegistryObject<Block> ACCELERATOR = AdamantiumMod.BLOCKS.register("accelerator",
            () -> new Block(AbstractBlock.Properties.of(Material.METAL)
                    .strength(4.0F, 6.0F).sound(SoundType.METAL).lightLevel(state -> 10)
                    .harvestTool(ToolType.PICKAXE).harvestLevel(1)));
    public static final RegistryObject<Item> ACCELERATOR_ITEM = AdamantiumMod.ITEMS.register("accelerator",
            () -> new BlockItem(ACCELERATOR.get(), new Item.Properties().tab(AdamantiumMod.TAB)));

    public static final RegistryObject<ContainerType<BigContainer>> CONTAINER = CONTAINERS.register("big_table",
            () -> IForgeContainerType.create((id, inv, data) -> new BigContainer(id, inv)));
    public static final RegistryObject<IRecipeSerializer<BigRecipe>> SERIALIZER =
            SERIALIZERS.register("big", BigRecipe.Serializer::new);

    public static final RegistryObject<TileEntityType<BigTableTile>> TILE = TILES.register("big_table",
            () -> TileEntityType.Builder.of(BigTableTile::new, TABLE.get()).build(null));

    public static void register(IEventBus bus) {
        TILES.register(bus);
        CONTAINERS.register(bus);
        SERIALIZERS.register(bus);
    }
}
