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

/** The sword button next to the inventory. */
public class InventoryButton extends Button {
    private final ContainerScreen<?> screen;

    private final boolean bow;

    public InventoryButton(ContainerScreen<?> screen, boolean bow) {
        super(0, 0, 22, 22, StringTextComponent.EMPTY, b -> Minecraft.getInstance()
                .setScreen(bow ? new ArcherScreen(screen) : new PathScreen(screen)));
        this.screen = screen;
        this.bow = bow;
    }

    @Override
    public void render(MatrixStack stack, int mouseX, int mouseY, float partialTicks) {
        // follow the inventory when the vanilla recipe book moves it
        // left of the inventory; at the screen edge while the vanilla recipe book is open
        boolean centred = Math.abs(screen.getGuiLeft() - (screen.width - screen.getXSize()) / 2) < 3;
        x = centred ? screen.getGuiLeft() - 26 : 4;
        y = screen.getGuiTop() + (bow ? 30 : 4);
        super.render(stack, mouseX, mouseY, partialTicks);
    }

    @Override
    public void renderButton(MatrixStack stack, int mouseX, int mouseY, float partialTicks) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.getTextureManager().bind(PathScreen.TEXTURE);
        blit(stack, x, y, isHovered() ? 126 : 104, 184, 22, 22);
        minecraft.getItemRenderer().renderAndDecorateFakeItem(new ItemStack(bow ? ArcherPath.BOW.get() : AdamantiumMod.ADAMANTIUM_SWORD.get()), x + 3, y + 3);
        if (isHovered()) {
            screen.renderTooltip(stack, new TranslationTextComponent(bow ? "path.adamantium.bow.title" : "path.adamantium.title"), mouseX, mouseY);
        }
    }

    @Mod.EventBusSubscriber(modid = AdamantiumMod.MOD_ID, value = Dist.CLIENT)
    public static class Adder {
        @SubscribeEvent
        public static void onInit(GuiScreenEvent.InitGuiEvent.Post event) {
            if (event.getGui() instanceof InventoryScreen || event.getGui() instanceof CreativeScreen) {
                event.addWidget(new InventoryButton((ContainerScreen<?>) event.getGui(), false));
                event.addWidget(new InventoryButton((ContainerScreen<?>) event.getGui(), true));
            }
        }
    }
}
