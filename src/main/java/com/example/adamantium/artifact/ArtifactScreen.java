package com.example.adamantium.artifact;

import com.example.adamantium.path.PathNetwork;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TranslationTextComponent;

/** Separate "Artifacts" window: six slots in three rows of two. */
public class ArtifactScreen extends Screen {
    private static final int SLOT = 18;
    private static final int GAP = 4;
    private final Screen parent;

    public ArtifactScreen(Screen parent) {
        super(new TranslationTextComponent("artifact.adamantium.label"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        PathNetwork.requestArtifacts();
        addButton(new Button(width / 2 - 35, height - 28, 70, 20, new TranslationTextComponent("gui.back"),
                b -> onClose()));
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private int gridX() {
        return width / 2 - (SLOT * 2 + GAP) / 2;
    }

    private int gridY() {
        return height / 2 - (SLOT * 3 + GAP * 2) / 2 + 4;
    }

    private int slotX(int index) {
        return gridX() + (index % 2) * (SLOT + GAP);
    }

    private int slotY(int index) {
        return gridY() + (index / 2) * (SLOT + GAP);
    }

    private int hovered(double mouseX, double mouseY) {
        for (int i = 0; i < ArtifactData.SLOTS; i++) {
            int x = slotX(i);
            int y = slotY(i);
            if (mouseX >= x && mouseX < x + SLOT && mouseY >= y && mouseY < y + SLOT) return i;
        }
        return -1;
    }

    @Override
    public void render(MatrixStack matrix, int mouseX, int mouseY, float partialTicks) {
        renderBackground(matrix);
        Minecraft mc = Minecraft.getInstance();
        TranslationTextComponent title = new TranslationTextComponent("artifact.adamantium.label");
        int titleY = gridY() - 26;
        mc.font.drawShadow(matrix, title, (width - mc.font.width(title)) / 2.0F, titleY, 0xFFE8C06A);
        TranslationTextComponent hint = new TranslationTextComponent("artifact.adamantium.hint");
        mc.font.draw(matrix, hint, (width - mc.font.width(hint)) / 2.0F, titleY + 12, 0xFFB8B0C8);
        for (int i = 0; i < ArtifactData.SLOTS; i++) {
            int x = slotX(i);
            int y = slotY(i);
            boolean hover = mouseX >= x && mouseX < x + SLOT && mouseY >= y && mouseY < y + SLOT;
            AbstractGui.fill(matrix, x, y, x + SLOT, y + SLOT, 0xFF17131F);
            AbstractGui.fill(matrix, x, y, x + SLOT, y + 1, 0xFF8A7AA8);
            AbstractGui.fill(matrix, x, y, x + 1, y + SLOT, 0xFF8A7AA8);
            AbstractGui.fill(matrix, x, y + SLOT - 1, x + SLOT, y + SLOT, 0xFF0B0910);
            AbstractGui.fill(matrix, x + SLOT - 1, y, x + SLOT, y + SLOT, 0xFF0B0910);
            if (hover) AbstractGui.fill(matrix, x + 1, y + 1, x + SLOT - 1, y + SLOT - 1, 0x33FFFFFF);
            ItemStack stack = ArtifactClient.getSlot(i);
            if (!stack.isEmpty()) {
                mc.getItemRenderer().renderAndDecorateFakeItem(stack, x + 1, y + 1);
            }
        }
        int hovered = hovered(mouseX, mouseY);
        if (hovered >= 0 && !ArtifactClient.getSlot(hovered).isEmpty()) {
            ItemStack stack = ArtifactClient.getSlot(hovered);
            renderComponentTooltip(matrix, stack.getTooltipLines(mc.player,
                    mc.options.advancedItemTooltips ? net.minecraft.client.util.ITooltipFlag.TooltipFlags.ADVANCED
                            : net.minecraft.client.util.ITooltipFlag.TooltipFlags.NORMAL), mouseX, mouseY);
        }
        super.render(matrix, mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) return true;
        if (button == 0) {
            int slot = hovered(mouseX, mouseY);
            if (slot >= 0) {
                PathNetwork.clickArtifact(slot);
                return true;
            }
        }
        return false;
    }
}
