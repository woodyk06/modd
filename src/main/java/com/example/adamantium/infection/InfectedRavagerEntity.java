package com.example.adamantium.infection;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.monster.RavagerEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class InfectedRavagerEntity extends RavagerEntity implements InfectedMob {
    public InfectedRavagerEntity(EntityType<? extends RavagerEntity> type, World world) {
        super(type, world);
        this.xpReward = 15;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return RavagerEntity.createAttributes()
                .add(Attributes.MAX_HEALTH, 130.0D)
                .add(Attributes.ATTACK_DAMAGE, 14.0D)
                .add(Attributes.ARMOR, 6.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.FOLLOW_RANGE, 46.0D);
    }

    @Override
    protected ResourceLocation getDefaultLootTable() {
        return EntityType.RAVAGER.getDefaultLootTable();
    }

    @Override
    protected boolean isSunBurnTick() {
        return false;
    }
}
