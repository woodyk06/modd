package com.example.adamantium.lore;

import com.example.adamantium.AdamantiumMod;
import com.mojang.blaze3d.matrix.MatrixStack;
import java.util.List;
import net.minecraft.client.audio.SimpleSound;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.IReorderingProcessor;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.StringTextComponent;

/** The chronicle: faction emblems, their records and a parchment page with a painted banner. */
public class ChronicleScreen extends Screen {
    static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/gui/chronicle.png");
    private static final int WIDTH = 320;
    private static final int HEIGHT = 200;
    private static final int LINES = 9;
    private static final int[] COLORS = {0xFFB040, 0x7AF0FF, 0xC89AFF};

    private int faction;
    private int entry; // 0..4, or 5 for the closing one
    private int page;

    public ChronicleScreen(int found) {
        super(new StringTextComponent("Летопись"));
        if (found >= 0) {
            faction = found / Lore.RECORDS;
            entry = found % Lore.RECORDS;
        }
    }

    private int left() {
        return (width - WIDTH) / 2;
    }

    private int top() {
        return (height - HEIGHT) / 2;
    }

    private boolean known(int faction, int index) {
        return (LoreClient.mask & 1 << (faction * Lore.RECORDS + index)) != 0;
    }

    private boolean complete() {
        return (LoreClient.mask & Lore.ALL) == Lore.ALL;
    }

    private boolean readable() {
        return entry == 5 ? complete() : known(faction, entry);
    }

    private String title(int index) {
        if (index == 5) return complete() ? Story.FINAL_TITLE : "? ? ?";
        return known(faction, index) ? Story.TITLES[faction][index] : "? ? ?";
    }

    private List<IReorderingProcessor> lines() {
        String text = !readable()
                ? "Эта страница ещё не найдена.\n\nЗаписи выпадают из существ этой фракции и лежат в сундуках её руин."
                : entry == 5 ? Story.FINAL_TEXT : Story.TEXTS[faction][entry];
        return font.split(new StringTextComponent(text), 192);
    }

    private int pages() {
        return Math.max(1, (lines().size() + LINES - 1) / LINES);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private void sprite(MatrixStack stack, int x, int y, int u, int v, int w, int h) {
        minecraft.getTextureManager().bind(TEXTURE);
        blit(stack, x, y, u, v, w, h, 512, 256);
    }

    @Override
    public void render(MatrixStack stack, int mouseX, int mouseY, float partialTicks) {
        renderBackground(stack);
        int left = left();
        int top = top();
        sprite(stack, left, top, 0, 0, WIDTH, HEIGHT);

        for (int i = 0; i < 3; i++) {
            int x = left + 14 + i * 29;
            sprite(stack, x, top + 10, i == faction ? 356 : 330, 0, 25, 25);
            sprite(stack, x + 2, top + 12, 330 + i * 24, 40, 22, 22);
        }
        drawCenteredString(stack, font, Story.FACTIONS[faction], left + 56, top + 39, COLORS[faction]);
        for (int i = 0; i < 6; i++) {
            int y = top + 52 + i * 21 + (i == 5 ? 6 : 0);
            boolean open = i == 5 ? complete() : known(faction, i);
            boolean over = mouseX >= left + 10 && mouseX < left + 102 && mouseY >= y && mouseY < y + 18;
            sprite(stack, left + 10, y, 320, i == entry ? 90 : over ? 110 : 70, 92, 18);
            String name = font.plainSubstrByWidth(title(i), 84);
            drawCenteredString(stack, font, name, left + 56, y + 5, open ? 0xF0E4D0 : 0x7A6A62);
        }

        // banner of the faction
        minecraft.getTextureManager().bind(TEXTURE);
        net.minecraft.client.gui.AbstractGui.blit(stack, left + 111, top + 9, 412.0F, faction * 44.0F, 100, 42, 512, 256);
        net.minecraft.client.gui.AbstractGui.blit(stack, left + 211, top + 9, 412.0F, faction * 44.0F + 132.0F, 100, 42, 512, 256);

        drawCenteredString(stack, font, title(entry), left + 211, top + 57, 0xFFD36A);
        List<IReorderingProcessor> lines = lines();
        for (int i = 0; i < LINES && page * LINES + i < lines.size(); i++) {
            font.draw(stack, lines.get(page * LINES + i), left + 115, top + 73 + i * 11, 0x3A2418);
        }
        if (pages() > 1) {
            font.draw(stack, "<", left + 176, top + 181, page > 0 ? 0x8A2E10 : 0xB8A488);
            drawCenteredString(stack, font, (page + 1) + " / " + pages(), left + 211, top + 181, 0x6A4028);
            font.draw(stack, ">", left + 241, top + 181, page < pages() - 1 ? 0x8A2E10 : 0xB8A488);
        }
        super.render(stack, mouseX, mouseY, partialTicks);
    }

    private void turn() {
        minecraft.getSoundManager().play(SimpleSound.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F, 1.0F));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int x = (int) mouseX - left();
        int y = (int) mouseY - top();
        for (int i = 0; i < 3; i++) {
            if (x >= 14 + i * 29 && x < 39 + i * 29 && y >= 10 && y < 35) {
                faction = i;
                entry = 0;
                page = 0;
                turn();
                return true;
            }
        }
        for (int i = 0; i < 6; i++) {
            int row = 52 + i * 21 + (i == 5 ? 6 : 0);
            if (x >= 10 && x < 102 && y >= row && y < row + 18) {
                entry = i;
                page = 0;
                turn();
                return true;
            }
        }
        if (y >= 176 && y < 194) {
            if (x >= 166 && x < 190 && page > 0) {
                page--;
                turn();
                return true;
            }
            if (x >= 232 && x < 256 && page < pages() - 1) {
                page++;
                turn();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        int next = Math.max(0, Math.min(pages() - 1, page - (int) Math.signum(delta)));
        if (next != page) {
            page = next;
            turn();
        }
        return true;
    }
}
