package com.example.adamantium.infection;

import net.minecraft.entity.AgeableEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

public class InfectedCowEntity extends CowEntity implements InfectedMob {
    public InfectedCowEntity(EntityType<? extends CowEntity> type, World world) {
        super(type, world);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return CowEntity.createAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.ARMOR, 2.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected ResourceLocation getDefaultLootTable() {
        return EntityType.COW.getDefaultLootTable();
    }

    @Override
    public CowEntity getBreedOffspring(ServerWorld world, AgeableEntity other) {
        InfectedCowEntity calf = InfectionRegistry.INFECTED_COW.get().create(world);
        if (calf != null) {
            calf.setAge(-24000);
        }
        return calf;
    }
}
