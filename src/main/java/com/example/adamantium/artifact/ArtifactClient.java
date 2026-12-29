package com.example.adamantium.artifact;

import com.example.adamantium.AdamantiumMod;
import com.example.adamantium.path.PathNetwork;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.client.gui.screen.inventory.CreativeScreen;
import net.minecraft.client.gui.screen.inventory.InventoryScreen;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Draws the six artifact slots next to the inventory and the coloured bonus hearts on the HUD. */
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

    public static void accept(ItemStack[] stacks) {
        for (int i = 0; i < SLOTS.length; i++) {
            SLOTS[i] = i < stacks.length && stacks[i] != null ? stacks[i] : ItemStack.EMPTY;
        }
    }

    private static boolean isInventory(Object gui) {
        return gui instanceof InventoryScreen || gui instanceof CreativeScreen;
    }

    private static int buttonX(ContainerScreen<?> screen) {
        boolean centred = Math.abs(screen.getGuiLeft() - (screen.width - screen.getXSize()) / 2) < 3;
        return centred ? screen.getGuiLeft() - 80 : 30;
    }

    private static int slotX(ContainerScreen<?> screen, int index) {
        return buttonX(screen) + 18 + (index % 2) * 20;
    }

    private static int slotY(ContainerScreen<?> screen, int index) {
        return screen.getGuiTop() + 42 + (index / 2) * 20;
    }

    private static int hoveredSlot(ContainerScreen<?> screen, double mouseX, double mouseY) {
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
            if (isInventory(event.getGui())) PathNetwork.requestArtifacts();
        }

        @SubscribeEvent
        public static void onClick(GuiScreenEvent.MouseClickedEvent.Pre event) {
            if (!isInventory(event.getGui())) return;
            ContainerScreen<?> screen = (ContainerScreen<?>) event.getGui();
            int slot = hoveredSlot(screen, event.getMouseX(), event.getMouseY());
            if (slot < 0) return;
            PathNetwork.clickArtifact(slot);
            event.setCanceled(true);
        }

        @SubscribeEvent
        public static void onDraw(GuiScreenEvent.DrawScreenEvent.Post event) {
            if (!isInventory(event.getGui())) return;
            ContainerScreen<?> screen = (ContainerScreen<?>) event.getGui();
            Minecraft minecraft = Minecraft.getInstance();
            MatrixStack matrix = event.getMatrixStack();
            TranslationTextComponent label = new TranslationTextComponent("artifact.adamantium.label");
            int labelX = buttonX(screen) + (74 - minecraft.font.width(label)) / 2;
            minecraft.font.draw(matrix, label, labelX, screen.getGuiTop() + 30, 0xFFE8C06A);
            for (int i = 0; i < ArtifactData.SLOTS; i++) {
                int x = slotX(screen, i);
                int y = slotY(screen, i);
                boolean hover = event.getMouseX() >= x && event.getMouseX() < x + 18
                        && event.getMouseY() >= y && event.getMouseY() < y + 18;
                AbstractGui.fill(matrix, x, y, x + 18, y + 18, 0xFF17131F);
                AbstractGui.fill(matrix, x, y, x + 18, y + 1, 0xFF5A5470);
                AbstractGui.fill(matrix, x, y, x + 1, y + 18, 0xFF5A5470);
                AbstractGui.fill(matrix, x, y + 17, x + 18, y + 18, 0xFF0B0910);
                AbstractGui.fill(matrix, x + 17, y, x + 18, y + 18, 0xFF0B0910);
                if (hover) AbstractGui.fill(matrix, x + 1, y + 1, x + 17, y + 17, 0x33FFFFFF);
                ItemStack stack = SLOTS[i];
                if (!stack.isEmpty()) {
                    minecraft.getItemRenderer().renderAndDecorateFakeItem(stack, x + 1, y + 1);
                }
            }
            int hovered = hoveredSlot(screen, event.getMouseX(), event.getMouseY());
            if (hovered >= 0 && !SLOTS[hovered].isEmpty()) {
                screen.renderComponentTooltip(matrix, SLOTS[hovered].getTooltipLines(minecraft.player,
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
            boolean crown = ArtifactData.contains(SLOTS, com.example.adamantium.demonlord.DemonLordRegistry.CROWN.get());
            boolean core = ArtifactData.contains(SLOTS, com.example.adamantium.golem.GolemRegistry.ANCIENT_CORE.get());
            boolean heart = ArtifactData.contains(SLOTS, com.example.adamantium.demonlord.DemonLordRegistry.HEART.get());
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
