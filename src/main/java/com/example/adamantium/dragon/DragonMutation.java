package com.example.adamantium.dragon;

import java.util.Random;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;

/**
 * Fixed rare colour mutations. Each mutation has its own recoloured texture set for every dragon
 * species; it is passed from parents to the egg, the hatchling and the pedigree records.
 */
public final class DragonMutation {
    public static final int NONE = 0;
    public static final int MIDNIGHT = 1;
    public static final int GOLDEN = 2;
    public static final int SPECTRAL = 3;
    public static final int COUNT = 4;

    private static final String[] IDS = {"", "midnight", "golden", "spectral"};
    private static final int[] COLORS = {0xFFFFFF, 0x7C9CFF, 0xFFD24A, 0xBFF4FF};
    private static final TextFormatting[] STYLES = {
            TextFormatting.WHITE, TextFormatting.BLUE, TextFormatting.GOLD, TextFormatting.AQUA};
    private static final int[] RARE = {MIDNIGHT, GOLDEN, SPECTRAL};

    private DragonMutation() {
    }

    public static int clamp(int mutation) {
        return mutation >= 0 && mutation < COUNT ? mutation : NONE;
    }

    public static String id(int mutation) {
        return IDS[clamp(mutation)];
    }

    public static int byId(String id) {
        for (int i = 0; i < IDS.length; i++) {
            if (IDS[i].equals(id)) {
                return i;
            }
        }
        return NONE;
    }

    /** RGB without alpha, used for GUI text. */
    public static int color(int mutation) {
        return COLORS[clamp(mutation)];
    }

    public static TextFormatting style(int mutation) {
        return STYLES[clamp(mutation)];
    }

    public static ITextComponent name(int mutation) {
        return new TranslationTextComponent("dragon.adamantium.mutation." + id(mutation));
    }

    private static int random(Random random) {
        return RARE[random.nextInt(RARE.length)];
    }

    /**
     * Mutation chance for an offspring: 5% with no mutated parents, 15% with one, 25% with two.
     * A mutated parent passes its own colour; two different colours pick one at random. If neither
     * parent is mutated, the roll grants a random rare colour instead.
     */
    public static int inherit(Random random, int first, int second) {
        first = clamp(first);
        second = clamp(second);
        int chance = 5 + (first != NONE ? 10 : 0) + (second != NONE ? 10 : 0);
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
