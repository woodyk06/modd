package com.example.adamantium.lore;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;

/** The Seal Warden's tablet: a single line of the old city's story shown as a tooltip. */
public class SealedTabletItem extends Item {
    private final String tooltipKey;

    public SealedTabletItem(Properties properties) {
        this(properties, "item.adamantium.sealed_tablet.tooltip");
    }

    public SealedTabletItem(Properties properties, String tooltipKey) {
        super(properties);
        this.tooltipKey = tooltipKey;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip,
                                ITooltipFlag flag) {
        tooltip.add(new TranslationTextComponent(tooltipKey).withStyle(TextFormatting.GRAY));
    }
}
