package com.example.adamantium.infection;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.monster.DrownedEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;

public class InfectedDrownedEntity extends DrownedEntity implements InfectedMob {
    public InfectedDrownedEntity(EntityType<? extends DrownedEntity> type, World world) {
        super(type, world);
        this.xpReward = 15;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return DrownedEntity.createAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.FOLLOW_RANGE, 40.0D);
    }

    @Override
    protected ResourceLocation getDefaultLootTable() {
        return EntityType.DROWNED.getDefaultLootTable();
    }

    @Override
    public ILivingEntityData finalizeSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason,
                                           ILivingEntityData spawnData, CompoundNBT dataTag) {
        ILivingEntityData result = super.finalizeSpawn(world, difficulty, reason, spawnData, dataTag);
        this.setBaby(false);
        this.setCanBreakDoors(true);
        return result;
    }

    @Override
    protected boolean isSunBurnTick() {
        return false;
    }
}
