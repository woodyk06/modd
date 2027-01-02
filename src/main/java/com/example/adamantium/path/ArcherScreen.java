package com.example.adamantium.path;

import com.example.adamantium.dark.DarkRegistry;
import com.mojang.blaze3d.matrix.MatrixStack;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;

/** The archer tab of the progression screen. */
public class ArcherScreen extends Screen {
    private static final int WIDTH = 256;
    private static final int HEIGHT = 180;
    private final Screen parent;

    public ArcherScreen(Screen parent) {
        super(new TranslationTextComponent("path.adamantium.bow.title"));
        this.parent = parent;
    }

    private int left() {
        return (width - WIDTH) / 2;
    }

    private int top() {
        return (height - HEIGHT) / 2;
    }

    private static Item bowIcon(int node) {
        return node == 1 ? DarkRegistry.BOW.get() : ArcherPath.BOW.get();
    }

    @Override
    protected void init() {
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
        minecraft.getTextureManager().bind(PathScreen.TEXTURE);
        blit(stack, left(), top(), 0, 0, WIDTH, HEIGHT);
        int kills = ClientPath.bowKills;
        int stage = ArcherPath.stage(kills);
        long time = System.currentTimeMillis();
        for (int i = 0; i < 24; i++) {
            int x = left() + 10 + (i * 53) % (WIDTH - 20);
            int rise = (int) ((time / (30 + i % 5 * 9) + i * 37) % 120);
            fill(stack, x, top() + 148 - rise, x + 1, top() + 149 - rise, (150 - rise) << 24 | 0x8AF0FF);
        }
        drawCenteredString(stack, font, title, width / 2, top() + 12, 0x9AF4FF);
        drawCenteredString(stack, font, new TranslationTextComponent("path.adamantium.kills", kills), width / 2, top() + 30, 0xD8D0E0);

        int hovered = -1;
        for (int i = 0; i < 5; i++) {
            int x = left() + 18 + i * 47;
            int y = top() + 53;
            if (i < 4) fill(stack, x + 34, y + 15, x + 47, y + 19, 0xFF201A28);
            int state = 0;
            if (i < ArcherPath.KILLS.length) {
                state = i < stage ? 2 : i == stage ? 1 : 0;
            }
            if (state == 1) {
                int glow = 40 + (int) (30 * Math.sin(time / 250.0));
                fill(stack, x - 2, y - 2, x + 36, y + 36, glow << 24 | 0x50E0FF);
            }
            minecraft.getTextureManager().bind(PathScreen.TEXTURE);
            blit(stack, x, y, state * 34, 184, 34, 34);
            if (i < ArcherPath.KILLS.length) {
                itemRenderer.renderAndDecorateItem(new ItemStack(bowIcon(i)), x + 9, y + 9);
                drawCenteredString(stack, font, "+" + ArcherPath.BONUS[i] + "%", x + 17, y + 40, i < stage ? 0x9AF4FF : 0x9A92A8);
                drawCenteredString(stack, font, String.valueOf(ArcherPath.KILLS[i]), x + 17, y + 51, 0x77708A);
            } else {
                drawCenteredString(stack, font, "?", x + 17, y + 13, 0x5A5470);
            }
            if (mouseX >= x && mouseX < x + 34 && mouseY >= y && mouseY < y + 34) hovered = i;
        }

        int barLeft = left() + 28;
        int barTop = top() + 128;
        int target = stage >= ArcherPath.KILLS.length ? ArcherPath.KILLS[ArcherPath.KILLS.length - 1] : ArcherPath.KILLS[stage];
        float part = Math.min(1.0F, kills / (float) target);
        fill(stack, barLeft, barTop, barLeft + 200, barTop + 12, 0xFF15101C);
        fill(stack, barLeft + 1, barTop + 1, barLeft + 1 + (int) (198 * part), barTop + 11, 0xFF1E9AB8);
        fill(stack, barLeft + 1, barTop + 1, barLeft + 1 + (int) (198 * part), barTop + 4, 0xFF6AE8FF);
        drawCenteredString(stack, font, stage >= ArcherPath.KILLS.length ? new TranslationTextComponent("path.adamantium.done")
                : new TranslationTextComponent("path.adamantium.next", kills, target), width / 2, barTop + 2, 0xFFFFFF);

        super.render(stack, mouseX, mouseY, partialTicks);
        if (hovered >= 0) {
            List<ITextComponent> lines = new ArrayList<>();
            if (hovered < ArcherPath.KILLS.length) {
                boolean open = hovered < stage;
                lines.add(new TranslationTextComponent("path.adamantium.stage", hovered + 1).withStyle(TextFormatting.AQUA));
                lines.add(new TranslationTextComponent("path.adamantium.bow.need", ArcherPath.KILLS[hovered]));
                lines.add(new TranslationTextComponent("path.adamantium.bow.bonus", ArcherPath.BONUS[hovered]));
                lines.add(new TranslationTextComponent(open ? "path.adamantium.open" : "path.adamantium.locked")
                        .withStyle(open ? TextFormatting.GREEN : TextFormatting.GRAY));
            } else {
                lines.add(new TranslationTextComponent("path.adamantium.bow.soon").withStyle(TextFormatting.GRAY));
            }
            renderComponentTooltip(stack, lines, mouseX, mouseY);
        }
    }
}
