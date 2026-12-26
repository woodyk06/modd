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
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.registries.ForgeRegistries;

/** The guide: chapters on the left, a parchment page on the right. Add new chapters here with updates. */
public class GuideScreen extends Screen {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/gui/guide.png");
    private static final int WIDTH = 304;
    private static final int HEIGHT = 196;
    private static final int LINES = 11;

    private static final String[] TITLES = {
            "Начало",
            "Руда",
            "Снаряжение",
            "Верстак 6×6",
            "Плавильня",
            "Две судьбы",
            "Пути развития",
            "Големы",
            "Демон тьмы",
            "Обломки и твари"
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
            {"armored_carapace", "spider_eater_spawn_egg", "adamantium_bricks"}
    };
    private static final String[] TEXTS = {
            "Добро пожаловать! Адамантий — редкий и прочный металл. Здесь собрано всё о нём.\n\nВыбирайте раздел слева. Листайте страницы стрелками внизу.\n\nПо миру разбросаны записи трёх фракций пропавшей цивилизации. Прочитайте запись правой кнопкой, и она попадёт в Летопись.",
            "Руда лежит ниже высоты 32. Нужна железная кирка или лучше. Переплавьте её в обычной печи, чтобы получить слиток.\n\nЧистый адамантий дают големы, стражи, сундуки их хранилищ и плавильня.",
            "Мечи, инструменты и броня делаются из слитков по обычным ванильным схемам.\n\nРецепты открываются в книге рецептов, когда у вас появляется слиток.",
            "Крафт верстака: обычный верстак в центре и 8 слитков.\n\nКрафт в нём идёт по времени, окно можно закрыть. Кнопка «Книга» покажет все схемы.\n\nУскоритель: безликий камень и 8 слитков. Ставьте вплотную, не больше четырёх.",
            "Крафт плавильни: печь в центре и 8 слитков.\n\n3 слитка превращаются в 1 чистый адамантий за минуту. Ускорители работают и здесь.",
            "Усиленное снаряжение делается в верстаке 6×6 из обычного.\n\nДальше путь совершенства: Совершенный, Совершенный II и Абсолютный. Каждый требует предыдущую вещь.\n\nЗащита: 23, 32, 36, 40. Урон мечей: 10, 16, 18, 20.\n\nДля абсолютных вещей нужны звезда Незера и незеритовый лом.\n\nСтихийный путь появится позже.",
            "Кнопки меча и лука слева от инвентаря открывают две отдельные ветки.\n\nСчитаются только враждебные мобы, убитые адамантиевым мечом: 25, 50, 100, 200, 400. Урон растёт: 5, 10, 15, 20, 25%.\n\nНа 5-й стадии открывается Адамантиевая буря: правая кнопка мыши. Прыжок, разворот и удар: белая волна на 7 блоков наносит 18 урона врагам и отбрасывает. Перезарядка 12 секунд. Мирных существ не задевает.\n\nСИЯЮЩИЙ ЛУК\nКрафт в верстаке 6×6: 8 панцирей, 2 слитка, 4 нити и обычный лук. Урон вдвое выше обычного.\n\nПуть лучника: 50 врагов, убитых этим луком, дают +5% к урону и скорости натяжения. Обычный лук не считается.",
            "Хранилища скрыты глубоко под землёй: тронный зал, сокровищница и склеп.\n\nАдамантиевый голем всегда даёт 3–8 чистого адамантия. Стражи пещер делают это реже. Голем метает кристаллы, если не достаёт кулаком.\n\nВ сундуках бывает древний катализатор.",
            "Безликая фигура, что поднимается из-под земли. Пока демон встаёт, ранить его нельзя.\n\nС него падает безликий камень, нужный для ускорителя.",
            "Древние обломки: редкие руины на поверхности. В сундуках адамантиевые слитки и чистый адамантий.\n\nИх охраняют пожиратели пауков. С них падает безликий камень. Изредка они бродят и в пещерах.\n\nБроненосный жук живёт в пещерах возле руды. Он мирный, пока его не ударить. Даёт панцирь, иногда алмазы."
    };

    // remembered while the game is running, so the book opens where it was closed
    private static int chapter;
    private static int page;

    public GuideScreen() {
        super(new StringTextComponent("Гайд по адамантию"));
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

    private List<IReorderingProcessor> lines() {
        return font.split(new StringTextComponent(TEXTS[chapter]), 170);
    }

    private int pages() {
        return Math.max(1, (lines().size() + LINES - 1) / LINES);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(MatrixStack stack, int mouseX, int mouseY, float partialTicks) {
        renderBackground(stack);
        minecraft.getTextureManager().bind(TEXTURE);
        blit(stack, left(), top(), 0.0F, 0.0F, WIDTH, HEIGHT, 512, 256);

        for (int i = 0; i < TITLES.length; i++) {
            int y = top() + 12 + i * 17;
            boolean over = mouseX >= left() + 8 && mouseX < left() + 100 && mouseY >= y && mouseY < y + 16;
            minecraft.getTextureManager().bind(TEXTURE);
            blit(stack, left() + 8, y, 310.0F, i == chapter ? 20.0F : over ? 40.0F : 0.0F, 92, 16, 512, 256);
            itemRenderer.renderAndDecorateFakeItem(stackOf(ICONS[i][0]), left() + 10, y);
            font.draw(stack, TITLES[i], left() + 29, y + 4, i == chapter ? 0xFFF0C0 : 0xD8C8B8);
        }

        int pageLeft = left() + 110;
        drawCenteredString(stack, font, TITLES[chapter], pageLeft + 93, top() + 14, 0xFFD36A);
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
        for (int i = 0; i < TITLES.length; i++) {
            int y = top() + 12 + i * 17;
            if (mouseX >= left() + 8 && mouseX < left() + 100 && mouseY >= y && mouseY < y + 16) {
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
