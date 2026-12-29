package com.example.adamantium.path;

import com.example.adamantium.AdamantiumMod;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.client.gui.screen.inventory.CreativeScreen;
import net.minecraft.client.gui.screen.inventory.InventoryScreen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** The single "Progression" button next to the inventory. */
public class InventoryButton extends Button {
    private final ContainerScreen<?> screen;

    public InventoryButton(ContainerScreen<?> screen) {
        super(0, 0, 74, 22, StringTextComponent.EMPTY, b -> Minecraft.getInstance()
                .setScreen(new ProgressionScreen(screen)));
        this.screen = screen;
    }

    @Override
    public void render(MatrixStack stack, int mouseX, int mouseY, float partialTicks) {
        boolean centred = Math.abs(screen.getGuiLeft() - (screen.width - screen.getXSize()) / 2) < 3;
        x = centred ? screen.getGuiLeft() - 80 : 30;
        y = screen.getGuiTop() + 4;
        super.render(stack, mouseX, mouseY, partialTicks);
    }

    @Override
    public void renderButton(MatrixStack stack, int mouseX, int mouseY, float partialTicks) {
        Minecraft minecraft = Minecraft.getInstance();
        fill(stack, x, y, x + width, y + height, isHovered() ? 0xFF5A4A22 : 0xFF2A2236);
        fill(stack, x, y, x + width, y + 1, 0xFF8A7AA8);
        fill(stack, x, y + height - 1, x + width, y + height, 0xFF14101C);
        fill(stack, x, y, x + 1, y + height, 0xFF8A7AA8);
        fill(stack, x + width - 1, y, x + width, y + height, 0xFF14101C);
        minecraft.getTextureManager().bind(PathScreen.TEXTURE);
        blit(stack, x + 2, y + 1, isHovered() ? 126 : 104, 184, 20, 20);
        minecraft.getItemRenderer().renderAndDecorateFakeItem(new ItemStack(AdamantiumMod.ADAMANTIUM_SWORD.get()), x + 4, y + 3);
        stack.pushPose();
        stack.translate(x + 25, y + 7, 0.0F);
        stack.scale(0.8F, 0.8F, 1.0F);
        minecraft.font.draw(stack, new TranslationTextComponent("path.adamantium.prog.button"), 0.0F, 0.0F,
                isHovered() ? 0xFFFFD36A : 0xFFE8E0F0);
        stack.popPose();
    }

    @Mod.EventBusSubscriber(modid = AdamantiumMod.MOD_ID, value = Dist.CLIENT)
    public static class Adder {
        @SubscribeEvent
        public static void onInit(GuiScreenEvent.InitGuiEvent.Post event) {
            if (event.getGui() instanceof InventoryScreen || event.getGui() instanceof CreativeScreen) {
                event.addWidget(new InventoryButton((ContainerScreen<?>) event.getGui()));
                event.addWidget(new com.example.adamantium.artifact.InventoryArtifactButton(
                        (ContainerScreen<?>) event.getGui()));
            }
        }
    }
}
