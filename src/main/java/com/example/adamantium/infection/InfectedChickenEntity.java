package com.example.adamantium.infection;

import net.minecraft.entity.AgeableEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.passive.ChickenEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

public class InfectedChickenEntity extends ChickenEntity implements InfectedMob {
    public InfectedChickenEntity(EntityType<? extends ChickenEntity> type, World world) {
        super(type, world);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return ChickenEntity.createAttributes()
                .add(Attributes.MAX_HEALTH, 10.0D)
                .add(Attributes.ARMOR, 1.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected ResourceLocation getDefaultLootTable() {
        return EntityType.CHICKEN.getDefaultLootTable();
    }

    @Override
    public ChickenEntity getBreedOffspring(ServerWorld world, AgeableEntity other) {
        InfectedChickenEntity chick = InfectionRegistry.INFECTED_CHICKEN.get().create(world);
        if (chick != null) {
            chick.setAge(-24000);
        }
        return chick;
    }
}
