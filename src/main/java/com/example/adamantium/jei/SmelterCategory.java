package com.example.adamantium.jei;

import com.example.adamantium.AdamantiumMod;
import com.example.adamantium.smeltery.SmelterRecipe;
import com.example.adamantium.smeltery.SmelteryRegistry;
import com.mojang.blaze3d.matrix.MatrixStack;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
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
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TranslationTextComponent;

/** JEI category for the smeltery: a stack of ingots goes in, pure adamantium comes out. */
public class SmelterCategory implements IRecipeCategory<SmelterRecipe> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/gui/jei_smelter.png");

    private final IDrawable background;
    private final IDrawable icon;
    private final String title;

    public SmelterCategory(IGuiHelper helper) {
        this.background = helper.createDrawable(TEXTURE, 0, 0, 120, 70);
        this.icon = helper.createDrawableIngredient(new ItemStack(SmelteryRegistry.ITEM.get()));
        this.title = new TranslationTextComponent("jei.adamantium.smeltery").getString();
    }

    @Override
    public ResourceLocation getUid() {
        return AdamantiumJeiPlugin.SMELTERY;
    }

    @Override
    public Class<? extends SmelterRecipe> getRecipeClass() {
        return SmelterRecipe.class;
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
    public void setIngredients(SmelterRecipe recipe, IIngredients ingredients) {
        // show the whole batch at once: "3 ingots -> 1 pure adamantium"
        List<ItemStack> inputs = new ArrayList<>();
        for (ItemStack stack : recipe.getIngredient().getItems()) {
            ItemStack batch = stack.copy();
            batch.setCount(recipe.getCount());
            inputs.add(batch);
        }
        ingredients.setInputLists(VanillaTypes.ITEM, Collections.singletonList(inputs));
        ingredients.setOutput(VanillaTypes.ITEM, recipe.getResultItem().copy());
    }

    @Override
    public void setRecipe(IRecipeLayout layout, SmelterRecipe recipe, IIngredients ingredients) {
        IGuiItemStackGroup stacks = layout.getItemStacks();
        stacks.init(0, true, 9, 26);
        stacks.init(1, false, 58, 26);
        stacks.set(ingredients);
    }

    @Override
    public void draw(SmelterRecipe recipe, MatrixStack stack, double mouseX, double mouseY) {
        String time = new TranslationTextComponent("jei.adamantium.time", BigCraftCategory.seconds(recipe.getTime()))
                .getString();
        Minecraft.getInstance().font.draw(stack, time, 8.0F, 56.0F, 0xE8D8C8);
    }
}
