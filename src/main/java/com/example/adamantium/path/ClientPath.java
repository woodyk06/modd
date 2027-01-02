package com.example.adamantium.path;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SimpleSound;
import net.minecraft.util.SoundEvents;

/** Client copy of the progress. */
public class ClientPath {
    public static int kills;

    public static int bowKills;

    public static int fireKills;

    public static void acceptFire(int newKills, boolean unlocked) {
        fireKills = newKills;
        if (unlocked) {
            Minecraft minecraft = Minecraft.getInstance();
            minecraft.getSoundManager().play(SimpleSound.forUI(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.0F));
        }
    }

    public static void acceptBow(int newKills, boolean unlocked) {
        bowKills = newKills;
        if (unlocked) {
            Minecraft minecraft = Minecraft.getInstance();
            minecraft.getToasts().addToast(new ArcherToast(ArcherPath.stage(newKills)));
            minecraft.getSoundManager().play(SimpleSound.forUI(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.0F));
        }
    }

    public static void accept(int newKills, int unlocked) {
        kills = newKills;
        if (unlocked > 0) {
            Minecraft minecraft = Minecraft.getInstance();
            minecraft.getToasts().addToast(new PathToast(unlocked));
            minecraft.getSoundManager().play(SimpleSound.forUI(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.0F));
        }
    }
}
