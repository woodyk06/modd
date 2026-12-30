package com.example.adamantium.bestiary;

import net.minecraft.client.Minecraft;

/** Client copy of the discovered creatures. */
public class BestiaryClient {
    public static int mask;

    public static void open() {
        Minecraft.getInstance().setScreen(new BestiaryScreen());
    }

    /** found is the entry number of a newly discovered creature, or -1 for a plain sync. */
    public static void accept(int newMask, int found) {
        mask = newMask;
        if (found >= 0 && found < Bestiary.KEYS.length) {
            Minecraft.getInstance().getToasts().addToast(new BestiaryToast(found));
            BestiaryScreen.show(found);
        }
    }
}
