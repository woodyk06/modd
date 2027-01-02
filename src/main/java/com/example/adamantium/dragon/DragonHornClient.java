package com.example.adamantium.dragon;

import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundNBT;

/** Client copy of the dragon horn data. */
public final class DragonHornClient {
    private static CompoundNBT data = new CompoundNBT();
    private static int version;

    private DragonHornClient() {
    }

    public static void open() {
        Minecraft.getInstance().setScreen(new DragonHornScreen());
    }

    public static void accept(CompoundNBT tag) {
        data = tag == null ? new CompoundNBT() : tag;
        version++;
    }

    public static CompoundNBT data() {
        return data;
    }

    public static int version() {
        return version;
    }
}
