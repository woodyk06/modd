package com.example.adamantium.infection;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.monster.EndermanEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class InfectedEndermanEntity extends EndermanEntity implements InfectedMob {
    public InfectedEndermanEntity(EntityType<? extends EndermanEntity> type, World world) {
        super(type, world);
        this.xpReward = 15;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return EndermanEntity.createAttributes()
                .add(Attributes.MAX_HEALTH, 55.0D)
                .add(Attributes.ATTACK_DAMAGE, 9.0D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.34D)
                .add(Attributes.FOLLOW_RANGE, 48.0D);
    }

    @Override
    protected ResourceLocation getDefaultLootTable() {
        return EntityType.ENDERMAN.getDefaultLootTable();
    }

    @Override
    protected boolean isSunBurnTick() {
        return false;
    }
}
