package com.example.adamantium.lore;

import net.minecraft.client.Minecraft;

/** Client copy of the progress. */
public class LoreClient {
    public static int mask;

    public static void open() {
        Minecraft.getInstance().setScreen(new ChronicleScreen(-1));
    }

    /** found is the number of a new record, or -1 for a plain synchronisation. */
    public static void accept(int newMask, int found) {
        mask = newMask;
        if (found >= 0) {
            Minecraft minecraft = Minecraft.getInstance();
            minecraft.getToasts().addToast(new RecordToast(found));
            minecraft.setScreen(new ChronicleScreen(found));
        }
    }
}
