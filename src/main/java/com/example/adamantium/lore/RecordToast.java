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
        boolean oldCity = found >= Lore.OLD_CITY_BASE;
        int faction = oldCity ? 3 : found == Lore.FINALE ? 2 : found / Lore.RECORDS;
        String title = oldCity ? Story.OLD_CITY_TITLES[found - Lore.OLD_CITY_BASE]
                : found == Lore.FINALE ? Story.FINAL_TITLE : Story.TITLES[faction][found % Lore.RECORDS];
        if (oldCity) {
            toasts.getMinecraft().getItemRenderer().renderAndDecorateFakeItem(
                    new net.minecraft.item.ItemStack(Lore.OLD_CITY_RECORD.get()), 8, 8);
        } else {
            net.minecraft.client.gui.AbstractGui.blit(stack, 5, 5, 330.0F + faction * 24, 40.0F,
                    22, 22, 512, 256);
        }
        toasts.getMinecraft().font.draw(stack, new TranslationTextComponent("lore.adamantium.new"), 31, 7, 0xFFD36A);
        toasts.getMinecraft().font.draw(stack, title, 31, 18, 0xFFFFFF);
        return time < 5000L ? Visibility.SHOW : Visibility.HIDE;
    }
}
