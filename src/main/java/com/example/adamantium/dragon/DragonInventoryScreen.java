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
    // The texture is 176x166, not the usual 256x256, so it must be blitted with its real size.
    private static final int TEXTURE_WIDTH = 176;
    private static final int TEXTURE_HEIGHT = 166;
    // Black preview interior drawn in dragon_inventory.png: x 30..82, y 18..69.
    private static final int PREVIEW_X = 30;
    private static final int PREVIEW_Y = 18;
    private static final int PREVIEW_WIDTH = 53;
    private static final int PREVIEW_HEIGHT = 52;
    // Drawn dragon width in GUI pixels stays constant for every growth stage: the entity
    // renderer applies the age scale itself, so the requested scale is divided by it.
    private static final float PREVIEW_FIT = 40.0F;
    private static final float STAT_SCALE = 0.75F;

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
        blit(stack, leftPos, topPos, imageWidth, imageHeight,
                0.0F, 0.0F, imageWidth, imageHeight, TEXTURE_WIDTH, TEXTURE_HEIGHT);

        int centerX = leftPos + PREVIEW_X + PREVIEW_WIDTH / 2;
        int scale = Math.max(1, Math.round(PREVIEW_FIT / Math.max(0.1F, dragon.getRenderScale())));
        MainWindow window = minecraft.getWindow();
        double guiScale = window.getGuiScale();
        int scissorX = (int) ((leftPos + PREVIEW_X) * guiScale);
        int scissorY = (int) (window.getHeight() - (topPos + PREVIEW_Y + PREVIEW_HEIGHT) * guiScale);
        int scissorWidth = (int) (PREVIEW_WIDTH * guiScale);
        int scissorHeight = (int) (PREVIEW_HEIGHT * guiScale);
        RenderSystem.enableScissor(scissorX, scissorY, scissorWidth, scissorHeight);
        InventoryScreen.renderEntityInInventory(centerX, topPos + PREVIEW_Y + 35, scale,
                (float) (centerX - xMouse),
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
        stack.pushPose();
        stack.translate(87.0F, 24.0F, 0.0F);
        stack.scale(STAT_SCALE, STAT_SCALE, 1.0F);
        font.draw(stack, new TranslationTextComponent("container.adamantium.dragon_armor_stat", armor).getString(),
                0.0F, 0.0F, 0x404040);
        font.draw(stack, new TranslationTextComponent("container.adamantium.dragon_health_stat", health, maxHealth)
                .getString(), 0.0F, 19.0F, 0x404040);
        stack.popPose();
    }
}
