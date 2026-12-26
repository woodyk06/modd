package com.example.adamantium.jei;

import com.example.adamantium.AdamantiumMod;
import com.example.adamantium.BigCraft;
import com.example.adamantium.BigRecipe;
import com.example.adamantium.smeltery.SmelterRecipe;
import com.example.adamantium.smeltery.SmelteryRegistry;
import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

/** Shows the custom 6x6 table recipes and the smeltery recipes in JEI. */
@JeiPlugin
public class AdamantiumJeiPlugin implements IModPlugin {
    public static final ResourceLocation UID = new ResourceLocation(AdamantiumMod.MOD_ID, "jei");
    public static final ResourceLocation BIG_CRAFT = new ResourceLocation(AdamantiumMod.MOD_ID, "big_craft");
    public static final ResourceLocation SMELTERY = new ResourceLocation(AdamantiumMod.MOD_ID, "smeltery");

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper helper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new BigCraftCategory(helper), new SmelterCategory(helper));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        World world = Minecraft.getInstance().level;
        if (world == null) return;
        // the same sorted helpers the tables themselves use, so JEI and the tables always agree
        List<BigRecipe> big = BigRecipe.all(world);
        registration.addRecipes(big, BIG_CRAFT);
        List<SmelterRecipe> smelter = SmelterRecipe.all(world);
        registration.addRecipes(smelter, SMELTERY);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(BigCraft.TABLE_ITEM.get()), BIG_CRAFT);
        registration.addRecipeCatalyst(new ItemStack(SmelteryRegistry.ITEM.get()), SMELTERY);
    }
}
