package com.example.adamantium.dragon;

/** Three Ice and Fire style dragon armor tiers. Each piece adds armor and maximum health to the dragon. */
public enum DragonArmorTier {
    ADAMANTIUM(0, "adamantium", 10.0D, new double[]{2.0D, 5.0D, 2.0D}),
    REINFORCED(1, "reinforced", 20.0D, new double[]{3.0D, 7.0D, 3.0D}),
    ANCIENT(2, "ancient", 30.0D, new double[]{4.0D, 9.0D, 4.0D});

    public final int index;
    public final String id;
    /** Bonus to the dragon's maximum health for every equipped piece. */
    public final double health;
    private final double[] armor;

    DragonArmorTier(int index, String id, double health, double[] armor) {
        this.index = index;
        this.id = id;
        this.health = health;
        this.armor = armor;
    }

    public double armor(DragonArmorSlot slot) {
        return armor[slot.index];
    }

    public static DragonArmorTier byIndex(int index) {
        for (DragonArmorTier tier : values()) {
            if (tier.index == index) return tier;
        }
        return null;
    }
}
