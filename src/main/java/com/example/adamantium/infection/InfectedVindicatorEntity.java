package com.example.adamantium.infection;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.monster.VindicatorEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class InfectedVindicatorEntity extends VindicatorEntity implements InfectedMob {
    public InfectedVindicatorEntity(EntityType<? extends VindicatorEntity> type, World world) {
        super(type, world);
        this.xpReward = 15;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return VindicatorEntity.createAttributes()
                .add(Attributes.MAX_HEALTH, 44.0D)
                .add(Attributes.ATTACK_DAMAGE, 9.0D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.36D)
                .add(Attributes.FOLLOW_RANGE, 42.0D);
    }

    @Override
    protected ResourceLocation getDefaultLootTable() {
        return EntityType.VINDICATOR.getDefaultLootTable();
    }

    @Override
    protected boolean isSunBurnTick() {
        return false;
    }
}
