package com.example.adamantium.fire;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.IItemTier;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;

/** The fire sword. Weak ignition on every hit; the fire branch makes the flame stronger. */
public class FireSwordItem extends SwordItem {
    public FireSwordItem(IItemTier tier, int damage, float speed, Properties properties) {
        super(tier, damage, speed, properties);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        int seconds = 2;
        if (attacker instanceof PlayerEntity) seconds += FirePath.stage(FirePath.kills((PlayerEntity) attacker));
        target.setSecondsOnFire(seconds);
        return super.hurtEnemy(stack, target, attacker);
    }
}
