package com.example.adamantium.menu;

import java.util.Random;

import com.example.adamantium.AdamantiumMod;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.screen.MainMenuScreen;
import net.minecraft.client.gui.screen.MultiplayerScreen;
import net.minecraft.client.gui.screen.OptionsScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.WorldSelectionScreen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.gui.screen.ModListScreen;
import net.minecraftforge.fml.common.Mod;

/** Our own title screen with a painted background and floating embers. */
public class AdamantiumMenu extends Screen {
    private static final ResourceLocation BACKGROUND =
            new ResourceLocation(AdamantiumMod.MOD_ID, "textures/gui/title.png");
    private final Random random = new Random(7);
    private final float[][] embers = new float[70][3];
    private final long opened = System.currentTimeMillis();

    public AdamantiumMenu() {
        super(new StringTextComponent("Adamantium"));
        for (float[] ember : embers) {
            ember[0] = random.nextFloat();
            ember[1] = random.nextFloat();
            ember[2] = 0.02F + random.nextFloat() * 0.06F;
        }
    }

    @Override
    protected void init() {
        int x = 20;
        int y = height / 2 - 40;
        addButton(new Button(x, y, 150, 20, new TranslationTextComponent("menu.singleplayer"),
                b -> minecraft.setScreen(new WorldSelectionScreen(this))));
        addButton(new Button(x, y + 24, 150, 20, new TranslationTextComponent("menu.multiplayer"),
                b -> minecraft.setScreen(new MultiplayerScreen(this))));
        addButton(new Button(x, y + 48, 150, 20, new TranslationTextComponent("fml.menu.mods"),
                b -> minecraft.setScreen(new ModListScreen(this))));
        addButton(new Button(x, y + 72, 150, 20, new TranslationTextComponent("menu.options"),
                b -> minecraft.setScreen(new OptionsScreen(this, minecraft.options))));
        addButton(new Button(x, y + 96, 150, 20, new TranslationTextComponent("menu.quit"),
                b -> minecraft.stop()));
    }

    @Override
    public void render(MatrixStack stack, int mouseX, int mouseY, float partialTicks) {
        minecraft.getTextureManager().bind(BACKGROUND);
        blit(stack, 0, 0, 0.0F, 0.0F, width, height, width, height);
        float time = (System.currentTimeMillis() - opened) / 1000.0F;
        for (float[] ember : embers) {
            float up = (ember[1] + time * ember[2]) % 1.0F;
            int x = (int) (ember[0] * width + Math.sin(time + ember[1] * 20) * 6);
            int y = (int) ((1.0F - up) * height);
            int alpha = (int) (220 * (1.0F - up));
            fill(stack, x, y, x + 2, y + 2, alpha << 24 | 0xFF9A30);
        }
        super.render(stack, mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Mod.EventBusSubscriber(modid = AdamantiumMod.MOD_ID, value = Dist.CLIENT)
    public static class Opener {
        @SubscribeEvent
        public static void onOpen(GuiOpenEvent event) {
            if (event.getGui() != null && event.getGui().getClass() == MainMenuScreen.class) {
                event.setGui(new AdamantiumMenu());
            }
        }
    }
}
