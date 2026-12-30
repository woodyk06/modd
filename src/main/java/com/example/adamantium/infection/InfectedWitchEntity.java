package com.example.adamantium.infection;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.monster.WitchEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class InfectedWitchEntity extends WitchEntity implements InfectedMob {
    public InfectedWitchEntity(EntityType<? extends WitchEntity> type, World world) {
        super(type, world);
        this.xpReward = 15;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return WitchEntity.createAttributes()
                .add(Attributes.MAX_HEALTH, 46.0D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.FOLLOW_RANGE, 44.0D);
    }

    @Override
    protected ResourceLocation getDefaultLootTable() {
        return EntityType.WITCH.getDefaultLootTable();
    }

    @Override
    protected boolean isSunBurnTick() {
        return false;
    }
}
