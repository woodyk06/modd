package com.example.adamantium.artifact;

import com.example.adamantium.AdamantiumMod;
import com.example.adamantium.demonlord.DemonLordRegistry;
import com.example.adamantium.golem.GolemRegistry;
import com.example.adamantium.path.PathNetwork;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.client.gui.screen.inventory.InventoryScreen;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Draws the six artifact slots inside the survival inventory and the coloured bonus hearts on the HUD. */
public class ArtifactClient {
    private static final ItemStack[] SLOTS = new ItemStack[ArtifactData.SLOTS];
    static {
        for (int i = 0; i < SLOTS.length; i++) SLOTS[i] = ItemStack.EMPTY;
    }
    private static final String[] HEART = {
            "..OO.OO..",
            ".OxxOxxO.",
            "OhxxxxxxO",
            "OxxxxxxxO",
            "OxxxxxxxO",
            ".OxxxxxO.",
            "..OxxxO..",
            "...OxO...",
            "....O...."
    };

    public static void accept(ItemStack[] stacks, ItemStack carried) {
        for (int i = 0; i < SLOTS.length; i++) {
            SLOTS[i] = i < stacks.length && stacks[i] != null ? stacks[i] : ItemStack.EMPTY;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            minecraft.player.inventory.setCarried(carried == null ? ItemStack.EMPTY : carried);
        }
    }

    public static ItemStack getSlot(int index) {
        return index >= 0 && index < SLOTS.length ? SLOTS[index] : ItemStack.EMPTY;
    }

    private static final java.lang.reflect.Field DRAGGING_ITEM = findDraggingItem();

    private static java.lang.reflect.Field findDraggingItem() {
        try {
            return net.minecraftforge.fml.common.ObfuscationReflectionHelper.findField(ContainerScreen.class, "field_147012_x");
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Stack vanilla draws at the cursor: during a drag it lives in ContainerScreen.draggingItem. */
    private static ItemStack cursorStack(ContainerScreen<?> screen, ItemStack carried) {
        if (DRAGGING_ITEM != null) {
            try {
                Object value = DRAGGING_ITEM.get(screen);
                if (value instanceof ItemStack && !((ItemStack) value).isEmpty()) {
                    return ((ItemStack) value).copy();
                }
            } catch (Throwable ignored) { }
        }
        return carried;
    }

    private static boolean isTarget(Object gui) {
        if (gui instanceof InventoryScreen) return true;
        return gui instanceof net.minecraft.client.gui.screen.inventory.CreativeScreen
                && ((net.minecraft.client.gui.screen.inventory.CreativeScreen) gui).getSelectedTab()
                == net.minecraft.item.ItemGroup.TAB_INVENTORY.getId();
    }

    /** Panel sits under the Progression button, outside the left edge of the survival inventory. */
    private static int panelX(ContainerScreen<?> screen) {
        boolean centred = Math.abs(screen.getGuiLeft() - (screen.width - screen.getXSize()) / 2) < 3;
        return centred ? screen.getGuiLeft() - 80 : 30;
    }

    private static int panelY(ContainerScreen<?> screen) {
        return screen.getGuiTop() + 32;
    }

    /** Survival slots live in the side panel; creative slots sit right of the armor column. */
    private static int slotX(ContainerScreen<?> screen, int index) {
        if (screen instanceof InventoryScreen) {
            return panelX(screen) + 10 + (index % 3) * 18;
        }
        return screen.getGuiLeft() + 126 + (index % 3) * 18;
    }

    private static int slotY(ContainerScreen<?> screen, int index) {
        if (screen instanceof InventoryScreen) {
            return panelY(screen) + 16 + (index / 3) * 18;
        }
        return screen.getGuiTop() + 6 + (index / 3) * 27;
    }

    private static int hovered(ContainerScreen<?> screen, double mouseX, double mouseY) {
        for (int i = 0; i < ArtifactData.SLOTS; i++) {
            int x = slotX(screen, i);
            int y = slotY(screen, i);
            if (mouseX >= x && mouseX < x + 18 && mouseY >= y && mouseY < y + 18) return i;
        }
        return -1;
    }

    @Mod.EventBusSubscriber(modid = AdamantiumMod.MOD_ID, value = Dist.CLIENT)
    public static class Events {
        @SubscribeEvent
        public static void onInit(GuiScreenEvent.InitGuiEvent.Post event) {
            if (event.getGui() instanceof InventoryScreen
                    || event.getGui() instanceof net.minecraft.client.gui.screen.inventory.CreativeScreen) {
                PathNetwork.requestArtifacts();
            }
        }

        @SubscribeEvent
        public static void onClick(GuiScreenEvent.MouseClickedEvent.Pre event) {
            if (!isTarget(event.getGui())) return;
            ContainerScreen<?> screen = (ContainerScreen<?>) event.getGui();
            int slot = hovered(screen, event.getMouseX(), event.getMouseY());
            if (slot < 0) return;
            Minecraft minecraft = Minecraft.getInstance();
            ItemStack cursor = minecraft.player == null ? ItemStack.EMPTY : minecraft.player.inventory.getCarried();
            PathNetwork.clickArtifact(slot, cursor);
            event.setCanceled(true);
        }

        @SubscribeEvent
        public static void onDraw(GuiScreenEvent.DrawScreenEvent.Post event) {
            if (!isTarget(event.getGui())) return;
            ContainerScreen<?> screen = (ContainerScreen<?>) event.getGui();
            Minecraft minecraft = Minecraft.getInstance();
            MatrixStack matrix = event.getMatrixStack();
            net.minecraft.util.text.TranslationTextComponent label =
                    new net.minecraft.util.text.TranslationTextComponent("artifact.adamantium.label");
            if (screen instanceof InventoryScreen) {
                int px = panelX(screen);
                int py = panelY(screen);
                AbstractGui.fill(matrix, px, py, px + 74, py + 56, 0xFF2A2236);
                AbstractGui.fill(matrix, px, py, px + 74, py + 1, 0xFF8A7AA8);
                AbstractGui.fill(matrix, px, py + 55, px + 74, py + 56, 0xFF14101C);
                AbstractGui.fill(matrix, px, py, px + 1, py + 56, 0xFF8A7AA8);
                AbstractGui.fill(matrix, px + 73, py, px + 74, py + 56, 0xFF14101C);
                int labelX = px + (74 - minecraft.font.width(label)) / 2;
                minecraft.font.draw(matrix, label, labelX, py + 4, 0xFFE8E0F0);
            } else {
                float scale = 0.7F;
                float labelX = screen.getGuiLeft() + 126 + (54 - minecraft.font.width(label) * scale) / 2;
                matrix.pushPose();
                matrix.translate(labelX, screen.getGuiTop(), 0.0D);
                matrix.scale(scale, scale, 1.0F);
                minecraft.font.draw(matrix, label, 0.0F, 0.0F, 0xFF404040);
                matrix.popPose();
            }
            for (int i = 0; i < ArtifactData.SLOTS; i++) {
                int x = slotX(screen, i);
                int y = slotY(screen, i);
                boolean hover = event.getMouseX() >= x && event.getMouseX() < x + 18
                        && event.getMouseY() >= y && event.getMouseY() < y + 18;
                AbstractGui.fill(matrix, x, y, x + 18, y + 18, 0xFF8B8B8B);
                AbstractGui.fill(matrix, x, y, x + 18, y + 1, 0xFF373737);
                AbstractGui.fill(matrix, x, y, x + 1, y + 18, 0xFF373737);
                AbstractGui.fill(matrix, x, y + 17, x + 18, y + 18, 0xFFFFFFFF);
                AbstractGui.fill(matrix, x + 17, y, x + 18, y + 18, 0xFFFFFFFF);
                if (hover) AbstractGui.fill(matrix, x + 1, y + 1, x + 17, y + 17, 0x33FFFFFF);
                ItemStack stack = SLOTS[i];
                if (!stack.isEmpty()) {
                    minecraft.getItemRenderer().renderAndDecorateFakeItem(stack, x + 1, y + 1);
                }
            }
            ItemStack carried = minecraft.player == null ? ItemStack.EMPTY : minecraft.player.inventory.getCarried();
            ItemStack onTop = cursorStack(screen, carried);
            if (!onTop.isEmpty()) {
                matrix.pushPose();
                matrix.translate(0.0D, 0.0D, 300.0D);
                minecraft.getItemRenderer().renderAndDecorateFakeItem(onTop, event.getMouseX() - 8,
                        event.getMouseY() - 8);
                matrix.popPose();
            }
            int slot = hovered(screen, event.getMouseX(), event.getMouseY());
            if (slot >= 0 && !SLOTS[slot].isEmpty()) {
                screen.renderComponentTooltip(matrix, SLOTS[slot].getTooltipLines(minecraft.player,
                        minecraft.options.advancedItemTooltips ? net.minecraft.client.util.ITooltipFlag.TooltipFlags.ADVANCED
                                : net.minecraft.client.util.ITooltipFlag.TooltipFlags.NORMAL),
                        event.getMouseX(), event.getMouseY());
            }
        }

        @SubscribeEvent
        public static void onOverlay(RenderGameOverlayEvent.Post event) {
            if (event.getType() != RenderGameOverlayEvent.ElementType.HEALTH) return;
            Minecraft minecraft = Minecraft.getInstance();
            PlayerEntity player = minecraft.player;
            if (player == null || player.isCreative() || player.isSpectator()) return;
            boolean crown = ArtifactData.contains(SLOTS, DemonLordRegistry.CROWN.get());
            boolean core = ArtifactData.contains(SLOTS, GolemRegistry.ANCIENT_CORE.get());
            boolean heart = ArtifactData.contains(SLOTS, DemonLordRegistry.HEART.get());
            int count = (crown ? 2 : 0) + (core ? 1 : 0) + (heart ? 1 : 0);
            if (count == 0) return;
            int[] colors = new int[count];
            int at = 0;
            for (int i = 0; i < (crown ? 2 : 0); i++) colors[at++] = 0xFFB23BFF;
            if (core) colors[at++] = 0xFF3B7BFF;
            if (heart) colors[at++] = 0xFFB23BFF;
            float absorption = player.getAbsorptionAmount();
            if (absorption <= 0.0F) return;
            int visible = Math.min(count, (int) Math.ceil(absorption / 2.0F));
            int baseX = event.getWindow().getGuiScaledWidth() / 2 - 91;
            int baseY = event.getWindow().getGuiScaledHeight() - 39 - 10;
            for (int i = 0; i < visible; i++) {
                drawHeart(event.getMatrixStack(), baseX + i * 8, baseY, colors[i]);
            }
        }
    }

    private static void drawHeart(MatrixStack matrix, int x, int y, int color) {
        int dark = 0xFF2A0A2A;
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;
        int light = 0xFF000000 | ((Math.min(255, r + 70)) << 16) | ((Math.min(255, g + 70)) << 8) | Math.min(255, b + 70);
        for (int row = 0; row < HEART.length; row++) {
            String line = HEART[row];
            for (int col = 0; col < line.length(); col++) {
                char ch = line.charAt(col);
                if (ch == '.') continue;
                int px = ch == 'h' ? light : (ch == 'O' ? dark : color);
                AbstractGui.fill(matrix, x + col, y + row, x + col + 1, y + row + 1, px);
            }
        }
    }
}
