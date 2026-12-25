package com.example.adamantium.path;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.toasts.IToast;
import net.minecraft.client.gui.toasts.ToastGui;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TranslationTextComponent;

public class ArcherToast implements IToast {
    @Override
    public Visibility render(MatrixStack stack, ToastGui toasts, long time) {
        toasts.getMinecraft().getTextureManager().bind(PathScreen.TEXTURE);
        toasts.blit(stack, 0, 0, 0, 222, 160, 32);
        toasts.getMinecraft().font.draw(stack, new TranslationTextComponent("path.adamantium.bow.unlocked"), 30, 7, 0x9AF4FF);
        toasts.getMinecraft().font.draw(stack, new TranslationTextComponent("path.adamantium.bow.bonus"), 30, 18, 0xFFFFFF);
        toasts.getMinecraft().getItemRenderer().renderAndDecorateFakeItem(new ItemStack(ArcherPath.BOW.get()), 8, 8);
        return time < 6000L ? Visibility.SHOW : Visibility.HIDE;
    }
}
