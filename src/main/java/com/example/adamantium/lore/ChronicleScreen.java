package com.example.adamantium.lore;

import com.example.adamantium.AdamantiumMod;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import net.minecraft.client.audio.SimpleSound;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.IReorderingProcessor;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.IFormattableTextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;

/** The chronicle: faction emblems, their records and a parchment page with a painted banner. */
public class ChronicleScreen extends Screen {
    static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/gui/chronicle.png");
    private static final int WIDTH = 320;
    private static final int HEIGHT = 200;
    private static final int LINES = 9;
    private static final int[] COLORS = {0xFFB040, 0x7AF0FF, 0xC89AFF, 0xFFE0A0};
    /** Number of tabs: three factions plus the Old City chronicle. */
    private static final int TABS = 4;
    /** Narrator portraits of the echo of the past, one per faction. */
    private static final ResourceLocation[] ECHO_PORTRAIT = {
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/gui/echo_warrior.png"),
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/gui/echo_keeper.png"),
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/gui/echo_faceless.png")
    };
    private static final int ECHO_WIDTH = 96;
    private static final int ECHO_HEIGHT = 120;
    private static final int ECHO_SCALE = 2;
    // Rows of the left column: ten records of the faction plus the closing entry.
    private static final int ROW_TOP = 52;
    private static final int ROW_PITCH = 12;
    private static final int ROW_HEIGHT = 11;
    private static final int ROW_SRC_HEIGHT = 18;

    private int faction;
    private int entry; // 0..RECORDS-1, or RECORDS for the closing one
    private int page;

    public ChronicleScreen(int found) {
        super(new StringTextComponent("Летопись"));
        if (found == Lore.FINALE) {
            faction = 2;
            entry = Lore.RECORDS;
        } else if (found >= Lore.OLD_CITY_BASE) {
            faction = 3;
            entry = Math.max(0, Math.min(Lore.OLD_CITY_RECORDS - 1, found - Lore.OLD_CITY_BASE));
        } else if (found >= 0) {
            faction = found / Lore.RECORDS;
            entry = found % Lore.RECORDS;
        }
    }

    /** The Old City tab has only its own records and no closing entry. */
    private int rows() {
        return faction == 3 ? Lore.OLD_CITY_RECORDS : Lore.RECORDS + 1;
    }

    private String factionName() {
        return faction == 3 ? Story.OLD_CITY_FACTION : Story.FACTIONS[faction];
    }

    private int left() {
        return (width - WIDTH) / 2;
    }

    private int top() {
        return (height - HEIGHT) / 2;
    }

    private boolean known(int faction, int index) {
        if (faction == 3) return (LoreClient.oldCityMask & 1 << index) != 0;
        return (LoreClient.mask & 1 << (faction * Lore.RECORDS + index)) != 0;
    }

    private boolean finaleKnown() {
        return (LoreClient.mask & Lore.ALL) == Lore.ALL;
    }

    private boolean open(int index) {
        if (faction == 3) return known(3, index);
        return index == Lore.RECORDS ? finaleKnown() : known(faction, index);
    }

    private boolean readable() {
        return open(entry);
    }

    private String title(int index) {
        if (faction == 3) return known(3, index) ? Story.OLD_CITY_TITLES[index] : "? ? ?";
        if (index == Lore.RECORDS) return finaleKnown() ? Story.FINAL_TITLE : "? ? ?";
        return known(faction, index) ? Story.TITLES[faction][index] : "? ? ?";
    }

    private List<IReorderingProcessor> lines() {
        String text;
        if (faction == 3) {
            text = readable()
                    ? Story.OLD_CITY_TEXTS[entry]
                    : "Эта страница ещё не найдена.\n\nЗаписи Старого города лежат в сундуках его домов и выпадают из Забытого Стража.";
        } else if (!readable()) {
            text = entry == Lore.RECORDS
                    ? "Последняя страница ещё не написана.\n\nОна откроется тому, кто соберёт все записи трёх фракций."
                    : "Эта страница ещё не найдена.\n\nЗаписи выпадают из существ этой фракции и лежат в сундуках её руин.";
        } else {
            text = entry == Lore.RECORDS ? Story.FINAL_TEXT : Story.TEXTS[faction][entry];
        }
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

    private static int rowY(int index) {
        return ROW_TOP + index * ROW_PITCH + (index >= Lore.RECORDS ? 3 : 0);
    }

    @Override
    public void render(MatrixStack stack, int mouseX, int mouseY, float partialTicks) {
        renderBackground(stack);
        int left = left();
        int top = top();
        sprite(stack, left, top, 0, 0, WIDTH, HEIGHT);

        for (int i = 0; i < TABS; i++) {
            int x = left + 8 + i * 25;
            sprite(stack, x, top + 10, i == faction ? 356 : 330, 0, 25, 25);
            if (i < 3) {
                sprite(stack, x + 2, top + 12, 330 + i * 24, 40, 22, 22);
            } else {
                itemRenderer.renderAndDecorateFakeItem(
                        new net.minecraft.item.ItemStack(Lore.OLD_CITY_RECORD.get()), x + 5, top + 15);
            }
        }
        drawCenteredString(stack, font, factionName(), left + 56, top + 39, COLORS[faction]);
        for (int i = 0; i < rows(); i++) {
            int y = top + rowY(i);
            boolean isOpen = open(i);
            int tx = left + 10;
            boolean over = mouseX >= tx && mouseX < tx + 92 && mouseY >= y && mouseY < y + ROW_HEIGHT;
            stack.pushPose();
            stack.translate(tx, y, 0.0D);
            stack.scale(1.0F, (float) ROW_HEIGHT / ROW_SRC_HEIGHT, 1.0F);
            minecraft.getTextureManager().bind(TEXTURE);
            blit(stack, 0, 0, 320, i == entry ? 90 : over ? 110 : 70, 92, ROW_SRC_HEIGHT, 512, 256);
            stack.popPose();
            String name = font.plainSubstrByWidth(title(i), 84);
            drawCenteredString(stack, font, name, left + 56, y + 1, isOpen ? 0xF0E4D0 : 0x7A6A62);
        }

        // banner of the faction (the Old City tab wears the warriors' colours)
        int banner = faction == 3 ? 0 : faction;
        minecraft.getTextureManager().bind(TEXTURE);
        net.minecraft.client.gui.AbstractGui.blit(stack, left + 111, top + 9, 412.0F, banner * 44.0F, 100, 42, 512, 256);
        net.minecraft.client.gui.AbstractGui.blit(stack, left + 211, top + 9, 412.0F, banner * 44.0F + 132.0F, 100, 42, 512, 256);

        drawCenteredString(stack, font, title(entry), left + 211, top + 57, 0xFFD36A);
        List<IReorderingProcessor> lines = lines();
        for (int i = 0; i < LINES && page * LINES + i < lines.size(); i++) {
            font.draw(stack, lines.get(page * LINES + i), left + 115, top + 73 + i * 11, 0x3A2418);
        }
        if (pages() > 1) {
            font.draw(stack, "<", left + 176, top + 181, page > 0 ? 0x8A2E10 : 0xB8A488);
            // Plain drawing without the drop shadow: on parchment the shadow sat right next to every glyph
            // and made the page numbers look doubled.
            String counter = (page + 1) + " / " + pages();
            font.draw(stack, counter, left + 211 - font.width(counter) / 2, top + 181, 0x6A4028);
            font.draw(stack, ">", left + 241, top + 181, page < pages() - 1 ? 0x8A2E10 : 0xB8A488);
        }
        super.render(stack, mouseX, mouseY, partialTicks);
        renderEcho(stack);
    }

    @Override
    public void tick() {
        if (LoreClient.echoActive()) {
            LoreClient.echoTicks++;
        } else if (LoreClient.echoFaction >= 0) {
            LoreClient.echoFaction = -1;
        }
    }

    @Override
    public void removed() {
        LoreClient.echoFaction = -1;
        super.removed();
    }

    /** A translucent narrator rises over the page in the colours of his faction, then dissolves. */
    private void renderEcho(MatrixStack stack) {
        float alpha = LoreClient.echoAlpha();
        if (alpha <= 0.0F) return;
        int f = Math.max(0, Math.min(2, LoreClient.echoFaction));
        int rgb = COLORS[f];
        int r = (rgb >> 16) & 255;
        int g = (rgb >> 8) & 255;
        int b = rgb & 255;
        // Themed backdrop: nearly black at the top, washed in the faction colour at the foot of the screen.
        int top = (tint(alpha * 0.88F) << 24) | (channel(r, 0.16F) << 16) | (channel(g, 0.16F) << 8) | channel(b, 0.22F);
        int bottom = (tint(alpha * 0.96F) << 24) | (channel(r, 0.34F) << 16) | (channel(g, 0.34F) << 8) | channel(b, 0.42F);
        fillGradient(stack, 0, 0, width, height, top, bottom);

        int drawW = ECHO_WIDTH * ECHO_SCALE;
        int drawH = ECHO_HEIGHT * ECHO_SCALE;
        int px = (width - drawW) / 2;
        int py = (height - drawH) / 2 - 14;

        // Soft halo behind the figure: a few nested translucent squares in the faction colour.
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        for (int i = 3; i >= 1; i--) {
            int grow = i * 14;
            int halo = (tint(alpha * 0.055F) << 24) | (r << 16) | (g << 8) | b;
            AbstractGui.fill(stack, px - grow, py - grow, px + drawW + grow, py + drawH + grow, halo);
        }

        minecraft.getTextureManager().bind(ECHO_PORTRAIT[f]);
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, alpha);
        stack.pushPose();
        stack.translate(px, py, 0.0D);
        stack.scale((float) ECHO_SCALE, (float) ECHO_SCALE, 1.0F);
        AbstractGui.blit(stack, 0, 0, 0, 0, ECHO_WIDTH, ECHO_HEIGHT, ECHO_WIDTH, ECHO_HEIGHT);
        stack.popPose();
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);

        if (alpha > 0.5F) {
            IFormattableTextComponent caption = new TranslationTextComponent("lore.adamantium.echo");
            drawCenteredString(stack, font, caption, width / 2, py + drawH + 8, 0xFFD36A);
            drawCenteredString(stack, font, Story.FACTIONS[f], width / 2, py + drawH + 20, COLORS[f]);
        }
    }

    private static int tint(float alpha) {
        return Math.max(0, Math.min(255, (int) (alpha * 255.0F)));
    }

    private static int channel(int value, float factor) {
        return Math.max(0, Math.min(255, (int) (value * factor)));
    }

    private void turn() {
        minecraft.getSoundManager().play(SimpleSound.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F, 1.0F));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int x = (int) mouseX - left();
        int y = (int) mouseY - top();
        for (int i = 0; i < TABS; i++) {
            if (x >= 8 + i * 25 && x < 33 + i * 25 && y >= 10 && y < 35) {
                faction = i;
                entry = 0;
                page = 0;
                turn();
                return true;
            }
        }
        for (int i = 0; i < rows(); i++) {
            int row = rowY(i);
            if (x >= 10 && x < 102 && y >= row && y < row + ROW_HEIGHT) {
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
