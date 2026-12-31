package com.example.adamantium.dragon;

/** Three armor slots of the dark dragon: head, body and tail. */
public enum DragonArmorSlot {
    HEAD(0, "helmet"),
    BODY(1, "chestplate"),
    TAIL(2, "tailguard");

    public final int index;
    /** Suffix of the item id, e.g. adamantium_dragon_chestplate. */
    public final String itemPart;

    DragonArmorSlot(int index, String itemPart) {
        this.index = index;
        this.itemPart = itemPart;
    }
}
