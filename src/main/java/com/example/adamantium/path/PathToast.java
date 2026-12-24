package com.example.adamantium.path;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.toasts.IToast;
import net.minecraft.client.gui.toasts.ToastGui;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TranslationTextComponent;

/** "Stage unlocked" popup, shown like an achievement. */
public class PathToast implements IToast {
    private final int stage;

    public PathToast(int stage) {
        this.stage = stage;
    }

    @Override
    public Visibility render(MatrixStack stack, ToastGui toasts, long time) {
        toasts.getMinecraft().getTextureManager().bind(PathScreen.TEXTURE);
        toasts.blit(stack, 0, 0, 0, 222, 160, 32);
        toasts.getMinecraft().font.draw(stack, new TranslationTextComponent("path.adamantium.unlocked", stage), 30, 7, 0xFFC84A);
        toasts.getMinecraft().font.draw(stack,
                stage == 5 ? new TranslationTextComponent("path.adamantium.storm.toast")
                        : new TranslationTextComponent("path.adamantium.bonus", SwordPath.BONUS[stage - 1]), 30, 18, 0xFFFFFF);
        toasts.getMinecraft().getItemRenderer().renderAndDecorateFakeItem(new ItemStack(PathScreen.icon(stage - 1)), 8, 8);
        return time < 6000L ? Visibility.SHOW : Visibility.HIDE;
    }
}
