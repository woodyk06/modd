package com.example.adamantium.path;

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
    private final Screen parent;
    private double panX, panY = -130;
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
        double cx = (mouseX - width / 2.0D - panX) / zoom;
        double cy = (mouseY - height / 2.0D - panY) / zoom;
        panX = mouseX - width / 2.0D - cx * next;
        panY = mouseY - height / 2.0D - cy * next;
        zoom = next;
        return true;
    }

    private float sx(double canvasX) {
        return (float) (width / 2.0D + panX + canvasX * zoom);
    }

    private float sy(double canvasY) {
        return (float) (height / 2.0D + panY + canvasY * zoom);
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
        float x1 = sx(i * STEP + 34);
        float x2 = sx((i + 1) * STEP);
        float yy = sy(y + 15);
        float h = Math.max(1.0F, 4.0F * (float) zoom);
        fill(stack, (int) x1, (int) yy, (int) x2, (int) (yy + h), 0xFF201A28);
        if (part > 0.0F) {
            fill(stack, (int) x1, (int) yy, (int) (x1 + (x2 - x1) * Math.max(0.0F, Math.min(1.0F, part))), (int) (yy + h), 0xFFFFB040);
        }
    }

    private void node(MatrixStack stack, int branch, int i, int x, int y, int state, Item item, boolean question, long time) {
        if (state == 1) {
            float glowX = sx(x - 2);
            float glowY = sy(y - 2);
            fill(stack, (int) glowX, (int) glowY, (int) sx(x + 36), (int) sy(y + 36), 0x996A3010);
        }
        minecraft.getTextureManager().bind(PathScreen.TEXTURE);
        matrixBlit(stack, sx(x), sy(y), state * 34, 184, 34, 34);
        if (question) {
            drawCenteredString(stack, font, "?", (int) sx(x + 17), (int) sy(y + 13), 0x5A5470);
        } else {
            itemRenderer.renderAndDecorateItem(new ItemStack(item), (int) sx(x + 9), (int) sy(y + 9));
        }
        double mx = (lastMouseX - width / 2.0D - panX) / zoom;
        double my = (lastMouseY - height / 2.0D - panY) / zoom;
        if (mx >= x && mx < x + 34 && my >= y && my < y + 34) {
            hoverBranch = branch;
            hoverNode = i;
        }
    }

    private int lastMouseX, lastMouseY;

    private void matrixBlit(MatrixStack stack, float x, float y, int u, int v, int w, int h) {
        blit(stack, (int) x, (int) y, (int) (w * zoom), (int) (h * zoom), u, v, w, h, 256, 256);
    }

    @Override
    public void render(MatrixStack stack, int mouseX, int mouseY, float partialTicks) {
        renderBackground(stack);
        lastMouseX = mouseX;
        lastMouseY = mouseY;
        hoverBranch = -1;
        hoverNode = -1;
        long time = System.currentTimeMillis();
        int swordKills = ClientPath.kills;
        int bowKills = ClientPath.bowKills;
        int fireKills = ClientPath.fireKills;
        int swordOpen = SwordPath.stage(swordKills);
        int fireOpen = FirePath.stage(fireKills);
        boolean bowOpen = ArcherPath.unlocked(bowKills);

        // edges
        for (int i = 0; i < 4; i++) {
            float part = (swordKills - SwordPath.KILLS[i]) / (float) (SwordPath.KILLS[i + 1] - SwordPath.KILLS[i]);
            edge(stack, SWORD_Y, i, part);
            float fpart = (fireKills - FirePath.KILLS[i]) / (float) (FirePath.KILLS[i + 1] - FirePath.KILLS[i]);
            edge(stack, FIRE_Y, i, fpart);
            edge(stack, BOW_Y, i, i == 0 ? bowKills / (float) ArcherPath.KILLS : 0.0F);
        }

        // labels
        stack.pushPose();
        stack.translate(width / 2.0F + (float) panX, height / 2.0F + (float) panY, 0.0F);
        stack.scale((float) zoom, (float) zoom, 1.0F);
        font.drawShadow(stack, new TranslationTextComponent("path.adamantium.title"), 0, SWORD_Y - 24, 0xFFD36A);
        font.drawShadow(stack, new TranslationTextComponent("path.adamantium.kills", swordKills), 0, SWORD_Y - 13, 0xD8D0E0);
        font.drawShadow(stack, new TranslationTextComponent("path.adamantium.bow.title"), 0, BOW_Y - 24, 0x9AF4FF);
        font.drawShadow(stack, new TranslationTextComponent("path.adamantium.kills", bowKills), 0, BOW_Y - 13, 0xD8D0E0);
        font.drawShadow(stack, new TranslationTextComponent("path.adamantium.fire.branch"), 0, FIRE_Y - 24, 0xFF8A30);
        font.drawShadow(stack, new TranslationTextComponent("path.adamantium.fire.kills", fireKills), 0, FIRE_Y - 13, 0xD8D0E0);
        stack.popPose();

        // nodes
        for (int i = 0; i < 5; i++) {
            int state = i < swordOpen ? 2 : i == swordOpen ? 1 : 0;
            node(stack, 0, i, i * STEP, SWORD_Y, state, PathScreen.icon(i), false, time);
        }
        node(stack, 1, 0, 0, BOW_Y, bowOpen ? 2 : 1, ArcherPath.BOW.get(), false, time);
        for (int i = 1; i < 5; i++) node(stack, 1, i, i * STEP, BOW_Y, 0, ArcherPath.BOW.get(), true, time);
        for (int i = 0; i < 5; i++) {
            int state = i < fireOpen ? 2 : i == fireOpen ? 1 : 0;
            node(stack, 2, i, i * STEP, FIRE_Y, state, fireIcon(i), false, time);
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
                if (hoverNode == 0) {
                    lines.add(new TranslationTextComponent("path.adamantium.stage", 1).withStyle(TextFormatting.AQUA));
                    lines.add(new TranslationTextComponent("path.adamantium.bow.need", ArcherPath.KILLS));
                    lines.add(new TranslationTextComponent("path.adamantium.bow.bonus"));
                    lines.add(new TranslationTextComponent(bowOpen ? "path.adamantium.open" : "path.adamantium.locked")
                            .withStyle(bowOpen ? TextFormatting.GREEN : TextFormatting.GRAY));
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
