package com.example.adamantium.artifact;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;

/** An item that can be placed into one of the six artifact slots and shows its stat on hover. */
public class ArtifactItem extends Item {
    private final String tooltipKey;

    public ArtifactItem(Properties properties, String tooltipKey) {
        super(properties);
        this.tooltipKey = tooltipKey;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip,
                                ITooltipFlag flag) {
        tooltip.add(new TranslationTextComponent("artifact.adamantium.tooltip").withStyle(TextFormatting.GRAY));
        tooltip.add(new TranslationTextComponent(tooltipKey).withStyle(TextFormatting.GOLD));
    }
}
