package com.example.adamantium.dragon;

import java.util.Random;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;

/**
 * Rare colour breeds. Every species keeps its own base palette and has three fixed rare colour
 * variants derived from it (purple -> crimson/ethereal/abyssal, fire -> scarlet/white-hot/ashen,
 * ice -> polar/snow/turquoise, poison -> acid/swamp/emerald, legendary -> bronze/platinum/ruby).
 * The variant is stored as a per-species index (0 = original colours) and inherited by offspring.
 */
public final class DragonMutation {
    public static final int NONE = 0;
    /** 0 = original colours, 1..3 = the species' own rare variants. */
    public static final int COUNT = 4;

    private static final String[] SPECIES = {
            "infected_dragon", "fire_dragon", "ice_dragon", "poison_dragon", "legendary_dragon"};

    /** Variant ids per species, index 0 is always "no mutation". */
    private static final String[][] IDS = {
            {"", "crimson", "ethereal", "abyssal"},
            {"", "scarlet", "whitehot", "ashen"},
            {"", "polar", "snow", "turquoise"},
            {"", "acid", "swamp", "emerald"},
            {"", "bronze", "platinum", "ruby"}
    };

    /** GUI colours (RGB) matching each variant's textures. */
    private static final int[][] COLORS = {
            {0xFFFFFF, 0xE0487A, 0xCDB8FF, 0x7A5AD6},
            {0xFFFFFF, 0xF0432E, 0xFFE9A8, 0xC08060},
            {0xFFFFFF, 0x4F8FE8, 0xD6EEFF, 0x4FD6C8},
            {0xFFFFFF, 0xC8F048, 0x7E9A4E, 0x2FCB86},
            {0xFFFFFF, 0xC98A4A, 0xE8E6E0, 0xE84A6A}
    };

    private static final TextFormatting[][] STYLES = {
            {TextFormatting.WHITE, TextFormatting.RED, TextFormatting.LIGHT_PURPLE, TextFormatting.DARK_PURPLE},
            {TextFormatting.WHITE, TextFormatting.RED, TextFormatting.YELLOW, TextFormatting.GOLD},
            {TextFormatting.WHITE, TextFormatting.BLUE, TextFormatting.AQUA, TextFormatting.DARK_AQUA},
            {TextFormatting.WHITE, TextFormatting.YELLOW, TextFormatting.DARK_GREEN, TextFormatting.GREEN},
            {TextFormatting.WHITE, TextFormatting.GOLD, TextFormatting.GRAY, TextFormatting.RED}
    };

    private static final int[] RARE = {1, 2, 3};

    private DragonMutation() {
    }

    public static int clamp(int mutation) {
        return mutation >= 0 && mutation < COUNT ? mutation : NONE;
    }

    /** Accepts both "fire_dragon" and "adamantium:fire_dragon". Returns -1 for unknown species. */
    public static int speciesIndex(String species) {
        if (species == null) {
            return -1;
        }
        int colon = species.indexOf(':');
        String path = colon >= 0 ? species.substring(colon + 1) : species;
        for (int i = 0; i < SPECIES.length; i++) {
            if (SPECIES[i].equals(path)) {
                return i;
            }
        }
        return -1;
    }

    /** Variant id like "scarlet"; empty string for no mutation or unknown species. */
    public static String id(String species, int mutation) {
        int index = speciesIndex(species);
        int m = clamp(mutation);
        return index < 0 || m == NONE ? "" : IDS[index][m];
    }

    /** Texture file suffix: "" for original colours, "_scarlet" etc. for a rare variant. */
    public static String fileSuffix(String species, int mutation) {
        String id = id(species, mutation);
        return id.isEmpty() ? "" : "_" + id;
    }

    /** RGB without alpha, used for GUI text and frames. */
    public static int color(String species, int mutation) {
        int index = speciesIndex(species);
        int m = clamp(mutation);
        return index < 0 || m == NONE ? 0xFFFFFF : COLORS[index][m];
    }

    public static TextFormatting style(String species, int mutation) {
        int index = speciesIndex(species);
        return index < 0 ? TextFormatting.WHITE : STYLES[index][clamp(mutation)];
    }

    public static ITextComponent name(String species, int mutation) {
        int index = speciesIndex(species);
        int m = clamp(mutation);
        if (index < 0 || m == NONE) {
            return new StringTextComponent("");
        }
        return new TranslationTextComponent("dragon.adamantium.mutation." + SPECIES[index] + "." + IDS[index][m]);
    }

    private static int random(Random random) {
        return RARE[random.nextInt(RARE.length)];
    }

    /**
     * Mutation chance for an offspring: 10% with no mutated parents, 20% with one, 30% with two.
     * A mutated parent passes its own rare variant; two different variants pick one at random.
     * If neither parent is mutated, the roll grants a random rare variant of the species instead.
     */
    public static int inherit(Random random, int first, int second) {
        first = clamp(first);
        second = clamp(second);
        int chance = 10 + (first != NONE ? 10 : 0) + (second != NONE ? 10 : 0);
        if (random.nextInt(100) >= chance) {
            return NONE;
        }
        if (first != NONE && second != NONE) {
            return random.nextBoolean() ? first : second;
        }
        if (first != NONE) {
            return first;
        }
        if (second != NONE) {
            return second;
        }
        return random(random);
    }
}
