package com.example.adamantium;

import net.minecraft.client.gui.screen.ConfirmBackupScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.Widget;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The Infected Wastes dimension is added by a datapack, which makes every save report itself as
 * experimental. This presses the confirmation button on the experimental warning dialog and its
 * "backup" prompt automatically, so entering a world never stops at that screen.
 */
@Mod.EventBusSubscriber(modid = AdamantiumMod.MOD_ID, value = Dist.CLIENT)
public final class ExperimentalWarningBypass {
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
                    ((Button) widget).onPress();
                    return;
                }
            }
        }
    }
}
