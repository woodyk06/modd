package com.example.adamantium;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.ConfirmBackupScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.Widget;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The Infected Wastes dimension is added by a datapack, which makes every save report itself as
 * experimental. This presses the confirmation button on the experimental warning dialog and its
 * "backup" prompt automatically, so entering a world never stops at that screen.
 *
 * The press is deferred to the next client tick on purpose: the dialog is opened from inside
 * {@code Minecraft.loadWorld}, while that method still holds the world's session.lock. Pressing
 * the button synchronously from the GUI init event tries to open the save again in the same
 * frame, fails to write session.lock ("locked by another process") and leaves the player on the
 * "Failed to read level data" toast. By the next tick loadWorld has returned and released the
 * lock, so the normal flow (backup + load) succeeds.
 */
@Mod.EventBusSubscriber(modid = AdamantiumMod.MOD_ID, value = Dist.CLIENT)
public final class ExperimentalWarningBypass {
    private static ConfirmBackupScreen pendingScreen;
    private static Button pendingButton;

    private ExperimentalWarningBypass() {
    }

    @SubscribeEvent
    public static void onInitGui(GuiScreenEvent.InitGuiEvent.Post event) {
        Screen screen = event.getGui();
        if (!(screen instanceof ConfirmBackupScreen)) {
            return;
        }
        ITextComponent title = screen.getTitle();
        if (!(title instanceof TranslationTextComponent)) {
            return;
        }
        String titleKey = ((TranslationTextComponent) title).getKey();
        boolean experimental = "selectWorld.backupQuestion.experimental".equals(titleKey)
                || "selectWorld.backupQuestion.customized".equals(titleKey);
        if (!experimental) {
            return;
        }
        for (Widget widget : event.getWidgetList()) {
            if (widget instanceof Button) {
                ITextComponent message = ((Button) widget).getMessage();
                if (message instanceof TranslationTextComponent
                        && "selectWorld.backupJoinConfirmButton".equals(((TranslationTextComponent) message).getKey())) {
                    pendingScreen = (ConfirmBackupScreen) screen;
                    pendingButton = (Button) widget;
                    return;
                }
            }
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || pendingScreen == null) {
            return;
        }
        ConfirmBackupScreen screen = pendingScreen;
        Button button = pendingButton;
        pendingScreen = null;
        pendingButton = null;
        if (Minecraft.getInstance().screen == screen) {
            button.onPress();
        }
    }
}
