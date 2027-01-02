package com.example.adamantium.dragon;

import com.example.adamantium.AdamantiumMod;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;

public class DragonIncubatorScreen extends ContainerScreen<DragonIncubatorContainer> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/gui/incubator.png");
    private Button hatchButton;

    public DragonIncubatorScreen(DragonIncubatorContainer container, PlayerInventory inv, ITextComponent title) {
        super(container, inv, title);
    }

    @Override
    protected void init() {
        super.init();
        hatchButton = addButton(new Button(leftPos + 58, topPos + 62, 60, 16,
                new TranslationTextComponent("container.adamantium.incubator.hatch"),
                b -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0)));
    }

    @Override
    public void render(MatrixStack stack, int mouseX, int mouseY, float partialTicks) {
        boolean ready = menu.isReady();
        hatchButton.visible = ready;
        hatchButton.active = ready;
        renderBackground(stack);
        super.render(stack, mouseX, mouseY, partialTicks);
        renderTooltip(stack, mouseX, mouseY);
    }

    @Override
    protected void renderBg(MatrixStack stack, float partialTicks, int mouseX, int mouseY) {
        minecraft.getTextureManager().bind(TEXTURE);
        blit(stack, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        int progress = menu.getProgress();
        int total = menu.getTotal();
        fill(stack, leftPos + 58, topPos + 50, leftPos + 112, topPos + 57, 0xFF373737);
        if (progress > 0) {
            int width = Math.min(52, 52 * progress / total);
            fill(stack, leftPos + 59, topPos + 51, leftPos + 59 + width, topPos + 56,
                    progress >= total ? 0xFF7CFC00 : 0xFFB76BFF);
        }
    }

    @Override
    protected void renderLabels(MatrixStack stack, int mouseX, int mouseY) {
        super.renderLabels(stack, mouseX, mouseY);
        int progress = menu.getProgress();
        int total = menu.getTotal();
        String percent = Math.min(100, 100 * progress / total) + "%";
        font.draw(stack, percent, 116, 50, 0x404040);
    }
}
