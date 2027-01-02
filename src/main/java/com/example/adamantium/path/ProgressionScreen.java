package com.example.adamantium.path;

import com.example.adamantium.dark.DarkRegistry;
import com.example.adamantium.fire.FirePath;
import com.example.adamantium.fire.FireRegistry;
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

/** One progression window with all branches; drag with LMB, zoom with the wheel. */
public class ProgressionScreen extends Screen {
    private static final int STEP = 70;
    private static final int SWORD_Y = 0;
    private static final int BOW_Y = 130;
    private static final int FIRE_Y = 260;
    // canvas bounds of the whole tree: nodes and their labels
    private static final double TREE_LEFT = 0.0D;
    private static final double TREE_RIGHT = 4 * STEP + 34.0D;
    private static final double TREE_TOP = -24.0D;
    private static final double TREE_BOTTOM = FIRE_Y + 34.0D;
    private final Screen parent;
    private double panX, panY;
    private double zoom = 1.0D;
    private boolean dragging;
    private double lastX, lastY;
    private int hoverBranch = -1;
    private int hoverNode = -1;

    public ProgressionScreen(Screen parent) {
        super(new TranslationTextComponent("path.adamantium.prog.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        // fit and centre the whole tree on open
        double fitX = (width - 40.0D) / (TREE_RIGHT - TREE_LEFT);
        double fitY = (height - 110.0D) / (TREE_BOTTOM - TREE_TOP);
        zoom = Math.max(0.45D, Math.min(1.2D, Math.min(fitX, fitY)));
        panX = width / 2.0D - (TREE_LEFT + TREE_RIGHT) / 2.0D * zoom;
        panY = height / 2.0D - (TREE_TOP + TREE_BOTTOM) / 2.0D * zoom;
        dragging = false;
        addButton(new Button(width / 2 - 35, height - 28, 70, 20, new TranslationTextComponent("gui.back"), b -> onClose()));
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
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) return true;
        if (button == 0) {
            dragging = true;
            lastX = mouseX;
            lastY = mouseY;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragging = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (dragging) {
            panX += mouseX - lastX;
            panY += mouseY - lastY;
            lastX = mouseX;
            lastY = mouseY;
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        double next = Math.max(0.45D, Math.min(2.2D, zoom * (delta > 0 ? 1.15D : 1.0D / 1.15D)));
        double cx = (mouseX - panX) / zoom;
        double cy = (mouseY - panY) / zoom;
        panX = mouseX - cx * next;
        panY = mouseY - cy * next;
        zoom = next;
        return true;
    }

    private int sx(double canvasX) {
        return (int) Math.round(panX + canvasX * zoom);
    }

    private int sy(double canvasY) {
        return (int) Math.round(panY + canvasY * zoom);
    }

    private int cellSize() {
        return Math.max(10, (int) Math.round(34.0D * zoom));
    }

    private static Item fireIcon(int i) {
        switch (i) {
            case 1: return FireRegistry.FIRE_HELMET.get();
            case 2: return FireRegistry.FIRE_CHESTPLATE.get();
            case 3: return FireRegistry.FIRE_LEGGINGS.get();
            case 4: return FireRegistry.FIRE_BOOTS.get();
            default: return FireRegistry.FIRE_SWORD.get();
        }
    }

    private void edge(MatrixStack stack, int y, int i, float part) {
        int x1 = sx(i * STEP + 34);
        int x2 = sx((i + 1) * STEP);
        int yy = sy(y + 15);
        int h = Math.max(2, (int) Math.round(4.0D * zoom));
        fill(stack, x1, yy, x2, yy + h, 0xFF201A28);
        if (part > 0.0F) {
            fill(stack, x1, yy, x1 + (int) ((x2 - x1) * Math.max(0.0F, Math.min(1.0F, part))), yy + h, 0xFFFFB040);
        }
    }

    /** Draws one node fully in screen pixels so the icon always stays centred in its cell. */
    private void node(MatrixStack stack, int branch, int i, int x, int y, int state, Item item, boolean question, int mouseX, int mouseY) {
        int fx = sx(x);
        int fy = sy(y);
        int fs = cellSize();
        int ins = Math.max(1, (int) Math.round(2.0D * zoom));
        if (state == 1) {
            fill(stack, fx - ins, fy - ins, fx + fs + ins, fy + fs + ins, 0x996A3010);
        }
        minecraft.getTextureManager().bind(PathScreen.TEXTURE);
        blit(stack, fx, fy, fs, fs, state * 34, 184, 34, 34, 256, 256);
        if (question) {
            drawCenteredString(stack, font, "?", fx + fs / 2, fy + (fs - 8) / 2, 0x5A5470);
        } else {
            // 16x16 icon in the middle of the scaled 34x34 cell, rounded to whole pixels
            int off = (fs - 16) / 2;
            itemRenderer.renderAndDecorateItem(new ItemStack(item), fx + off, fy + off);
        }
        if (mouseX >= fx && mouseX < fx + fs && mouseY >= fy && mouseY < fy + fs) {
            hoverBranch = branch;
            hoverNode = i;
        }
    }

    @Override
    public void render(MatrixStack stack, int mouseX, int mouseY, float partialTicks) {
        renderBackground(stack);
        hoverBranch = -1;
        hoverNode = -1;
        int swordKills = ClientPath.kills;
        int bowKills = ClientPath.bowKills;
        int fireKills = ClientPath.fireKills;
        int swordOpen = SwordPath.stage(swordKills);
        int fireOpen = FirePath.stage(fireKills);
        int bowStage = ArcherPath.stage(bowKills);

        // edges
        for (int i = 0; i < 4; i++) {
            float part = (swordKills - SwordPath.KILLS[i]) / (float) (SwordPath.KILLS[i + 1] - SwordPath.KILLS[i]);
            edge(stack, SWORD_Y, i, part);
            float fpart = (fireKills - FirePath.KILLS[i]) / (float) (FirePath.KILLS[i + 1] - FirePath.KILLS[i]);
            edge(stack, FIRE_Y, i, fpart);
            float bpart = 0.0F;
            if (i < ArcherPath.KILLS.length) {
                int from = i == 0 ? 0 : ArcherPath.KILLS[i - 1];
                bpart = (bowKills - from) / (float) (ArcherPath.KILLS[i] - from);
            }
            edge(stack, BOW_Y, i, bpart);
        }

        // branch labels, always in whole screen pixels
        // labels use fixed 10 px line spacing so they never overlap at low zoom
        int lx = sx(0);
        int swY = sy(SWORD_Y);
        font.drawShadow(stack, new TranslationTextComponent("path.adamantium.title"), lx, swY - 21, 0xFFD36A);
        font.drawShadow(stack, new TranslationTextComponent("path.adamantium.kills", swordKills), lx, swY - 11, 0xD8D0E0);
        int bwY = sy(BOW_Y);
        font.drawShadow(stack, new TranslationTextComponent("path.adamantium.bow.title"), lx, bwY - 21, 0x9AF4FF);
        font.drawShadow(stack, new TranslationTextComponent("path.adamantium.kills", bowKills), lx, bwY - 11, 0xD8D0E0);
        int fiY = sy(FIRE_Y);
        font.drawShadow(stack, new TranslationTextComponent("path.adamantium.fire.branch"), lx, fiY - 21, 0xFF8A30);
        font.drawShadow(stack, new TranslationTextComponent("path.adamantium.fire.kills", fireKills), lx, fiY - 11, 0xD8D0E0);

        // nodes
        for (int i = 0; i < 5; i++) {
            int state = i < swordOpen ? 2 : i == swordOpen ? 1 : 0;
            node(stack, 0, i, i * STEP, SWORD_Y, state, PathScreen.icon(i), false, mouseX, mouseY);
        }
        for (int i = 0; i < 5; i++) {
            if (i < ArcherPath.KILLS.length) {
                int state = i < bowStage ? 2 : i == bowStage ? 1 : 0;
                Item icon = i == 0 ? ArcherPath.BOW.get() : DarkRegistry.BOW.get();
                node(stack, 1, i, i * STEP, BOW_Y, state, icon, false, mouseX, mouseY);
            } else {
                node(stack, 1, i, i * STEP, BOW_Y, 0, ArcherPath.BOW.get(), true, mouseX, mouseY);
            }
        }
        for (int i = 0; i < 5; i++) {
            int state = i < fireOpen ? 2 : i == fireOpen ? 1 : 0;
            node(stack, 2, i, i * STEP, FIRE_Y, state, fireIcon(i), false, mouseX, mouseY);
        }

        drawCenteredString(stack, font, title, width / 2, 12, 0xFFFFFF);
        drawCenteredString(stack, font, new TranslationTextComponent("path.adamantium.prog.hint"), width / 2, height - 42, 0x9A92A8);
        super.render(stack, mouseX, mouseY, partialTicks);

        if (hoverBranch >= 0 && hoverNode >= 0) {
            List<ITextComponent> lines = new ArrayList<>();
            if (hoverBranch == 0) {
                lines.add(new TranslationTextComponent("path.adamantium.stage", hoverNode + 1).withStyle(TextFormatting.GOLD));
                lines.add(new TranslationTextComponent("path.adamantium.need", SwordPath.KILLS[hoverNode]));
                lines.add(new TranslationTextComponent("path.adamantium.bonus", SwordPath.BONUS[hoverNode]));
                if (hoverNode == 4) {
                    for (int i = 1; i <= 4; i++) lines.add(new TranslationTextComponent("path.adamantium.storm." + i)
                            .withStyle(i == 1 ? TextFormatting.RED : TextFormatting.YELLOW));
                }
                lines.add(new TranslationTextComponent(hoverNode < swordOpen ? "path.adamantium.open" : "path.adamantium.locked")
                        .withStyle(hoverNode < swordOpen ? TextFormatting.GREEN : TextFormatting.GRAY));
            } else if (hoverBranch == 1) {
                if (hoverNode < ArcherPath.KILLS.length) {
                    boolean open = hoverNode < bowStage;
                    lines.add(new TranslationTextComponent("path.adamantium.stage", hoverNode + 1).withStyle(TextFormatting.AQUA));
                    lines.add(new TranslationTextComponent("path.adamantium.bow.need", ArcherPath.KILLS[hoverNode]));
                    lines.add(new TranslationTextComponent("path.adamantium.bow.bonus", ArcherPath.BONUS[hoverNode]));
                    lines.add(new TranslationTextComponent(open ? "path.adamantium.open" : "path.adamantium.locked")
                            .withStyle(open ? TextFormatting.GREEN : TextFormatting.GRAY));
                } else {
                    lines.add(new TranslationTextComponent("path.adamantium.bow.soon").withStyle(TextFormatting.GRAY));
                }
            } else {
                lines.add(new TranslationTextComponent("path.adamantium.fire.stage", hoverNode + 1).withStyle(TextFormatting.RED));
                lines.add(new TranslationTextComponent("path.adamantium.fire.need", FirePath.KILLS[hoverNode]));
                lines.add(new TranslationTextComponent("path.adamantium.fire.bonus", FirePath.BONUS[hoverNode]));
                lines.add(new TranslationTextComponent("path.adamantium.fire.armor").withStyle(TextFormatting.GOLD));
                lines.add(new TranslationTextComponent(hoverNode < fireOpen ? "path.adamantium.open" : "path.adamantium.locked")
                        .withStyle(hoverNode < fireOpen ? TextFormatting.GREEN : TextFormatting.GRAY));
            }
            renderComponentTooltip(stack, lines, mouseX, mouseY);
        }
    }
}
