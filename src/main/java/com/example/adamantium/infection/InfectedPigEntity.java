package com.example.adamantium.infection;

import net.minecraft.entity.AgeableEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

public class InfectedPigEntity extends PigEntity implements InfectedMob {
    public InfectedPigEntity(EntityType<? extends PigEntity> type, World world) {
        super(type, world);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return PigEntity.createAttributes()
                .add(Attributes.MAX_HEALTH, 22.0D)
                .add(Attributes.ARMOR, 2.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected ResourceLocation getDefaultLootTable() {
        return EntityType.PIG.getDefaultLootTable();
    }

    @Override
    public PigEntity getBreedOffspring(ServerWorld world, AgeableEntity other) {
        InfectedPigEntity piglet = InfectionRegistry.INFECTED_PIG.get().create(world);
        if (piglet != null) {
            piglet.setAge(-24000);
        }
        return piglet;
    }
}
