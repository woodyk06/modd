package com.example.adamantium.infection;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.monster.WitherSkeletonEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class InfectedWitherSkeletonEntity extends WitherSkeletonEntity implements InfectedMob {
    public InfectedWitherSkeletonEntity(EntityType<? extends WitherSkeletonEntity> type, World world) {
        super(type, world);
        this.xpReward = 15;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return WitherSkeletonEntity.createAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.ATTACK_DAMAGE, 7.0D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.FOLLOW_RANGE, 40.0D);
    }

    @Override
    protected ResourceLocation getDefaultLootTable() {
        return EntityType.WITHER_SKELETON.getDefaultLootTable();
    }

    @Override
    protected boolean isSunBurnTick() {
        return false;
    }
}
