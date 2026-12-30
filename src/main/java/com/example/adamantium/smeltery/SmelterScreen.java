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
    private static final int BOOK_WIDTH = 92;
    private static final int BOOK_ROWS = 4;
    private boolean bookOpen;
    private int bookScroll;

    public SmelterScreen(SmelterContainer container, PlayerInventory inv, ITextComponent title) {
        super(container, inv, title);
    }

    @Override
    protected void init() {
        super.init();
        // make room for the recipe book
        if (bookOpen) leftPos += BOOK_WIDTH / 2;
        addButton(new Button(leftPos + 122, topPos + 58, 46, 20,
                new TranslationTextComponent("container.adamantium.recipe_book"), b -> {
                    bookOpen = !bookOpen;
                    init(minecraft, width, height);
                }));
    }

    private int bookX() {
        return leftPos - BOOK_WIDTH - 2;
    }

    private boolean inBook(double x, double y) {
        return bookOpen && x >= bookX() && x < bookX() + BOOK_WIDTH && y >= topPos && y < topPos + 166;
    }

    @Override
    public void render(MatrixStack stack, int mouseX, int mouseY, float partialTicks) {
        renderBackground(stack);
        super.render(stack, mouseX, mouseY, partialTicks);
        ItemStack hovered = bookOpen ? renderBook(stack, mouseX, mouseY) : ItemStack.EMPTY;
        renderTooltip(stack, mouseX, mouseY);
        if (!hovered.isEmpty()) renderTooltip(stack, hovered, mouseX, mouseY);
    }

    /** Each row shows the whole recipe: what goes in, how much, what comes out and how long it takes. */
    private ItemStack renderBook(MatrixStack stack, int mouseX, int mouseY) {
        fill(stack, bookX(), topPos, bookX() + BOOK_WIDTH, topPos + 166, 0xFF2A2030);
        fill(stack, bookX() + 1, topPos + 1, bookX() + BOOK_WIDTH - 1, topPos + 165, 0xFFC6C6C6);
        font.draw(stack, new TranslationTextComponent("container.adamantium.recipes"), bookX() + 6, topPos + 6, 0x404040);
        ItemStack hovered = ItemStack.EMPTY;
        List<SmelterRecipe> recipes = SmelterRecipe.all(minecraft.level);
        int maxScroll = Math.max(0, recipes.size() - BOOK_ROWS);
        if (bookScroll > maxScroll) bookScroll = maxScroll;
        if (bookScroll < 0) bookScroll = 0;
        if (maxScroll > 0) {
            String page = (bookScroll + 1) + "/" + (maxScroll + 1);
            font.draw(stack, page, bookX() + BOOK_WIDTH - 4 - font.width(page), topPos + 6, 0x404040);
        }
        for (int i = 0; i < BOOK_ROWS; i++) {
            int index = bookScroll + i;
            if (index >= recipes.size()) break;
            SmelterRecipe recipe = recipes.get(index);
            int y = topPos + 18 + i * 36;
            boolean over = mouseX >= bookX() + 3 && mouseX < bookX() + BOOK_WIDTH - 3 && mouseY >= y && mouseY < y + 34;
            fill(stack, bookX() + 3, y, bookX() + BOOK_WIDTH - 3, y + 34, over ? 0xFFF0A050 : 0xFF8B8B8B);
            ItemStack[] options = recipe.getIngredient().getItems();
            ItemStack input = options.length > 0 ? options[0].copy() : ItemStack.EMPTY;
            input.setCount(recipe.getCount());
            itemRenderer.renderAndDecorateItem(input, bookX() + 8, y + 4);
            itemRenderer.renderGuiItemDecorations(font, input, bookX() + 8, y + 4);
            font.draw(stack, "->", bookX() + 38, y + 8, 0xFFFFFF);
            itemRenderer.renderAndDecorateItem(recipe.getResultItem(), bookX() + 64, y + 4);
            font.draw(stack, new TranslationTextComponent("container.adamantium.smelt_time", recipe.getTime() / 20),
                    bookX() + 8, y + 23, 0xFFFFFF);
            if (mouseY >= y + 4 && mouseY < y + 20) {
                if (mouseX >= bookX() + 8 && mouseX < bookX() + 24) hovered = input;
                if (mouseX >= bookX() + 64 && mouseX < bookX() + 80) hovered = recipe.getResultItem();
            }
        }
        return hovered;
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
        int index = bookScroll + (int) (mouseY - topPos - 18) / 36;
        if (mouseY >= topPos + 18 && index < SmelterRecipe.all(minecraft.level).size() && index < bookScroll + BOOK_ROWS) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, index);
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (inBook(mouseX, mouseY)) {
            int maxScroll = Math.max(0, SmelterRecipe.all(minecraft.level).size() - BOOK_ROWS);
            int next = Math.max(0, Math.min(maxScroll, bookScroll - (int) Math.signum(delta)));
            if (next != bookScroll) bookScroll = next;
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int button) {
        return !inBook(mouseX, mouseY) && super.hasClickedOutside(mouseX, mouseY, guiLeft, guiTop, button);
    }
}
