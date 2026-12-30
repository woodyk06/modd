package com.example.adamantium.infection;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.monster.AbstractSkeletonEntity;
import net.minecraft.entity.monster.StrayEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class InfectedStrayEntity extends StrayEntity implements InfectedMob {
    public InfectedStrayEntity(EntityType<? extends StrayEntity> type, World world) {
        super(type, world);
        this.xpReward = 15;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return AbstractSkeletonEntity.createAttributes()
                .add(Attributes.MAX_HEALTH, 34.0D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.ARMOR, 3.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.27D)
                .add(Attributes.FOLLOW_RANGE, 40.0D);
    }

    @Override
    protected ResourceLocation getDefaultLootTable() {
        return EntityType.STRAY.getDefaultLootTable();
    }

    @Override
    protected AbstractArrowEntity getArrow(ItemStack stack, float velocity) {
        AbstractArrowEntity arrow = super.getArrow(stack, velocity);
        arrow.setBaseDamage(arrow.getBaseDamage() + 2.0D);
        return arrow;
    }

    @Override
    protected boolean isSunBurnTick() {
        return false;
    }
}
