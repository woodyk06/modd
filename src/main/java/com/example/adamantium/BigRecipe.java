package com.example.adamantium;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.IRecipeSerializer;
import net.minecraft.item.crafting.IRecipeType;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.JSONUtils;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.registries.ForgeRegistryEntry;

public class BigRecipe implements IRecipe<IInventory> {
    private final ResourceLocation id;
    private final NonNullList<Ingredient> cells;
    private final ItemStack output;
    private final int time;

    public BigRecipe(ResourceLocation id, NonNullList<Ingredient> cells, ItemStack output, int time) {
        this.time = time;
        this.id = id;
        this.cells = cells;
        this.output = output;
    }

    public NonNullList<Ingredient> getCells() {
        return cells;
    }

    /** All 6x6 recipes in the same order on the client and the server. */
    public static List<BigRecipe> all(World world) {
        List<BigRecipe> list = new ArrayList<>(world.getRecipeManager().getAllRecipesFor(BigCraft.TYPE));
        list.sort(Comparator.comparing(recipe -> recipe.getId().toString()));
        return list;
    }

    /** Craft time in ticks. */
    public int getTime() {
        return time;
    }

    @Override
    public boolean matches(IInventory grid, World world) {
        if (grid.getContainerSize() < 36) return false;
        for (int i = 0; i < 36; i++) {
            if (!cells.get(i).test(grid.getItem(i))) return false;
        }
        return true;
    }

    @Override
    public ItemStack assemble(IInventory grid) {
        return output.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width >= 6 && height >= 6;
    }

    @Override
    public ItemStack getResultItem() {
        return output;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public IRecipeSerializer<?> getSerializer() {
        return BigCraft.SERIALIZER.get();
    }

    @Override
    public IRecipeType<?> getType() {
        return BigCraft.TYPE;
    }

    public static class Serializer extends ForgeRegistryEntry<IRecipeSerializer<?>>
            implements IRecipeSerializer<BigRecipe> {
        @Override
        public BigRecipe fromJson(ResourceLocation id, JsonObject json) {
            JsonArray pattern = JSONUtils.getAsJsonArray(json, "pattern");
            JsonObject key = JSONUtils.getAsJsonObject(json, "key");
            NonNullList<Ingredient> cells = NonNullList.withSize(36, Ingredient.EMPTY);
            for (int row = 0; row < 6; row++) {
                String line = pattern.get(row).getAsString();
                for (int col = 0; col < 6; col++) {
                    char c = line.charAt(col);
                    if (c != ' ') cells.set(col + row * 6, Ingredient.fromJson(key.get(String.valueOf(c))));
                }
            }
            ItemStack output = CraftingHelper.getItemStack(JSONUtils.getAsJsonObject(json, "result"), true);
            return new BigRecipe(id, cells, output, JSONUtils.getAsInt(json, "time", BigTableTile.CRAFT_TICKS));
        }

        @Override
        public BigRecipe fromNetwork(ResourceLocation id, PacketBuffer buf) {
            NonNullList<Ingredient> cells = NonNullList.withSize(36, Ingredient.EMPTY);
            for (int i = 0; i < 36; i++) cells.set(i, Ingredient.fromNetwork(buf));
            ItemStack output = buf.readItem();
            return new BigRecipe(id, cells, output, buf.readVarInt());
        }

        @Override
        public void toNetwork(PacketBuffer buf, BigRecipe recipe) {
            for (Ingredient ingredient : recipe.cells) ingredient.toNetwork(buf);
            buf.writeItem(recipe.output);
            buf.writeVarInt(recipe.time);
        }
    }
}
