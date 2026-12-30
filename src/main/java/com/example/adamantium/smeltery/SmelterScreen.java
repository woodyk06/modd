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
    private static final int ROW_PITCH = 32;
    private static final int ROW_HEIGHT = 30;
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
        font.draw(stack, new TranslationTextComponent("container.adamantium.recipes"), bookX() + 5, topPos + 5, 0x404040);
        ItemStack hovered = ItemStack.EMPTY;
        List<SmelterRecipe> recipes = SmelterRecipe.all(minecraft.level);
        int pages = Math.max(1, (recipes.size() + BOOK_ROWS - 1) / BOOK_ROWS);
        int maxPage = pages - 1;
        if (bookScroll > maxPage) bookScroll = maxPage;
        if (bookScroll < 0) bookScroll = 0;
        for (int i = 0; i < BOOK_ROWS; i++) {
            int index = bookScroll * BOOK_ROWS + i;
            if (index >= recipes.size()) break;
            SmelterRecipe recipe = recipes.get(index);
            int y = topPos + 18 + i * ROW_PITCH;
            boolean over = mouseX >= bookX() + 3 && mouseX < bookX() + BOOK_WIDTH - 3 && mouseY >= y && mouseY < y + ROW_HEIGHT;
            fill(stack, bookX() + 3, y, bookX() + BOOK_WIDTH - 3, y + ROW_HEIGHT, over ? 0xFFF0A050 : 0xFF8B8B8B);
            ItemStack[] options = recipe.getIngredient().getItems();
            ItemStack input = options.length > 0 ? options[0].copy() : ItemStack.EMPTY;
            input.setCount(recipe.getCount());
            itemRenderer.renderAndDecorateItem(input, bookX() + 8, y + 3);
            itemRenderer.renderGuiItemDecorations(font, input, bookX() + 8, y + 3);
            font.draw(stack, "->", bookX() + 38, y + 7, 0xFFFFFF);
            itemRenderer.renderAndDecorateItem(recipe.getResultItem(), bookX() + 64, y + 3);
            font.draw(stack, new TranslationTextComponent("container.adamantium.smelt_time", recipe.getTime() / 20),
                    bookX() + 8, y + 19, 0xFFFFFF);
            if (mouseY >= y + 3 && mouseY < y + 19) {
                if (mouseX >= bookX() + 8 && mouseX < bookX() + 24) hovered = input;
                if (mouseX >= bookX() + 64 && mouseX < bookX() + 80) hovered = recipe.getResultItem();
            }
        }
        // footer: page arrows and the page counter; the wheel over the book works too
        int footerY = topPos + 148;
        fill(stack, bookX() + 3, footerY, bookX() + BOOK_WIDTH - 3, footerY + 16, 0xFF8B8B8B);
        if (maxPage > 0) {
            boolean upOver = mouseX >= bookX() + 6 && mouseX < bookX() + 26 && mouseY >= footerY && mouseY < footerY + 16;
            boolean downOver = mouseX >= bookX() + BOOK_WIDTH - 26 && mouseX < bookX() + BOOK_WIDTH - 6 && mouseY >= footerY && mouseY < footerY + 16;
            drawCenteredString(stack, font, "^", bookX() + 16, footerY + 4, upOver && bookScroll > 0 ? 0xFFFF60 : bookScroll > 0 ? 0xFFFFFF : 0x707070);
            drawCenteredString(stack, font, "v", bookX() + BOOK_WIDTH - 16, footerY + 4, downOver && bookScroll < maxPage ? 0xFFFF60 : bookScroll < maxPage ? 0xFFFFFF : 0x707070);
            String page = (bookScroll + 1) + "/" + pages;
            drawCenteredString(stack, font, page, bookX() + BOOK_WIDTH / 2, footerY + 4, 0xFFFFFF);
        } else {
            drawCenteredString(stack, font, "-", bookX() + BOOK_WIDTH / 2, footerY + 4, 0xFFFFFF);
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
        List<SmelterRecipe> recipes = SmelterRecipe.all(minecraft.level);
        int pages = Math.max(1, (recipes.size() + BOOK_ROWS - 1) / BOOK_ROWS);
        int maxPage = pages - 1;
        int footerY = topPos + 148;
        if (mouseY >= footerY && mouseY < footerY + 16) {
            if (mouseX < bookX() + 30 && bookScroll > 0) {
                bookScroll--;
            } else if (mouseX >= bookX() + BOOK_WIDTH - 30 && bookScroll < maxPage) {
                bookScroll++;
            }
            return true;
        }
        int row = (int) ((mouseY - topPos - 18) / ROW_PITCH);
        int index = bookScroll * BOOK_ROWS + row;
        if (row >= 0 && row < BOOK_ROWS && mouseY >= topPos + 18 && mouseY < topPos + 18 + row * ROW_PITCH + ROW_HEIGHT
                && index < recipes.size()) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, index);
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (inBook(mouseX, mouseY)) {
            int size = SmelterRecipe.all(minecraft.level).size();
            int pages = Math.max(1, (size + BOOK_ROWS - 1) / BOOK_ROWS);
            int next = Math.max(0, Math.min(pages - 1, bookScroll - (int) Math.signum(delta)));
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
