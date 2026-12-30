package com.example.adamantium.infection;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.monster.PillagerEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class InfectedPillagerEntity extends PillagerEntity implements InfectedMob {
    public InfectedPillagerEntity(EntityType<? extends PillagerEntity> type, World world) {
        super(type, world);
        this.xpReward = 15;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return PillagerEntity.createAttributes()
                .add(Attributes.MAX_HEALTH, 45.0D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.ARMOR, 3.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.32D)
                .add(Attributes.FOLLOW_RANGE, 42.0D);
    }

    @Override
    protected ResourceLocation getDefaultLootTable() {
        return EntityType.PILLAGER.getDefaultLootTable();
    }

    @Override
    protected boolean isSunBurnTick() {
        return false;
    }
}
