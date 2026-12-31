package com.example.adamantium.dragon;

import com.example.adamantium.AdamantiumMod;
import com.mojang.blaze3d.matrix.MatrixStack;
import java.util.Locale;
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
        int scale = Math.max(6, Math.round(34.0F / Math.max(0.25F, dragon.getRenderScale())));
        InventoryScreen.renderEntityInInventory(leftPos + 56, topPos + 63, scale,
                (float) (leftPos + 56 - xMouse), (float) (topPos + 30 - yMouse), dragon);
    }

    @Override
    protected void renderLabels(MatrixStack stack, int mouseX, int mouseY) {
        super.renderLabels(stack, mouseX, mouseY);
        // getArmorValue() returns an int, so keep it out of a floating-point format string.
        String armor = Integer.toString(dragon.getArmorValue());
        String health = String.format(Locale.ROOT, "%.0f", dragon.getHealth());
        String maxHealth = String.format(Locale.ROOT, "%.0f", dragon.getMaxHealth());
        font.draw(stack, new TranslationTextComponent("container.adamantium.dragon_armor_stat", armor).getString(),
                90, 24, 0x404040);
        font.draw(stack, new TranslationTextComponent("container.adamantium.dragon_health_stat", health, maxHealth)
                .getString(), 90, 38, 0x404040);
    }
}
