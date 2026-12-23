package com.example.adamantium;

import java.util.List;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;

public class BigScreen extends ContainerScreen<BigContainer> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/gui/big_table.png");

    private static final int BOOK_WIDTH = 58;
    private boolean bookOpen;
    private int page;
    private BigRecipe selected;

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
        renderGhost(stack);
        ItemStack hovered = bookOpen ? renderBook(stack, mouseX, mouseY) : ItemStack.EMPTY;
        renderTooltip(stack, mouseX, mouseY);
        if (!hovered.isEmpty()) renderTooltip(stack, hovered, mouseX, mouseY);
    }

    @Override
    protected void init() {
        super.init();
        addButton(new Button(leftPos + 122, topPos + 20, 48, 20,
                new TranslationTextComponent("container.adamantium.recipe_book"), button -> {
                    bookOpen = !bookOpen;
                    if (!bookOpen) selected = null;
                }));
    }

    private int bookX() {
        return leftPos - BOOK_WIDTH - 2;
    }

    private boolean inBook(double x, double y) {
        return bookOpen && x >= bookX() && x < bookX() + BOOK_WIDTH && y >= topPos && y < topPos + 146;
    }

    private ItemStack renderBook(MatrixStack stack, int mouseX, int mouseY) {
        fill(stack, bookX(), topPos, bookX() + BOOK_WIDTH, topPos + 146, 0xFF373737);
        fill(stack, bookX() + 1, topPos + 1, bookX() + BOOK_WIDTH - 1, topPos + 145, 0xFFC6C6C6);
        ItemStack hovered = ItemStack.EMPTY;
        List<BigRecipe> recipes = BigRecipe.all(minecraft.level);
        font.draw(stack, "<", bookX() + 5, topPos + 133, 0x202020);
        font.draw(stack, (page + 1) + "/" + pages(recipes), bookX() + 19, topPos + 133, 0x404040);
        font.draw(stack, ">", bookX() + BOOK_WIDTH - 10, topPos + 133, 0x202020);
        for (int i = 0; i < 21 && page * 21 + i < recipes.size(); i++) {
            BigRecipe recipe = recipes.get(page * 21 + i);
            int x = bookX() + 2 + i % 3 * 18;
            int y = topPos + 2 + i / 3 * 18;
            boolean over = mouseX >= x && mouseX < x + 18 && mouseY >= y && mouseY < y + 18;
            int color = selected != null && selected.getId().equals(recipe.getId())
                    ? 0xFFF07A1E : over ? 0xFFFFFFFF : 0xFF8B8B8B;
            fill(stack, x, y, x + 18, y + 18, color);
            itemRenderer.renderAndDecorateItem(recipe.getResultItem(), x + 1, y + 1);
            if (over) hovered = recipe.getResultItem();
        }
        return hovered;
    }

    private static int pages(List<BigRecipe> recipes) {
        return Math.max(1, (recipes.size() + 20) / 21);
    }

    /** Faded items show where the missing ingredients go. */
    private void renderGhost(MatrixStack stack) {
        if (selected == null) return;
        for (int i = 0; i < 36; i++) {
            Ingredient need = selected.getCells().get(i);
            if (need == Ingredient.EMPTY || need.getItems().length == 0 || menu.getSlot(i + 1).hasItem()) continue;
            int x = leftPos + 8 + i % 6 * 18;
            int y = topPos + 18 + i / 6 * 18;
            itemRenderer.renderAndDecorateFakeItem(need.getItems()[0], x, y);
            RenderSystem.depthFunc(516);
            fill(stack, x, y, x + 16, y + 16, 0x90C6C6C6);
            RenderSystem.depthFunc(515);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!inBook(mouseX, mouseY)) return super.mouseClicked(mouseX, mouseY, button);
        List<BigRecipe> recipes = BigRecipe.all(minecraft.level);
        if (mouseY >= topPos + 130) {
            int step = mouseX < bookX() + BOOK_WIDTH / 2 ? -1 : 1;
            page = (page + step + pages(recipes)) % pages(recipes);
            return true;
        }
        int column = (int) (mouseX - bookX() - 2) / 18;
        int row = (int) (mouseY - topPos - 2) / 18;
        int index = row * 3 + column;
        if (column >= 0 && column < 3 && row >= 0 && index < 21 && page * 21 + index < recipes.size()) {
            index += page * 21;
            selected = recipes.get(index);
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, index);
        }
        return true;
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int button) {
        return !inBook(mouseX, mouseY) && super.hasClickedOutside(mouseX, mouseY, guiLeft, guiTop, button);
    }

    @Override
    protected void renderLabels(MatrixStack stack, int mouseX, int mouseY) {
        super.renderLabels(stack, mouseX, mouseY);
        int progress = menu.getProgress();
        fill(stack, 118, 86, 170, 94, 0xFF373737);
        fill(stack, 119, 87, 119 + 50 * progress / menu.getTotal(), 93, 0xFFF07A1E);
        if (progress > 0) {
            int seconds = (menu.getTotal() - progress) / (20 * menu.getSpeed()) + 1;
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
