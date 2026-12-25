package com.example.adamantium.path;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;

/** Twice the damage of a normal bow. */
public class RadiantBowItem extends BowItem {
    public RadiantBowItem(Properties properties) {
        super(properties);
    }

    @Override
    public AbstractArrowEntity customArrow(AbstractArrowEntity arrow) {
        // the Power enchantment is already included, so everything is doubled
        arrow.setBaseDamage(arrow.getBaseDamage() * 2.0D);
        arrow.getPersistentData().putBoolean(ArcherPath.ARROW_TAG, true);
        if (!arrow.level.isClientSide) {
            ArcherPath.track(arrow);
            arrow.level.playSound(null, arrow.getX(), arrow.getY(), arrow.getZ(), ArcherPath.SHOOT.get(),
                    SoundCategory.PLAYERS, 0.45F, 0.95F + random.nextFloat() * 0.1F);
        }
        return arrow;
    }

    @Override
    public void releaseUsing(ItemStack stack, World world, LivingEntity entity, int timeLeft) {
        if (entity instanceof PlayerEntity && !world.isClientSide
                && ArcherPath.unlocked(ArcherPath.kills((PlayerEntity) entity))) {
            // the stage makes the bow draw 5% faster
            int used = getUseDuration(stack) - timeLeft;
            timeLeft = getUseDuration(stack) - Math.round(used * (1.0F + ArcherPath.BONUS / 100.0F));
        }
        super.releaseUsing(stack, world, entity, timeLeft);
    }
}
