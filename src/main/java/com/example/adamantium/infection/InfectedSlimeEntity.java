package com.example.adamantium.infection;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.monster.SlimeEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;

public class InfectedSlimeEntity extends SlimeEntity implements InfectedMob {
    public InfectedSlimeEntity(EntityType<? extends SlimeEntity> type, World world) {
        super(type, world);
        this.xpReward = 15;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MobEntity.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 16.0D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.ARMOR, 2.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.FOLLOW_RANGE, 40.0D);
    }

    @Override
    protected ResourceLocation getDefaultLootTable() {
        return this.getSize() == 1 ? EntityType.SLIME.getDefaultLootTable() : super.getDefaultLootTable();
    }

    @Override
    public ILivingEntityData finalizeSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason,
                                           ILivingEntityData spawnData, CompoundNBT dataTag) {
        ILivingEntityData result = super.finalizeSpawn(world, difficulty, reason, spawnData, dataTag);
        int size = this.getSize();
        if (size < 2) {
            this.setSize(size + 1, true);
        }
        return result;
    }

    @Override
    protected boolean isSunBurnTick() {
        return false;
    }
}
