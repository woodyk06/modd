package com.example.adamantium.artifact;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;

/** The "Artifacts" button under the Progression button on the inventory screen. */
public class InventoryArtifactButton extends Button {
    private final ContainerScreen<?> screen;

    public InventoryArtifactButton(ContainerScreen<?> screen) {
        super(0, 0, 74, 20, StringTextComponent.EMPTY, b -> Minecraft.getInstance()
                .setScreen(new ArtifactScreen(screen)));
        this.screen = screen;
    }

    @Override
    public void render(MatrixStack stack, int mouseX, int mouseY, float partialTicks) {
        boolean centred = Math.abs(screen.getGuiLeft() - (screen.width - screen.getXSize()) / 2) < 3;
        x = centred ? screen.getGuiLeft() - 80 : 30;
        y = screen.getGuiTop() + 30;
        super.render(stack, mouseX, mouseY, partialTicks);
    }

    @Override
    public void renderButton(MatrixStack stack, int mouseX, int mouseY, float partialTicks) {
        fill(stack, x, y, x + width, y + height, isHovered() ? 0xFF5A4A22 : 0xFF2A2236);
        fill(stack, x, y, x + width, y + 1, 0xFF8A7AA8);
        fill(stack, x, y + height - 1, x + width, y + height, 0xFF14101C);
        fill(stack, x, y, x + 1, y + height, 0xFF8A7AA8);
        fill(stack, x + width - 1, y, x + width, y + height, 0xFF14101C);
        Minecraft minecraft = Minecraft.getInstance();
        TranslationTextComponent label = new TranslationTextComponent("artifact.adamantium.label");
        int color = isHovered() ? 0xFFFFD36A : 0xFFE8E0F0;
        minecraft.font.draw(stack, label, x + (width - minecraft.font.width(label)) / 2.0F, y + 6.0F, color);
    }
}
