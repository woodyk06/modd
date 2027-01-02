package com.example.adamantium.dragon;

import com.example.adamantium.path.PathNetwork;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.MainWindow;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import org.lwjgl.glfw.GLFW;

/** Dragon Horn window: a tamed-dragon list with naming/summon, and a vertical pedigree tree. */
public class DragonHornScreen extends Screen {
    private static final int TAB_LIST = 0;
    private static final int TAB_TREE = 1;
    private static final int ROW_HEIGHT = 30;
    private static final int SUMMON_WIDTH = 58;
    private static final double NODE_W = 104.0D;
    private static final double NODE_H = 26.0D;
    private static final double COL_GAP = 14.0D;
    private static final double ROW_GAP = 52.0D;
    private static final double SLOT = NODE_W + COL_GAP;

    private int tab = TAB_LIST;
    private int left;
    private int top;
    private int panelW;
    private int panelH;
    private int treeTop;
    private int treeBottom;
    private TextFieldWidget nameField;
    private Button renameButton;
    private UUID selectedUuid;
    private int scroll;
    private int seenVersion = -1;
    private int lastNodeCount = -1;
    private int hoverSummon = -1;

    private boolean dragging;
    private double lastX;
    private double lastY;
    private double panX;
    private double panY;
    private double zoom = 1.0D;
    private double minX;
    private double maxX;
    private double minY;
    private double maxY;
    private final Map<UUID, Node> nodes = new LinkedHashMap<>();
    private Node hoverNode;

    public DragonHornScreen() {
        super(new TranslationTextComponent("gui.adamantium.dragon_horn.title"));
    }

    @Override
    protected void init() {
        panelW = Math.max(220, Math.min(width - 16, 720));
        panelH = Math.max(160, Math.min(height - 12, 460));
        left = (width - panelW) / 2;
        top = (height - panelH) / 2;
        treeTop = top + 42;
        treeBottom = top + panelH - 28;

        int tabW = (panelW - 24) / 2;
        addButton(new Button(left + 8, top + 6, tabW, 18, new TranslationTextComponent("gui.adamantium.tamed_dragons"),
                b -> setTab(TAB_LIST)));
        addButton(new Button(left + 16 + tabW, top + 6, tabW, 18, new TranslationTextComponent("gui.adamantium.pedigree"),
                b -> setTab(TAB_TREE)));
        nameField = new TextFieldWidget(font, left + 8, top + panelH - 46, Math.min(190, panelW - 138), 16,
                new TranslationTextComponent("gui.adamantium.dragon_name"));
        nameField.setMaxLength(32);
        addButton(nameField);
        renameButton = addButton(new Button(nameField.x + nameField.getWidth() + 4, top + panelH - 46, 62, 16,
                new TranslationTextComponent("gui.adamantium.rename"), b -> renameSelected()));
        addButton(new Button((width - 70) / 2, top + panelH - 24, 70, 18,
                new TranslationTextComponent("gui.back"), b -> onClose()));
        if (selectedUuid != null) {
            for (DragonHornData.Entry entry : tamed()) {
                if (selectedUuid.equals(entry.uuid)) {
                    nameField.setValue(entry.name);
                    nameField.moveCursorToEnd();
                    break;
                }
            }
        }
        updateWidgets();
        PathNetwork.requestDragonData();
    }

    private void setTab(int next) {
        tab = next;
        dragging = false;
        updateWidgets();
    }

    private void updateWidgets() {
        boolean list = tab == TAB_LIST;
        nameField.setVisible(list);
        nameField.active = list;
        renameButton.visible = list;
        renameButton.active = list && selectedUuid != null;
    }

    @Override
    public void onClose() {
        minecraft.setScreen(null);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static String path(String species) {
        int colon = species.indexOf(':');
        return colon >= 0 ? species.substring(colon + 1) : species;
    }

    private static ITextComponent speciesName(String species) {
        String path = path(species);
        if (path.isEmpty()) {
            path = "infected_dragon";
        }
        return new TranslationTextComponent("entity.adamantium." + path);
    }

    private static ItemStack iconFor(String species) {
        switch (path(species)) {
            case "fire_dragon":
                return new ItemStack(FireDragonRegistry.DRAGON_SPAWN_EGG.get());
            case "ice_dragon":
                return new ItemStack(IceDragonRegistry.DRAGON_SPAWN_EGG.get());
            case "poison_dragon":
                return new ItemStack(PoisonDragonRegistry.DRAGON_SPAWN_EGG.get());
            case "legendary_dragon":
                return new ItemStack(LegendaryDragonRegistry.DRAGON_SPAWN_EGG.get());
            default:
                return new ItemStack(InfectedDragonRegistry.DRAGON_SPAWN_EGG.get());
        }
    }

    private static int speciesColor(String species, boolean alive) {
        if (!alive) {
            return 0xFF3A3742;
        }
        switch (path(species)) {
            case "fire_dragon":
                return 0xFF6B2410;
            case "ice_dragon":
                return 0xFF1E4E78;
            case "poison_dragon":
                return 0xFF24521E;
            case "legendary_dragon":
                return 0xFF8A6A1E;
            default:
                return 0xFF3A2450;
        }
    }

    private static int speciesBorder(String species, boolean alive, int mutation) {
        if (!alive) {
            return 0xFF777080;
        }
        if (mutation != DragonMutation.NONE) {
            return 0xFF000000 | DragonMutation.color(species, mutation);
        }
        switch (path(species)) {
            case "fire_dragon":
                return 0xFFFF8A3A;
            case "ice_dragon":
                return 0xFF8FE6FF;
            case "poison_dragon":
                return 0xFF9CEB3A;
            case "legendary_dragon":
                return 0xFFFFD86A;
            default:
                return 0xFFB48CFF;
        }
    }

    private List<DragonHornData.Entry> tamed() {
        return DragonHornData.entries(DragonHornClient.data(), "Tamed");
    }

    private List<DragonHornData.Entry> pedigree() {
        return DragonHornData.entries(DragonHornClient.data(), "Pedigree");
    }

    @Override
    public void render(MatrixStack stack, int mouseX, int mouseY, float partialTicks) {
        renderBackground(stack);
        fill(stack, left - 2, top - 2, left + panelW + 2, top + panelH + 2, 0xFF4A3B63);
        fill(stack, left, top, left + panelW, top + panelH, 0xF0181324);
        hoverSummon = -1;
        hoverNode = null;

        drawCenteredString(stack, font, title, width / 2, top + 28, 0xE8D8FF);
        if (tab == TAB_LIST) {
            renderList(stack, mouseX, mouseY);
        } else {
            renderTree(stack, mouseX, mouseY);
        }
        super.render(stack, mouseX, mouseY, partialTicks);

        if (tab == TAB_TREE && hoverNode != null) {
            List<ITextComponent> lines = new ArrayList<>();
            String display = hoverNode.entry.name.isEmpty()
                    ? speciesName(hoverNode.entry.species).getString() : hoverNode.entry.name;
            lines.add(new StringTextComponent(display).withStyle(hoverNode.entry.alive
                    ? TextFormatting.GOLD : TextFormatting.GRAY));
            lines.add(new StringTextComponent(speciesName(hoverNode.entry.species).getString())
                    .withStyle(TextFormatting.AQUA));
            if (hoverNode.entry.mutation != DragonMutation.NONE) {
                lines.add(new TranslationTextComponent("gui.adamantium.pedigree.mutation",
                        DragonMutation.name(hoverNode.entry.species, hoverNode.entry.mutation))
                        .withStyle(DragonMutation.style(hoverNode.entry.species, hoverNode.entry.mutation)));
            }
            lines.add(new TranslationTextComponent(hoverNode.entry.born
                    ? "gui.adamantium.pedigree.born" : "gui.adamantium.pedigree.tamed"));
            lines.add(new TranslationTextComponent(hoverNode.entry.alive
                    ? "gui.adamantium.pedigree.alive" : "gui.adamantium.pedigree.dead")
                    .withStyle(hoverNode.entry.alive ? TextFormatting.GREEN : TextFormatting.RED));
            if (hoverNode.entry.parentA != null || hoverNode.entry.parentB != null) {
                String a = parentName(hoverNode.entry.parentA);
                String b = parentName(hoverNode.entry.parentB);
                if (hoverNode.entry.parentA != null && hoverNode.entry.parentB != null) {
                    lines.add(new TranslationTextComponent("gui.adamantium.pedigree.parents", a + ", " + b)
                            .withStyle(TextFormatting.LIGHT_PURPLE));
                } else {
                    lines.add(new TranslationTextComponent("gui.adamantium.pedigree.parents",
                            hoverNode.entry.parentA != null ? a : b).withStyle(TextFormatting.LIGHT_PURPLE));
                }
            } else {
                lines.add(new TranslationTextComponent("gui.adamantium.pedigree.no_parents")
                        .withStyle(TextFormatting.DARK_GRAY));
            }
            renderComponentTooltip(stack, lines, mouseX, mouseY);
        }
    }

    private String parentName(UUID uuid) {
        if (uuid == null) {
            return "-";
        }
        Node node = nodes.get(uuid);
        if (node == null) {
            return "-";
        }
        return node.entry.name.isEmpty()
                ? speciesName(node.entry.species).getString() : node.entry.name;
    }

    private void renderList(MatrixStack stack, int mouseX, int mouseY) {
        List<DragonHornData.Entry> entries = tamed();
        int listTop = top + 40;
        int listBottom = top + panelH - 54;
        int visibleRows = Math.max(0, (listBottom - listTop) / ROW_HEIGHT);
        scroll = clamp(scroll, 0, Math.max(0, entries.size() - visibleRows));
        if (entries.isEmpty()) {
            drawCenteredString(stack, font, new TranslationTextComponent("gui.adamantium.no_dragons"),
                    width / 2, (listTop + listBottom) / 2 - 4, 0x9A92A8);
            return;
        }
        int x = left + 8;
        int w = panelW - 16;
        for (int i = scroll; i < entries.size() && i < scroll + visibleRows; i++) {
            DragonHornData.Entry entry = entries.get(i);
            int y = listTop + (i - scroll) * ROW_HEIGHT;
            boolean selected = entry.uuid.equals(selectedUuid);
            fill(stack, x, y, x + w, y + ROW_HEIGHT - 2, selected ? 0xF035284E : 0xC0231B36);
            fill(stack, x, y, x + 2, y + ROW_HEIGHT - 2, selected ? 0xFFFFC65C
                    : entry.mutation != DragonMutation.NONE ? 0xFF000000 | DragonMutation.color(entry.species, entry.mutation)
                    : 0xFF514070);
            ItemStack icon = iconFor(entry.species);
            itemRenderer.renderAndDecorateItem(icon, x + 5, y + 6);
            String display = entry.name.isEmpty() ? speciesName(entry.species).getString() : entry.name;
            display = font.plainSubstrByWidth(display, Math.max(24, w - SUMMON_WIDTH - 42));
            font.drawShadow(stack, display, x + 27, y + 4, entry.alive ? 0xFFFFFF : 0x9A92A8);
            String sub = speciesName(entry.species).getString() + "  "
                    + new TranslationTextComponent(entry.born ? "gui.adamantium.pedigree.born"
                    : "gui.adamantium.pedigree.tamed").getString();
            boolean hasMutation = entry.mutation != DragonMutation.NONE;
            int mutationRoom = hasMutation ? 62 : 0;
            sub = font.plainSubstrByWidth(sub, Math.max(24, w - SUMMON_WIDTH - 42 - mutationRoom));
            font.draw(stack, sub, x + 27, y + 15, 0xB8AED0);
            if (hasMutation) {
                int mx = x + 31 + font.width(sub);
                int maxWidth = x + w - SUMMON_WIDTH - 8 - mx;
                if (maxWidth > 12) {
                    String rare = "\u2726 " + DragonMutation.name(entry.species, entry.mutation).getString();
                    rare = font.plainSubstrByWidth(rare, maxWidth);
                    font.draw(stack, rare, mx, y + 15, DragonMutation.color(entry.species, entry.mutation));
                }
            }

            int sx = x + w - SUMMON_WIDTH - 4;
            int sy = y + 5;
            boolean hover = mouseX >= sx && mouseX < sx + SUMMON_WIDTH && mouseY >= sy && mouseY < sy + 17;
            fill(stack, sx, sy, sx + SUMMON_WIDTH, sy + 17, hover ? 0xFF9A5C24 : 0xFF6A3C18);
            fill(stack, sx, sy, sx + SUMMON_WIDTH, sy + 1, 0xFFFFC65C);
            drawCenteredString(stack, font, new TranslationTextComponent("gui.adamantium.summon"),
                    sx + SUMMON_WIDTH / 2, sy + 5, 0xFFFFFF);
            if (hover) {
                hoverSummon = i;
            }
        }
    }

    private void renderTree(MatrixStack stack, int mouseX, int mouseY) {
        if (seenVersion != DragonHornClient.version()) {
            seenVersion = DragonHornClient.version();
            rebuildTree(pedigree());
        }
        drawCenteredString(stack, font, new TranslationTextComponent("gui.adamantium.pedigree.hint"),
                width / 2, top + panelH - 14, 0x8A8098);
        if (nodes.isEmpty()) {
            drawCenteredString(stack, font, new TranslationTextComponent("gui.adamantium.no_pedigree"),
                    width / 2, (treeTop + treeBottom) / 2 - 4, 0x9A92A8);
            return;
        }
        fill(stack, left, treeTop, left + panelW, treeBottom, 0x500B0814);
        MainWindow window = minecraft.getWindow();
        double guiScale = window.getGuiScale();
        RenderSystem.enableScissor(
                (int) (left * guiScale),
                (int) (window.getHeight() - treeBottom * guiScale),
                (int) (panelW * guiScale),
                (int) ((treeBottom - treeTop) * guiScale));
        try {
            // Connectors are built from the same rounded screen boxes as the nodes below, so every
            // line ends exactly on its parent's bottom edge and on the child's top edge.
            int boxW = boxWidth();
            int boxH = boxHeight();
            int color = 0xFF6E5A8A;
            for (Node node : nodes.values()) {
                Node a = node.parentA;
                Node b = node.parentB;
                if (a == null && b == null) {
                    continue;
                }
                int childTop = sy(node.y);
                int childX = sx(node.x) + boxW / 2;
                if (a != null && b != null) {
                    int ax = sx(a.x) + boxW / 2;
                    int bx = sx(b.x) + boxW / 2;
                    int aBottom = sy(a.y) + boxH;
                    int bBottom = sy(b.y) + boxH;
                    int midY = (Math.max(aBottom, bBottom) + childTop) / 2;
                    vlinePx(stack, ax, midY, aBottom + 1, color);
                    vlinePx(stack, bx, midY, bBottom + 1, color);
                    hlinePx(stack, Math.min(ax, bx), Math.max(ax, bx), midY, color);
                    vlinePx(stack, childX, midY, childTop + 1, color);
                } else {
                    Node p = a != null ? a : b;
                    int px = sx(p.x) + boxW / 2;
                    int parentBottom = sy(p.y) + boxH;
                    if (Math.abs(px - childX) <= 1) {
                        vlinePx(stack, px, parentBottom + 1, childTop + 1, color);
                    } else {
                        int midY = (parentBottom + childTop) / 2;
                        vlinePx(stack, px, midY, parentBottom + 1, color);
                        hlinePx(stack, Math.min(px, childX), Math.max(px, childX), midY, color);
                        vlinePx(stack, childX, midY, childTop + 1, color);
                    }
                }
            }
            // nodes
            for (Node node : nodes.values()) {
                int fx = sx(node.x);
                int fy = sy(node.y);
                int fw = boxW;
                int fh = boxH;
                int border = Math.max(1, (int) Math.round(2.0D * zoom));
                fill(stack, fx, fy, fx + fw, fy + fh,
                        speciesBorder(node.entry.species, node.entry.alive, node.entry.mutation));
                fill(stack, fx + border, fy + border, fx + fw - border, fy + fh - border,
                        speciesColor(node.entry.species, node.entry.alive));
                String display = node.entry.name.isEmpty()
                        ? speciesName(node.entry.species).getString() : node.entry.name;
                display = font.plainSubstrByWidth(display, (int) NODE_W - 8);
                String sub = font.plainSubstrByWidth(speciesName(node.entry.species).getString(),
                        (int) NODE_W - 8);
                stack.pushPose();
                stack.translate(fx + 4.0F * (float) zoom, fy + 4.0F * (float) zoom, 0.0F);
                stack.scale((float) zoom, (float) zoom, 1.0F);
                font.draw(stack, display, 0.0F, 0.0F, node.entry.alive ? 0xFFFFFF : 0x9A92A8);
                font.draw(stack, sub, 0.0F, 10.0F, node.entry.alive ? 0xD8D0E0 : 0x827C90);
                stack.popPose();
                if (mouseX >= left && mouseX < left + panelW && mouseY >= treeTop && mouseY < treeBottom
                        && mouseX >= fx && mouseX < fx + fw && mouseY >= fy && mouseY < fy + fh) {
                    hoverNode = node;
                }
            }
        } finally {
            RenderSystem.disableScissor();
        }
    }

    private int sx(double canvasX) {
        return (int) Math.round(panX + canvasX * zoom);
    }

    private int sy(double canvasY) {
        return (int) Math.round(panY + canvasY * zoom);
    }

    private static int lineWidth(double zoom) {
        return Math.max(1, (int) Math.round(2.0D * zoom));
    }

    private int boxWidth() {
        return Math.max(6, (int) Math.round(NODE_W * zoom));
    }

    private int boxHeight() {
        return Math.max(4, (int) Math.round(NODE_H * zoom));
    }

    private void vlinePx(MatrixStack stack, int x, int y1, int y2, int color) {
        int ya = Math.min(y1, y2);
        int yb = Math.max(y1, y2);
        int t = lineWidth(zoom);
        fill(stack, x - t / 2, ya, x - t / 2 + t, yb, color);
    }

    private void hlinePx(MatrixStack stack, int x1, int x2, int y, int color) {
        int xa = Math.min(x1, x2);
        int xb = Math.max(x1, x2);
        int t = lineWidth(zoom);
        fill(stack, xa, y - t / 2, xb, y - t / 2 + t, color);
    }

    private void vline(MatrixStack stack, double canvasX, double y1, double y2, int color) {
        int x = (int) sx(canvasX);
        int ya = (int) Math.min(sy(y1), sy(y2));
        int yb = (int) Math.max(sy(y1), sy(y2));
        int t = lineWidth(zoom);
        fill(stack, x - t / 2, ya, x - t / 2 + t, yb, color);
    }

    private void hline(MatrixStack stack, double x1, double x2, double canvasY, int color) {
        int y = (int) sy(canvasY);
        int xa = (int) Math.min(sx(x1), sx(x2));
        int xb = (int) Math.max(sx(x1), sx(x2));
        int t = lineWidth(zoom);
        fill(stack, xa, y - t / 2, xb, y - t / 2 + t, color);
    }

    private void rebuildTree(List<DragonHornData.Entry> entries) {
        nodes.clear();
        Map<UUID, Node> map = new LinkedHashMap<>();
        for (DragonHornData.Entry entry : entries) {
            Node node = new Node(entry);
            map.put(entry.uuid, node);
        }
        for (Node node : map.values()) {
            node.parentA = node.entry.parentA == null ? null : map.get(node.entry.parentA);
            node.parentB = node.entry.parentB == null ? null : map.get(node.entry.parentB);
        }
        int maxDepth = 0;
        for (Node node : map.values()) {
            maxDepth = Math.max(maxDepth, computeDepth(node, new HashSet<>()));
        }
        List<List<Node>> levels = new ArrayList<>();
        for (int d = 0; d <= maxDepth; d++) {
            levels.add(new ArrayList<>());
        }
        for (Node node : map.values()) {
            levels.get(node.depth).add(node);
        }
        for (int d = 0; d <= maxDepth; d++) {
            List<Node> level = levels.get(d);
            if (level.isEmpty()) {
                continue;
            }
            if (d == 0) {
                level.sort(Comparator.comparing(n -> n.uuid.toString()));
                for (int i = 0; i < level.size(); i++) {
                    Node node = level.get(i);
                    node.x = i * SLOT;
                    node.y = 0.0D;
                }
                continue;
            }
            for (int i = 0; i < level.size(); i++) {
                Node node = level.get(i);
                node.y = d * (NODE_H + ROW_GAP);
                if (node.parentA != null && node.parentB != null) {
                    double center = (node.parentA.x + node.parentB.x) * 0.5D + NODE_W * 0.5D;
                    node.desired = center - NODE_W * 0.5D;
                } else if (node.parentA != null) {
                    node.desired = node.parentA.x;
                } else if (node.parentB != null) {
                    node.desired = node.parentB.x;
                } else {
                    node.desired = i * SLOT;
                }
            }
            level.sort(Comparator.comparingDouble((Node n) -> n.desired)
                    .thenComparing(n -> n.uuid.toString()));
            double previousRight = -1.0E9D;
            for (Node node : level) {
                node.x = Math.max(node.desired, previousRight + COL_GAP);
                previousRight = node.x + NODE_W;
            }
        }
        nodes.putAll(map);
        lastNodeCount = entries.size();

        if (nodes.isEmpty()) {
            minX = 0.0D;
            maxX = 1.0D;
            minY = 0.0D;
            maxY = 1.0D;
            return;
        }
        minX = Double.MAX_VALUE;
        maxX = -Double.MAX_VALUE;
        minY = Double.MAX_VALUE;
        maxY = -Double.MAX_VALUE;
        for (Node node : nodes.values()) {
            minX = Math.min(minX, node.x);
            maxX = Math.max(maxX, node.x + NODE_W);
            minY = Math.min(minY, node.y);
            maxY = Math.max(maxY, node.y + NODE_H);
        }
        fitTree();
    }

    private int computeDepth(Node node, Set<UUID> visiting) {
        if (node.depth >= 0) {
            return node.depth;
        }
        if (!visiting.add(node.uuid)) {
            node.depth = 0;
            return 0;
        }
        int depth = 0;
        if (node.parentA != null) {
            depth = Math.max(depth, computeDepth(node.parentA, visiting) + 1);
        }
        if (node.parentB != null) {
            depth = Math.max(depth, computeDepth(node.parentB, visiting) + 1);
        }
        visiting.remove(node.uuid);
        node.depth = depth;
        return depth;
    }

    private void fitTree() {
        double canvasW = Math.max(1.0D, maxX - minX);
        double canvasH = Math.max(1.0D, maxY - minY);
        // Fit inside the scissored tree viewport, not the whole window, so no parent is clipped.
        double availW = Math.max(40.0D, panelW - 24.0D);
        double availH = Math.max(30.0D, treeBottom - treeTop - 12.0D);
        zoom = clamp(Math.min(availW / canvasW, availH / canvasH), 0.20D, 1.25D);
        panX = left + panelW / 2.0D - (minX + maxX) * 0.5D * zoom;
        panY = (treeTop + treeBottom) / 2.0D - (minY + maxY) * 0.5D * zoom;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private void renameSelected() {
        if (selectedUuid == null) {
            return;
        }
        PathNetwork.renameDragon(selectedUuid, nameField.getValue());
        nameField.setFocus(false);
        setFocused(null);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (tab == TAB_LIST && getFocused() == nameField
                && (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER)) {
            renameSelected();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        if (tab == TAB_LIST) {
            List<DragonHornData.Entry> entries = tamed();
            int listTop = top + 40;
            int listBottom = top + panelH - 54;
            int visibleRows = Math.max(0, (listBottom - listTop) / ROW_HEIGHT);
            if (mouseY >= listTop && mouseY < listBottom && visibleRows > 0) {
                int visual = (int) ((mouseY - listTop) / ROW_HEIGHT);
                int index = scroll + visual;
                if (index >= 0 && index < entries.size() && index < scroll + visibleRows) {
                    int x = left + 8;
                    int w = panelW - 16;
                    int rowY = listTop + visual * ROW_HEIGHT;
                    int sx = x + w - SUMMON_WIDTH - 4;
                    int sy = rowY + 5;
                    if (button == 0 && mouseX >= sx && mouseX < sx + SUMMON_WIDTH
                            && mouseY >= sy && mouseY < sy + 17) {
                        PathNetwork.summonDragon(entries.get(index).uuid);
                        return true;
                    }
                    if (button == 0) {
                        selectedUuid = entries.get(index).uuid;
                        nameField.setValue(entries.get(index).name);
                        nameField.moveCursorToEnd();
                        updateWidgets();
                        return true;
                    }
                }
            }
            return false;
        }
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
        if (button == 0) {
            dragging = false;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (tab == TAB_TREE && dragging && button == 0) {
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
        if (tab == TAB_LIST) {
            List<DragonHornData.Entry> entries = tamed();
            int listTop = top + 40;
            int listBottom = top + panelH - 54;
            int visibleRows = Math.max(1, (listBottom - listTop) / ROW_HEIGHT);
            int next = scroll + (delta > 0.0D ? -1 : 1);
            scroll = clamp(next, 0, Math.max(0, entries.size() - visibleRows));
            return true;
        }
        double next = clamp(zoom * (delta > 0.0D ? 1.15D : 1.0D / 1.15D), 0.20D, 2.2D);
        double cx = (mouseX - panX) / zoom;
        double cy = (mouseY - panY) / zoom;
        panX = mouseX - cx * next;
        panY = mouseY - cy * next;
        zoom = next;
        return true;
    }

    private static final class Node {
        final DragonHornData.Entry entry;
        final UUID uuid;
        Node parentA;
        Node parentB;
        int depth = -1;
        double x;
        double y;
        double desired;

        Node(DragonHornData.Entry entry) {
            this.entry = entry;
            this.uuid = entry.uuid;
        }
    }
}
