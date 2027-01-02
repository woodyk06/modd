package com.example.adamantium.path;

import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.BowItem;
import net.minecraft.util.SoundCategory;

/** Dark adamantium bow: slightly below the Radiant Bow, far above a regular bow. */
public class DarkBowItem extends BowItem {
    public static final double DAMAGE_MULTIPLIER = 1.8D;
    public static final String ARROW_TAG = "AdamantiumDarkBow";

    public DarkBowItem(Properties properties) {
        super(properties);
    }

    @Override
    public AbstractArrowEntity customArrow(AbstractArrowEntity arrow) {
        // the Power enchantment is already included, so the whole damage is scaled
        arrow.setBaseDamage(arrow.getBaseDamage() * DAMAGE_MULTIPLIER);
        arrow.getPersistentData().putBoolean(ArcherPath.ARROW_TAG, true);
        arrow.getPersistentData().putBoolean(ARROW_TAG, true);
        if (!arrow.level.isClientSide) {
            ArcherPath.track(arrow);
            arrow.level.playSound(null, arrow.getX(), arrow.getY(), arrow.getZ(), ArcherPath.SHOOT.get(),
                    SoundCategory.PLAYERS, 0.45F, 0.9F + random.nextFloat() * 0.1F);
        }
        return arrow;
    }
}
