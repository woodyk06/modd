package com.example.adamantium.path;

import com.example.adamantium.dark.DarkRegistry;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.toasts.IToast;
import net.minecraft.client.gui.toasts.ToastGui;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TranslationTextComponent;

public class ArcherToast implements IToast {
    private final int stage;

    public ArcherToast(int stage) {
        this.stage = stage;
    }

    @Override
    public Visibility render(MatrixStack stack, ToastGui toasts, long time) {
        toasts.getMinecraft().getTextureManager().bind(PathScreen.TEXTURE);
        toasts.blit(stack, 0, 0, 0, 222, 160, 32);
        toasts.getMinecraft().font.draw(stack, new TranslationTextComponent("path.adamantium.bow.unlocked", stage), 30, 7, 0x9AF4FF);
        toasts.getMinecraft().font.draw(stack,
                new TranslationTextComponent("path.adamantium.bow.bonus", ArcherPath.BONUS[Math.min(stage, ArcherPath.BONUS.length) - 1]),
                30, 18, 0xFFFFFF);
        Item icon = stage >= 2 ? DarkRegistry.BOW.get() : ArcherPath.BOW.get();
        toasts.getMinecraft().getItemRenderer().renderAndDecorateFakeItem(new ItemStack(icon), 8, 8);
        return time < 6000L ? Visibility.SHOW : Visibility.HIDE;
    }
}
