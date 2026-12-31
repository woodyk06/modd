package com.example.adamantium.dragon;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;

/** A piece of dragon armor. Right-click a tamed dragon to put it on its matching slot. */
public class DragonArmorItem extends Item {
    private final DragonArmorTier tier;
    private final DragonArmorSlot slot;

    public DragonArmorItem(Properties properties, DragonArmorTier tier, DragonArmorSlot slot) {
        super(properties);
        this.tier = tier;
        this.slot = slot;
    }

    public DragonArmorTier getTier() {
        return tier;
    }

    public DragonArmorSlot getSlot() {
        return slot;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip,
                                ITooltipFlag flag) {
        tooltip.add(new TranslationTextComponent("tooltip.adamantium.dragon_armor",
                number(tier.armor(slot)), number(tier.health)).withStyle(TextFormatting.GRAY));
        tooltip.add(new TranslationTextComponent("tooltip.adamantium.dragon_armor.hint")
                .withStyle(TextFormatting.DARK_GRAY));
    }

    private static String number(double value) {
        return value == Math.floor(value) ? String.valueOf((int) value) : String.valueOf(value);
    }
}
