package com.example.adamantium.bestiary;

import com.example.adamantium.AdamantiumMod;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.toasts.IToast;
import net.minecraft.client.gui.toasts.ToastGui;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.registries.ForgeRegistries;

/** Toast shown when a creature is added to the bestiary. */
public class BestiaryToast implements IToast {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/gui/chronicle.png");
    private final int found;

    public BestiaryToast(int found) {
        this.found = found;
    }

    @Override
    public Visibility render(MatrixStack stack, ToastGui toasts, long time) {
        toasts.getMinecraft().getTextureManager().bind(TEXTURE);
        net.minecraft.client.gui.AbstractGui.blit(stack, 0, 0, 0.0F, 204.0F, 160, 32, 512, 256);
        Item egg = ForgeRegistries.ITEMS.getValue(
                new ResourceLocation(AdamantiumMod.MOD_ID, Bestiary.KEYS[found] + "_spawn_egg"));
        if (egg != null) {
            toasts.getMinecraft().getItemRenderer().renderAndDecorateFakeItem(new ItemStack(egg), 8, 8);
        }
        toasts.getMinecraft().font.draw(stack, new TranslationTextComponent("bestiary.adamantium.new"), 31, 7, 0xFFD36A);
        toasts.getMinecraft().font.draw(stack,
                new TranslationTextComponent("entity.adamantium." + Bestiary.KEYS[found]), 31, 18, 0xFFFFFF);
        return time < 5000L ? Visibility.SHOW : Visibility.HIDE;
    }
}
