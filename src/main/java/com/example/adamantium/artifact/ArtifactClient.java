package com.example.adamantium.artifact;

import com.example.adamantium.AdamantiumMod;
import com.example.adamantium.demonlord.DemonLordRegistry;
import com.example.adamantium.golem.GolemRegistry;
import com.example.adamantium.path.PathNetwork;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.screen.inventory.CreativeScreen;
import net.minecraft.client.gui.screen.inventory.InventoryScreen;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Keeps the synced artifact slots and draws the coloured bonus hearts on the HUD. */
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

    @Mod.EventBusSubscriber(modid = AdamantiumMod.MOD_ID, value = Dist.CLIENT)
    public static class Events {
        @SubscribeEvent
        public static void onInit(GuiScreenEvent.InitGuiEvent.Post event) {
            if (event.getGui() instanceof InventoryScreen || event.getGui() instanceof CreativeScreen) {
                PathNetwork.requestArtifacts();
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
