package com.example.adamantium.smeltery;

import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.IRecipeSerializer;
import net.minecraft.item.crafting.IRecipeType;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.JSONUtils;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.registries.ForgeRegistryEntry;

public class SmelterRecipe implements IRecipe<IInventory> {
    private final ResourceLocation id;
    private final Ingredient ingredient;
    private final int count;
    private final ItemStack output;
    private final int time;

    public SmelterRecipe(ResourceLocation id, Ingredient ingredient, int count, ItemStack output, int time) {
        this.id = id;
        this.ingredient = ingredient;
        this.count = count;
        this.output = output;
        this.time = time;
    }

    public static List<SmelterRecipe> all(World world) {
        List<SmelterRecipe> list = new ArrayList<>(world.getRecipeManager().getAllRecipesFor(SmelteryRegistry.TYPE));
        list.sort(Comparator.comparing(recipe -> recipe.getId().toString()));
        return list;
    }

    public Ingredient getIngredient() { return ingredient; }
    public int getCount() { return count; }
    public int getTime() { return time; }

    @Override
    public boolean matches(IInventory inventory, World world) {
        ItemStack input = inventory.getItem(0);
        return ingredient.test(input) && input.getCount() >= count;
    }

    @Override public ItemStack assemble(IInventory inventory) { return output.copy(); }
    @Override public boolean canCraftInDimensions(int width, int height) { return true; }
    @Override public ItemStack getResultItem() { return output; }
    @Override public boolean isSpecial() { return true; }
    @Override public ResourceLocation getId() { return id; }
    @Override public IRecipeSerializer<?> getSerializer() { return SmelteryRegistry.SERIALIZER.get(); }
    @Override public IRecipeType<?> getType() { return SmelteryRegistry.TYPE; }

    public static class Serializer extends ForgeRegistryEntry<IRecipeSerializer<?>>
            implements IRecipeSerializer<SmelterRecipe> {
        @Override
        public SmelterRecipe fromJson(ResourceLocation id, JsonObject json) {
            return new SmelterRecipe(id, Ingredient.fromJson(JSONUtils.getAsJsonObject(json, "ingredient")),
                    JSONUtils.getAsInt(json, "count", 1),
                    CraftingHelper.getItemStack(JSONUtils.getAsJsonObject(json, "result"), true),
                    JSONUtils.getAsInt(json, "time", 1200));
        }

        @Override
        public SmelterRecipe fromNetwork(ResourceLocation id, PacketBuffer buffer) {
            Ingredient ingredient = Ingredient.fromNetwork(buffer);
            int count = buffer.readVarInt();
            ItemStack output = buffer.readItem();
            return new SmelterRecipe(id, ingredient, count, output, buffer.readVarInt());
        }

        @Override
        public void toNetwork(PacketBuffer buffer, SmelterRecipe recipe) {
            recipe.ingredient.toNetwork(buffer);
            buffer.writeVarInt(recipe.count);
            buffer.writeItem(recipe.output);
            buffer.writeVarInt(recipe.time);
        }
    }
}
