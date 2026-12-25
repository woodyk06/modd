package com.example.adamantium.path;

import com.example.adamantium.AdamantiumMod;
import com.example.adamantium.BigCraft;
import com.example.adamantium.perfect.PerfectRegistry;
import com.mojang.blaze3d.matrix.MatrixStack;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;

/** The progression screen with the five stages of the sword branch. */
public class PathScreen extends Screen {
    public static final ResourceLocation TEXTURE = new ResourceLocation(AdamantiumMod.MOD_ID, "textures/gui/path.png");
    private static final int WIDTH = 256;
    private static final int HEIGHT = 180;
    private final Screen parent;

    public PathScreen(Screen parent) {
        super(new TranslationTextComponent("path.adamantium.title"));
        this.parent = parent;
    }

    static Item icon(int stage) {
        switch (stage) {
            case 0: return AdamantiumMod.ADAMANTIUM_SWORD.get();
            case 1: return BigCraft.REINFORCED_SWORD.get();
            case 2: return PerfectRegistry.PERFECT_SWORD.get();
            case 3: return PerfectRegistry.REFINED_SWORD.get();
            default: return PerfectRegistry.ABSOLUTE_SWORD.get();
        }
    }

    private int left() {
        return (width - WIDTH) / 2;
    }

    private int top() {
        return (height - HEIGHT) / 2;
    }

    private int nodeX(int stage) {
        return left() + 18 + stage * 47;
    }

    @Override
    protected void init() {
        addButton(new Button(left() + 202, top() + 7, 44, 20, new TranslationTextComponent("path.adamantium.tab.bow"),
                b -> minecraft.setScreen(new ArcherScreen(parent))));
        addButton(new Button(left() + 93, top() + 152, 70, 20, new TranslationTextComponent("gui.back"), b -> onClose()));
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(MatrixStack stack, int mouseX, int mouseY, float partialTicks) {
        renderBackground(stack);
        minecraft.getTextureManager().bind(TEXTURE);
        blit(stack, left(), top(), 0, 0, WIDTH, HEIGHT);
        int kills = ClientPath.kills;
        int open = SwordPath.stage(kills);
        long time = System.currentTimeMillis();

        // embers rising inside the panel
        for (int i = 0; i < 24; i++) {
            int x = left() + 10 + (i * 53) % (WIDTH - 20);
            int rise = (int) ((time / (30 + i % 5 * 9) + i * 37) % 120);
            fill(stack, x, top() + 148 - rise, x + 1, top() + 149 - rise, (150 - rise) << 24 | 0xFF9A30);
        }
        drawCenteredString(stack, font, title, width / 2, top() + 12, 0xFFD36A);
        drawCenteredString(stack, font, new TranslationTextComponent("path.adamantium.kills", kills), width / 2, top() + 30, 0xD8D0E0);

        // links between the stages fill up with the kills
        for (int i = 0; i < 4; i++) {
            int from = nodeX(i) + 34;
            int length = nodeX(i + 1) - from;
            float part = (kills - SwordPath.KILLS[i]) / (float) (SwordPath.KILLS[i + 1] - SwordPath.KILLS[i]);
            fill(stack, from, top() + 68, from + length, top() + 72, 0xFF201A28);
            fill(stack, from, top() + 69, from + (int) (length * Math.max(0.0F, Math.min(1.0F, part))), top() + 71, 0xFFFFB040);
        }

        int hovered = -1;
        for (int i = 0; i < 5; i++) {
            int x = nodeX(i);
            int y = top() + 53;
            int state = i < open ? 2 : i == open ? 1 : 0;
            if (state == 1) {
                int glow = 40 + (int) (30 * Math.sin(time / 250.0));
                fill(stack, x - 2, y - 2, x + 36, y + 36, glow << 24 | 0xFF8A20);
            }
            minecraft.getTextureManager().bind(TEXTURE);
            blit(stack, x, y, state * 34, 184, 34, 34);
            itemRenderer.renderAndDecorateItem(new ItemStack(icon(i)), x + 9, y + 9);
            drawCenteredString(stack, font, "+" + SwordPath.BONUS[i] + "%", x + 17, y + 40, state == 2 ? 0xFFD36A : 0x9A92A8);
            drawCenteredString(stack, font, String.valueOf(SwordPath.KILLS[i]), x + 17, y + 51, 0x77708A);
            if (mouseX >= x && mouseX < x + 34 && mouseY >= y && mouseY < y + 34) hovered = i;
        }

        drawCenteredString(stack, font, new TranslationTextComponent("path.adamantium.storm.line"),
                width / 2, top() + 116, open >= 5 ? 0xFF9A30 : 0x8A8098);

        // progress to the next stage
        int barLeft = left() + 28;
        int barTop = top() + 128;
        int from = open == 0 ? 0 : SwordPath.KILLS[open - 1];
        int to = SwordPath.KILLS[Math.min(open, 4)];
        float part = open >= 5 ? 1.0F : (kills - from) / (float) (to - from);
        fill(stack, barLeft, barTop, barLeft + 200, barTop + 12, 0xFF15101C);
        fill(stack, barLeft + 1, barTop + 1, barLeft + 1 + (int) (198 * part), barTop + 11, 0xFFE8701C);
        fill(stack, barLeft + 1, barTop + 1, barLeft + 1 + (int) (198 * part), barTop + 4, 0xFFFFB040);
        drawCenteredString(stack, font, open >= 5 ? new TranslationTextComponent("path.adamantium.done")
                : new TranslationTextComponent("path.adamantium.next", kills, to), width / 2, barTop + 2, 0xFFFFFF);

        super.render(stack, mouseX, mouseY, partialTicks);
        if (hovered >= 0) {
            List<ITextComponent> lines = new ArrayList<>();
            lines.add(new TranslationTextComponent("path.adamantium.stage", hovered + 1).withStyle(TextFormatting.GOLD));
            lines.add(new TranslationTextComponent("path.adamantium.need", SwordPath.KILLS[hovered]));
            lines.add(new TranslationTextComponent("path.adamantium.bonus", SwordPath.BONUS[hovered]));
            if (hovered == 4) {
                for (int i = 1; i <= 4; i++) {
                    lines.add(new TranslationTextComponent("path.adamantium.storm." + i)
                            .withStyle(i == 1 ? TextFormatting.RED : TextFormatting.YELLOW));
                }
            }
            lines.add(new TranslationTextComponent(hovered < open ? "path.adamantium.open" : "path.adamantium.locked")
                    .withStyle(hovered < open ? TextFormatting.GREEN : TextFormatting.GRAY));
            renderComponentTooltip(stack, lines, mouseX, mouseY);
        }
    }
}
