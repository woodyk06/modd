package com.example.adamantium.infection;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.monster.ZombieEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;

public class InfectedZombieEntity extends ZombieEntity implements InfectedMob {
    public InfectedZombieEntity(EntityType<? extends ZombieEntity> type, World world) {
        super(type, world);
        this.xpReward = 15;
        this.setCanBreakDoors(true);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return ZombieEntity.createAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.27D)
                .add(Attributes.FOLLOW_RANGE, 40.0D);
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
    protected ResourceLocation getDefaultLootTable() {
        return EntityType.ZOMBIE.getDefaultLootTable();
    }

    @Override
    protected boolean isSunBurnTick() {
        return false;
    }

    @Override
    protected boolean isSunSensitive() {
        return false;
    }
}
