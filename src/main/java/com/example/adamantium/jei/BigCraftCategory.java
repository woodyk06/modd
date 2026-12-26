package com.example.adamantium.jei;

import com.example.adamantium.AdamantiumMod;
import com.example.adamantium.BigCraft;
import com.example.adamantium.BigRecipe;
import com.mojang.blaze3d.matrix.MatrixStack;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.IRecipeLayout;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IGuiItemStackGroup;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TranslationTextComponent;

/** JEI category for the 6x6 big table: a 6x6 grid of ingredient slots and one output slot. */
public class BigCraftCategory implements IRecipeCategory<BigRecipe> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/gui/jei_big_craft.png");
    private static final int GRID_X = 5;
    private static final int GRID_Y = 3;
    private static final int CELL = 18;

    private final IDrawable background;
    private final IDrawable icon;
    private final String title;

    public BigCraftCategory(IGuiHelper helper) {
        this.background = helper.createDrawable(TEXTURE, 0, 0, 160, 124);
        this.icon = helper.createDrawableIngredient(new ItemStack(BigCraft.TABLE_ITEM.get()));
        this.title = new TranslationTextComponent("jei.adamantium.big_craft").getString();
    }

    @Override
    public ResourceLocation getUid() {
        return AdamantiumJeiPlugin.BIG_CRAFT;
    }

    @Override
    public Class<? extends BigRecipe> getRecipeClass() {
        return BigRecipe.class;
    }

    @Override
    public String getTitle() {
        return title;
    }

    @Override
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setIngredients(BigRecipe recipe, IIngredients ingredients) {
        List<List<ItemStack>> inputs = new ArrayList<>();
        for (Ingredient cell : recipe.getCells()) {
            inputs.add(Arrays.asList(cell.getItems()));
        }
        ingredients.setInputLists(VanillaTypes.ITEM, inputs);
        ingredients.setOutput(VanillaTypes.ITEM, recipe.getResultItem().copy());
    }

    @Override
    public void setRecipe(IRecipeLayout layout, BigRecipe recipe, IIngredients ingredients) {
        IGuiItemStackGroup stacks = layout.getItemStacks();
        for (int row = 0; row < 6; row++) {
            for (int col = 0; col < 6; col++) {
                int index = row * 6 + col;
                stacks.init(index, true, GRID_X + col * CELL, GRID_Y + row * CELL);
            }
        }
        stacks.init(36, false, 135, 45);
        stacks.set(ingredients);
    }

    @Override
    public void draw(BigRecipe recipe, MatrixStack stack, double mouseX, double mouseY) {
        String time = new TranslationTextComponent("jei.adamantium.time", seconds(recipe.getTime())).getString();
        Minecraft.getInstance().font.draw(stack, time, 6.0F, 113.0F, 0xE8D8C8);
    }

    static int seconds(int ticks) {
        return Math.max(1, (int) Math.round(ticks / 20.0D));
    }
}
