package com.example.adamantium.lore;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SimpleSound;

/** Client copy of the progress. */
public class LoreClient {
    public static int mask;
    /** Bits of the read Old City records, kept apart from the thirty faction records. */
    public static int oldCityMask;
    /** The echo of the past: until when the narrator lingers on the page, counted in client ticks. */
    public static final int ECHO_TICKS = 92;
    /** Faction of the narrator being shown, or -1 when no echo is playing. */
    public static int echoFaction = -1;
    public static int echoFound = -1;
    public static int echoTicks;

    public static void open() {
        Minecraft.getInstance().setScreen(new ChronicleScreen(-1));
    }

    /** found is the number of a new record, or -1 for a plain synchronisation. */
    public static void accept(int newMask, int newOldCityMask, int found) {
        mask = newMask;
        oldCityMask = newOldCityMask;
        if (found >= 0) {
            Minecraft minecraft = Minecraft.getInstance();
            minecraft.getToasts().addToast(new RecordToast(found));
            minecraft.setScreen(new ChronicleScreen(found));
        }
    }

    /** The record was just opened: the narrator steps out of the page for a few heartbeats. */
    public static void acceptEcho(int faction, int found) {
        echoFaction = Math.max(0, Math.min(2, faction));
        echoFound = found;
        echoTicks = 0;
        Minecraft.getInstance().getSoundManager().play(SimpleSound.forUI(Lore.ECHO.get(), 1.0F, 0.8F));
    }

    public static boolean echoActive() {
        return echoFaction >= 0 && echoTicks < ECHO_TICKS;
    }

    /** 0..1 strength of the echo, fading in quickly and dissolving slowly. */
    public static float echoAlpha() {
        if (echoFaction < 0) return 0.0F;
        int fadeIn = 10;
        int fadeOut = 26;
        float alpha;
        if (echoTicks < fadeIn) {
            alpha = (echoTicks + 0.5F) / fadeIn;
        } else if (echoTicks > ECHO_TICKS - fadeOut) {
            alpha = Math.max(0.0F, (ECHO_TICKS - echoTicks - 0.5F) / fadeOut);
        } else {
            alpha = 1.0F;
        }
        return Math.max(0.0F, Math.min(1.0F, alpha));
    }
}
