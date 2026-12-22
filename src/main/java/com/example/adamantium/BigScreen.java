package com.example.adamantium;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;

public class BigScreen extends ContainerScreen<BigContainer> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/gui/big_table.png");

    public BigScreen(BigContainer container, PlayerInventory inv, ITextComponent title) {
        super(container, inv, title);
        imageWidth = 176;
        imageHeight = 222;
        inventoryLabelY = 128;
    }

    @Override
    public void render(MatrixStack stack, int mouseX, int mouseY, float partialTicks) {
        renderBackground(stack);
        super.render(stack, mouseX, mouseY, partialTicks);
        renderTooltip(stack, mouseX, mouseY);
    }

    @Override
    protected void renderLabels(MatrixStack stack, int mouseX, int mouseY) {
        super.renderLabels(stack, mouseX, mouseY);
        int progress = menu.getProgress();
        fill(stack, 118, 86, 170, 94, 0xFF373737);
        fill(stack, 119, 87, 119 + 50 * progress / BigTableTile.CRAFT_TICKS, 93, 0xFFF07A1E);
        if (progress > 0) {
            int seconds = (BigTableTile.CRAFT_TICKS - progress) / (20 * menu.getSpeed()) + 1;
            font.draw(stack, String.format("%d:%02d", seconds / 60, seconds % 60), 133, 98, 0x404040);
            if (menu.getSpeed() > 1) font.draw(stack, "x" + menu.getSpeed(), 137, 109, 0xC4461A);
        }
    }

    @Override
    protected void renderBg(MatrixStack stack, float partialTicks, int mouseX, int mouseY) {
        minecraft.getTextureManager().bind(TEXTURE);
        blit(stack, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }
}
