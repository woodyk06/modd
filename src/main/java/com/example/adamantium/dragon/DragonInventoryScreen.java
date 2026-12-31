package com.example.adamantium.dragon;

import com.example.adamantium.AdamantiumMod;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Locale;
import net.minecraft.client.MainWindow;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.client.gui.screen.inventory.InventoryScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;

/** Horse-like dragon window: live dragon preview, three armor slots and the player inventory. */
public class DragonInventoryScreen extends ContainerScreen<DragonInventoryContainer> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/gui/dragon_inventory.png");
    // Interior of the dark preview frame drawn in dragon_inventory.png.
    private static final int PREVIEW_X = 30;
    private static final int PREVIEW_Y = 18;
    private static final int PREVIEW_WIDTH = 53;
    private static final int PREVIEW_HEIGHT = 52;
    private static final float PREVIEW_FIT = 13.0F;

    private final InfectedDragonEntity dragon;
    private float xMouse;
    private float yMouse;

    public DragonInventoryScreen(DragonInventoryContainer container, PlayerInventory inventory, ITextComponent title) {
        super(container, inventory, title);
        this.dragon = container.getDragon();
        this.passEvents = false;
    }

    @Override
    public void render(MatrixStack stack, int mouseX, int mouseY, float partialTicks) {
        this.xMouse = (float) mouseX;
        this.yMouse = (float) mouseY;
        super.render(stack, mouseX, mouseY, partialTicks);
    }

    @Override
    protected void renderBg(MatrixStack stack, float partialTicks, int mouseX, int mouseY) {
        minecraft.getTextureManager().bind(TEXTURE);
        blit(stack, leftPos, topPos, 0, 0, imageWidth, imageHeight);

        // The dragon renderer applies the ageing scale itself, so divide the fitting factor
        // by it: otherwise an Elder dragon overflows the whole window (and the armour slots).
        int scale = Math.max(1, (int) (PREVIEW_FIT / Math.max(0.1F, dragon.getRenderScale())));
        MainWindow window = minecraft.getWindow();
        double guiScale = window.getGuiScale();
        int scissorX = (int) ((leftPos + PREVIEW_X) * guiScale);
        int scissorY = (int) (window.getHeight() - (topPos + PREVIEW_Y + PREVIEW_HEIGHT) * guiScale);
        int scissorWidth = (int) (PREVIEW_WIDTH * guiScale);
        int scissorHeight = (int) (PREVIEW_HEIGHT * guiScale);
        RenderSystem.enableScissor(scissorX, scissorY, scissorWidth, scissorHeight);
        InventoryScreen.renderEntityInInventory(leftPos + PREVIEW_X + PREVIEW_WIDTH / 2,
                topPos + PREVIEW_Y + 32, scale,
                (float) (leftPos + PREVIEW_X + PREVIEW_WIDTH / 2 - xMouse),
                (float) (topPos + PREVIEW_Y + PREVIEW_HEIGHT / 2 - yMouse), dragon);
        RenderSystem.disableScissor();
    }

    @Override
    protected void renderLabels(MatrixStack stack, int mouseX, int mouseY) {
        super.renderLabels(stack, mouseX, mouseY);
        // getArmorValue() returns an int, so keep it out of a floating-point format string.
        String armor = Integer.toString(dragon.getArmorValue());
        String health = String.format(Locale.ROOT, "%.0f", dragon.getHealth());
        String maxHealth = String.format(Locale.ROOT, "%.0f", dragon.getMaxHealth());
        font.draw(stack, new TranslationTextComponent("container.adamantium.dragon_armor_stat", armor).getString(),
                88, 24, 0x404040);
        font.draw(stack, new TranslationTextComponent("container.adamantium.dragon_health_stat", health, maxHealth)
                .getString(), 88, 38, 0x404040);
    }
}
