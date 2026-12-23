package com.example.adamantium.smeltery;

import com.example.adamantium.AdamantiumMod;
import com.mojang.blaze3d.matrix.MatrixStack;
import java.util.List;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;

public class SmelterScreen extends ContainerScreen<SmelterContainer> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/gui/smelter.png");
    private static final int BOOK_WIDTH = 58;
    private boolean bookOpen;

    public SmelterScreen(SmelterContainer container, PlayerInventory inv, ITextComponent title) {
        super(container, inv, title);
    }

    @Override
    protected void init() {
        super.init();
        addButton(new Button(leftPos + 122, topPos + 58, 46, 20,
                new TranslationTextComponent("container.adamantium.recipe_book"), b -> bookOpen = !bookOpen));
    }

    private int bookX() {
        return leftPos - BOOK_WIDTH - 2;
    }

    private boolean inBook(double x, double y) {
        return bookOpen && x >= bookX() && x < bookX() + BOOK_WIDTH && y >= topPos && y < topPos + 130;
    }

    @Override
    public void render(MatrixStack stack, int mouseX, int mouseY, float partialTicks) {
        renderBackground(stack);
        super.render(stack, mouseX, mouseY, partialTicks);
        ItemStack hovered = ItemStack.EMPTY;
        if (bookOpen) {
            fill(stack, bookX(), topPos, bookX() + BOOK_WIDTH, topPos + 130, 0xFF2A2030);
            fill(stack, bookX() + 1, topPos + 1, bookX() + BOOK_WIDTH - 1, topPos + 129, 0xFFC6C6C6);
            List<SmelterRecipe> recipes = SmelterRecipe.all(minecraft.level);
            for (int i = 0; i < recipes.size() && i < 21; i++) {
                int x = bookX() + 2 + i % 3 * 18;
                int y = topPos + 2 + i / 3 * 18;
                boolean over = mouseX >= x && mouseX < x + 18 && mouseY >= y && mouseY < y + 18;
                fill(stack, x, y, x + 18, y + 18, over ? 0xFFFFFFFF : 0xFF8B8B8B);
                itemRenderer.renderAndDecorateItem(recipes.get(i).getResultItem(), x + 1, y + 1);
                if (over) hovered = recipes.get(i).getResultItem();
            }
        }
        renderTooltip(stack, mouseX, mouseY);
        if (!hovered.isEmpty()) renderTooltip(stack, hovered, mouseX, mouseY);
    }

    @Override
    protected void renderBg(MatrixStack stack, float partialTicks, int mouseX, int mouseY) {
        minecraft.getTextureManager().bind(TEXTURE);
        blit(stack, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        int progress = menu.getProgress();
        if (progress > 0) {
            blit(stack, leftPos + 68, topPos + 35, 176, 0, 40 * progress / menu.getTotal(), 16);
            int frame = (int) (System.currentTimeMillis() / 150 % 3);
            blit(stack, leftPos + 45, topPos + 56, 176 + frame * 16, 18, 14, 14);
        }
    }

    @Override
    protected void renderLabels(MatrixStack stack, int mouseX, int mouseY) {
        super.renderLabels(stack, mouseX, mouseY);
        if (menu.getProgress() > 0) {
            int seconds = (menu.getTotal() - menu.getProgress()) / (20 * menu.getSpeed()) + 1;
            String text = String.format("%d:%02d", seconds / 60, seconds % 60)
                    + (menu.getSpeed() > 1 ? "  x" + menu.getSpeed() : "");
            font.draw(stack, text, 70, 55, 0x404040);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!inBook(mouseX, mouseY)) return super.mouseClicked(mouseX, mouseY, button);
        int column = (int) (mouseX - bookX() - 2) / 18;
        int row = (int) (mouseY - topPos - 2) / 18;
        int index = row * 3 + column;
        if (column >= 0 && column < 3 && row >= 0 && index < SmelterRecipe.all(minecraft.level).size()) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, index);
        }
        return true;
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int button) {
        return !inBook(mouseX, mouseY) && super.hasClickedOutside(mouseX, mouseY, guiLeft, guiTop, button);
    }
}
