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
    private static final ResourceLocation INVENTORY =
            new ResourceLocation("textures/gui/container/inventory.png");
    private Button hatchButton;

    public DragonIncubatorScreen(DragonIncubatorContainer container, PlayerInventory inv, ITextComponent title) {
        super(container, inv, title);
    }

    @Override
    protected void init() {
        super.init();
        hatchButton = addButton(new Button(leftPos + 50, topPos + 62, 76, 16,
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
        // Draw slot frames from the vanilla container sheet: player inventory and the single egg slot.
        minecraft.getTextureManager().bind(INVENTORY);
        blit(stack, leftPos + 7, topPos + 83, 7, 83, 162, 54);
        blit(stack, leftPos + 7, topPos + 141, 7, 141, 162, 18);
        blit(stack, leftPos + 79, topPos + 25, 7, 83, 18, 18);
        int progress = menu.getProgress();
        int total = menu.getTotal();
        fill(stack, leftPos + 58, topPos + 47, leftPos + 112, topPos + 57, 0xFF373737);
        if (progress > 0) {
            int width = Math.min(52, 52 * progress / total);
            fill(stack, leftPos + 59, topPos + 48, leftPos + 59 + width, topPos + 56,
                    progress >= total ? 0xFF7CFC00 : 0xFFB76BFF);
        }
    }

    @Override
    protected void renderLabels(MatrixStack stack, int mouseX, int mouseY) {
        super.renderLabels(stack, mouseX, mouseY);
        int progress = menu.getProgress();
        int total = menu.getTotal();
        String percent = Math.min(100, 100 * progress / total) + "%";
        drawCenteredString(stack, font, percent, 85, 48, 0xFFFFFF);
    }
}
