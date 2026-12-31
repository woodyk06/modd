package com.example.adamantium.bestiary;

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
import net.minecraft.util.text.IFormattableTextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.registries.ForgeRegistries;

/** The bestiary: discovered creatures on the left, weaknesses and drops on the parchment page. */
public class BestiaryScreen extends Screen {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/gui/guide.png");
    private static final int WIDTH = 304;
    private static final int HEIGHT = 196;
    private static final int LINES = 11;
    private static final int ROW_TOP = 8;
    private static final int ROW_PITCH = 14;
    private static final int ROW_HEIGHT = 14;
    private static final int VISIBLE = 11;
    private static final String[][] ICONS = {
            {"dark_demon_spawn_egg", "faceless_stone"},
            {"armored_beetle_spawn_egg", "armored_carapace"},
            {"spider_eater_spawn_egg", "faceless_stone"},
            {"fallen_champion_spawn_egg", "oathbreaker", "champion_sword"},
            {"cave_guardian_spawn_egg", "pure_adamantium"},
            {"adamantium_golem_spawn_egg", "pure_adamantium"},
            {"ancient_golem_spawn_egg", "ancient_core", "ancient_catalyst"},
            {"seal_warden_spawn_egg", "sealed_tablet", "ancient_catalyst"},
            {"forgotten_sentinel_spawn_egg", "old_city_tablet", "sentinel_sigil"},
            {"dark_bat_spawn_egg", "faceless_stone"},
            {"demon_lord_spawn_egg", "demon_lord_crown", "demon_heart"}
    };

    // remembered while the game is running, so the book opens where it was closed
    private static int entry;
    private static int page;
    private static int scroll;

    public BestiaryScreen() {
        super(new TranslationTextComponent("bestiary.adamantium.title"));
    }

    /** Brings a freshly discovered creature into view. */
    public static void show(int found) {
        entry = found;
        page = 0;
        scroll = Math.max(0, Math.min(Bestiary.KEYS.length - VISIBLE, found - VISIBLE / 2));
    }

    private int left() {
        return (width - WIDTH) / 2;
    }

    private int top() {
        return (height - HEIGHT) / 2;
    }

    private static boolean known(int index) {
        return (BestiaryClient.mask & 1 << index) != 0;
    }

    private static ItemStack icon(String name) {
        if (name == null) return ItemStack.EMPTY;
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(AdamantiumMod.MOD_ID, name));
        return item == null ? ItemStack.EMPTY : new ItemStack(item);
    }

    private static String[] icons(int index) {
        if (index >= 0 && index < ICONS.length) return ICONS[index];
        return new String[]{Bestiary.KEYS[index] + "_spawn_egg"};
    }

    private List<IReorderingProcessor> lines() {
        if (!known(entry)) {
            return font.split(new TranslationTextComponent("bestiary.adamantium.unknown.text"), 170);
        }
        String key = Bestiary.KEYS[entry];
        IFormattableTextComponent text = new TranslationTextComponent("bestiary.adamantium.page",
                new TranslationTextComponent("bestiary.adamantium.weakness"),
                new TranslationTextComponent("bestiary.adamantium." + key + ".weakness"),
                new TranslationTextComponent("bestiary.adamantium.drops"),
                new TranslationTextComponent("bestiary.adamantium." + key + ".drops"));
        if ("infected_dragon".equals(key)) {
            text.append(new net.minecraft.util.text.StringTextComponent("\n\n"))
                    .append(new TranslationTextComponent("bestiary.adamantium.infected_dragon.growth"));
        }
        return font.split(text, 170);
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

    private int knownCount() {
        int count = 0;
        for (int i = 0; i < Bestiary.KEYS.length; i++) {
            if (known(i)) count++;
        }
        return count;
    }

    @Override
    public void render(MatrixStack stack, int mouseX, int mouseY, float partialTicks) {
        renderBackground(stack);
        minecraft.getTextureManager().bind(TEXTURE);
        blit(stack, left(), top(), 0.0F, 0.0F, WIDTH, HEIGHT, 512, 256);

        int maxScroll = Math.max(0, Bestiary.KEYS.length - VISIBLE);
        scroll = Math.max(0, Math.min(maxScroll, scroll));
        for (int i = 0; i < VISIBLE; i++) {
            int index = scroll + i;
            if (index >= Bestiary.KEYS.length) break;
            int y = top() + rowY(i);
            boolean over = mouseX >= left() + 8 && mouseX < left() + 100 && mouseY >= y && mouseY < y + ROW_HEIGHT;
            boolean open = known(index);
            minecraft.getTextureManager().bind(TEXTURE);
            blit(stack, left() + 8, y, 310.0F, index == entry ? 20.0F : over ? 40.0F : 0.0F, 92, 16, 512, 256);
            if (open) {
                itemRenderer.renderAndDecorateFakeItem(icon(Bestiary.KEYS[index] + "_spawn_egg"), left() + 10, y);
            }
            String name = open
                    ? font.plainSubstrByWidth(new TranslationTextComponent("entity.adamantium." + Bestiary.KEYS[index])
                            .getString(), 68)
                    : "? ? ?";
            font.draw(stack, name, left() + 29, y + 4, index == entry ? 0xFFF0C0 : open ? 0xD8C8B8 : 0x8A7A70);
        }
        String progress = knownCount() + "/" + Bestiary.KEYS.length;
        font.draw(stack, progress, left() + 54 - font.width(progress) / 2, top() + 178, 0xFFE8C0);
        if (maxScroll > 0) {
            font.draw(stack, "^", left() + 13, top() + 178, scroll > 0 ? 0xFFE8C0 : 0x8A7A70);
            font.draw(stack, "v", left() + 87, top() + 178, scroll < maxScroll ? 0xFFE8C0 : 0x8A7A70);
        }

        int pageLeft = left() + 110;
        String title = known(entry)
                ? new TranslationTextComponent("entity.adamantium." + Bestiary.KEYS[entry]).getString()
                        + (Bestiary.isBoss(Bestiary.KEYS[entry])
                                ? new TranslationTextComponent("bestiary.adamantium.boss_mark").getString() : "")
                : "? ? ?";
        drawCenteredString(stack, font, title, pageLeft + 93, top() + 14, 0xFFD36A);
        if (known(entry)) {
            String[] icons = icons(entry);
            for (int i = 0; i < icons.length; i++) {
                int x = pageLeft + 93 - icons.length * 12 + i * 24;
                minecraft.getTextureManager().bind(TEXTURE);
                blit(stack, x, top() + 28, 310.0F, 60.0F, 22, 22, 512, 256);
                ItemStack stackIcon = icon(icons[i]);
                if (!stackIcon.isEmpty()) itemRenderer.renderAndDecorateFakeItem(stackIcon, x + 3, top() + 31);
            }
        }
        List<IReorderingProcessor> lines = lines();
        page = Math.max(0, Math.min(pages() - 1, page));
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
        int maxScroll = Math.max(0, Bestiary.KEYS.length - VISIBLE);
        for (int i = 0; i < VISIBLE; i++) {
            int index = scroll + i;
            if (index >= Bestiary.KEYS.length) break;
            int y = top() + rowY(i);
            if (mouseX >= left() + 8 && mouseX < left() + 100 && mouseY >= y && mouseY < y + ROW_HEIGHT) {
                entry = index;
                page = 0;
                turn();
                return true;
            }
        }
        if (maxScroll > 0 && mouseY >= top() + 170 && mouseY < top() + 190) {
            if (mouseX >= left() + 8 && mouseX < left() + 26 && scroll > 0) {
                scroll--;
                turn();
                return true;
            }
            if (mouseX >= left() + 78 && mouseX < left() + 100 && scroll < maxScroll) {
                scroll++;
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
        if (mouseX < left() + 108) {
            int maxScroll = Math.max(0, Bestiary.KEYS.length - VISIBLE);
            int next = Math.max(0, Math.min(maxScroll, scroll - (int) Math.signum(delta)));
            if (next != scroll) {
                scroll = next;
                turn();
            }
            return true;
        }
        int next = Math.max(0, Math.min(pages() - 1, page - (int) Math.signum(delta)));
        if (next != page) {
            page = next;
            turn();
        }
        return true;
    }
}
