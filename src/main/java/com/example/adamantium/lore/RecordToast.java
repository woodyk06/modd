package com.example.adamantium.lore;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.toasts.IToast;
import net.minecraft.client.gui.toasts.ToastGui;
import net.minecraft.util.text.TranslationTextComponent;

public class RecordToast implements IToast {
    private final int found;

    public RecordToast(int found) {
        this.found = found;
    }

    @Override
    public Visibility render(MatrixStack stack, ToastGui toasts, long time) {
        toasts.getMinecraft().getTextureManager().bind(ChronicleScreen.TEXTURE);
        net.minecraft.client.gui.AbstractGui.blit(stack, 0, 0, 0.0F, 204.0F, 160, 32, 512, 256);
        net.minecraft.client.gui.AbstractGui.blit(stack, 5, 5, 330.0F + found / Lore.RECORDS * 24, 40.0F,
                22, 22, 512, 256);
        toasts.getMinecraft().font.draw(stack, new TranslationTextComponent("lore.adamantium.new"), 31, 7, 0xFFD36A);
        toasts.getMinecraft().font.draw(stack, Story.TITLES[found / Lore.RECORDS][found % Lore.RECORDS], 31, 18, 0xFFFFFF);
        return time < 5000L ? Visibility.SHOW : Visibility.HIDE;
    }
}
