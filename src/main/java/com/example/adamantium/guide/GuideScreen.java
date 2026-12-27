package com.example.adamantium.guide;

import com.example.adamantium.AdamantiumMod;
import com.mojang.blaze3d.matrix.MatrixStack;
import java.util.List;
import net.minecraft.client.audio.SimpleSound;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IReorderingProcessor;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.registries.ForgeRegistries;

/** The guide: chapters on the left, a parchment page on the right. All text lives in the lang files. */
public class GuideScreen extends Screen {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/gui/guide.png");
    private static final int WIDTH = 304;
    private static final int HEIGHT = 196;
    private static final int LINES = 11;
    // thirteen chapters share the left column: 8 + 12 * 14 + 15 = 191, inside the 196 px book panel
    private static final int ROW_TOP = 8;
    private static final int ROW_PITCH = 14;
    private static final int ROW_HEIGHT = 14;

    // chapter keys: titles are guide.adamantium.<key>.title, texts guide.adamantium.<key>.text
    private static final String[] CHAPTERS = {
            "start",
            "ore",
            "gear",
            "big_table",
            "smeltery",
            "fates",
            "paths",
            "golems",
            "dark_demon",
            "ruins",
            "demon_lord",
            "sealed_passage",
            "oldcity"
    };
    private static final String[][] ICONS = {
            {"adamantium_ingot"},
            {"adamantium_ore", "adamantium_ingot", "pure_adamantium"},
            {"adamantium_sword", "adamantium_pickaxe", "adamantium_chestplate"},
            {"big_table", "accelerator"},
            {"smeltery", "pure_adamantium"},
            {"reinforced_chestplate", "perfect_chestplate", "absolute_chestplate"},
            {"adamantium_sword", "absolute_sword", "radiant_bow"},
            {"adamantium_golem_spawn_egg", "pure_adamantium", "golem_lamp"},
            {"dark_demon_spawn_egg", "faceless_stone"},
            {"armored_carapace", "spider_eater_spawn_egg", "adamantium_bricks"},
            {"demon_lord_spawn_egg", "dark_bat_spawn_egg", "demon_lord_crown"},
            {"key_of_three_parts", "sealed_passage", "adamantium_bricks"},
            {"old_city_lamp", "forgotten_sentinel_spawn_egg", "sentinel_sigil"}
    };

    // remembered while the game is running, so the book opens where it was closed
    private static int chapter;
    private static int page;

    public GuideScreen() {
        super(new TranslationTextComponent("guide.adamantium.title"));
    }

    private int left() {
        return (width - WIDTH) / 2;
    }

    private int top() {
        return (height - HEIGHT) / 2;
    }

    private static ItemStack stackOf(String name) {
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(AdamantiumMod.MOD_ID, name));
        return item == null ? ItemStack.EMPTY : new ItemStack(item);
    }

    private static ITextComponent title(int index) {
        return new TranslationTextComponent("guide.adamantium." + CHAPTERS[index] + ".title");
    }

    private List<IReorderingProcessor> lines() {
        return font.split(new TranslationTextComponent("guide.adamantium." + CHAPTERS[chapter] + ".text"), 170);
    }

    private int pages() {
        return Math.max(1, (lines().size() + LINES - 1) / LINES);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static int rowY(int index) {
        return ROW_TOP + index * ROW_PITCH;
    }

    @Override
    public void render(MatrixStack stack, int mouseX, int mouseY, float partialTicks) {
        renderBackground(stack);
        minecraft.getTextureManager().bind(TEXTURE);
        blit(stack, left(), top(), 0.0F, 0.0F, WIDTH, HEIGHT, 512, 256);

        for (int i = 0; i < CHAPTERS.length; i++) {
            int y = top() + rowY(i);
            boolean over = mouseX >= left() + 8 && mouseX < left() + 100 && mouseY >= y && mouseY < y + ROW_HEIGHT;
            minecraft.getTextureManager().bind(TEXTURE);
            blit(stack, left() + 8, y, 310.0F, i == chapter ? 20.0F : over ? 40.0F : 0.0F, 92, 16, 512, 256);
            itemRenderer.renderAndDecorateFakeItem(stackOf(ICONS[i][0]), left() + 10, y);
            font.draw(stack, title(i), left() + 29, y + 4, i == chapter ? 0xFFF0C0 : 0xD8C8B8);
        }

        int pageLeft = left() + 110;
        drawCenteredString(stack, font, title(chapter), pageLeft + 93, top() + 14, 0xFFD36A);
        for (int i = 0; i < ICONS[chapter].length; i++) {
            int x = pageLeft + 93 - ICONS[chapter].length * 12 + i * 24;
            minecraft.getTextureManager().bind(TEXTURE);
            blit(stack, x, top() + 28, 310.0F, 60.0F, 22, 22, 512, 256);
            itemRenderer.renderAndDecorateFakeItem(stackOf(ICONS[chapter][i]), x + 3, top() + 31);
        }
        List<IReorderingProcessor> lines = lines();
        for (int i = 0; i < LINES && page * LINES + i < lines.size(); i++) {
            font.draw(stack, lines.get(page * LINES + i), pageLeft + 8, top() + 56 + i * 10, 0x3A2418);
        }
        if (pages() > 1) {
            fill(stack, pageLeft + 54, top() + 172, pageLeft + 133, top() + 188, 0xFF461C1A);
            font.draw(stack, "<", pageLeft + 60, top() + 176, page > 0 ? 0x8A2E10 : 0xB8A488);
            drawCenteredString(stack, font, (page + 1) + " / " + pages(), pageLeft + 93, top() + 176, 0xFFE8C0);
            font.draw(stack, ">", pageLeft + 122, top() + 176, page < pages() - 1 ? 0x8A2E10 : 0xB8A488);
        }
        super.render(stack, mouseX, mouseY, partialTicks);
    }

    private void turn() {
        minecraft.getSoundManager().play(SimpleSound.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F, 1.0F));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        for (int i = 0; i < CHAPTERS.length; i++) {
            int y = top() + rowY(i);
            if (mouseX >= left() + 8 && mouseX < left() + 100 && mouseY >= y && mouseY < y + ROW_HEIGHT) {
                chapter = i;
                page = 0;
                turn();
                return true;
            }
        }
        if (mouseY >= top() + 170 && mouseY < top() + 190) {
            int x = (int) mouseX - left() - 110;
            if (x >= 50 && x < 76 && page > 0) {
                page--;
                turn();
                return true;
            }
            if (x >= 112 && x < 140 && page < pages() - 1) {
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
