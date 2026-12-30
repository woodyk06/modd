package com.example.adamantium.infection;

import net.minecraft.entity.AgeableEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

public class InfectedSheepEntity extends SheepEntity implements InfectedMob {
    public InfectedSheepEntity(EntityType<? extends SheepEntity> type, World world) {
        super(type, world);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return SheepEntity.createAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.ARMOR, 2.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    public ResourceLocation getDefaultLootTable() {
        return this.isSheared() ? EntityType.SHEEP.getDefaultLootTable() : super.getDefaultLootTable();
    }

    @Override
    public SheepEntity getBreedOffspring(ServerWorld world, AgeableEntity other) {
        InfectedSheepEntity lamb = InfectionRegistry.INFECTED_SHEEP.get().create(world);
        if (lamb != null) {
            lamb.setAge(-24000);
            lamb.setColor(this.getRandom().nextBoolean() ? this.getColor()
                    : other instanceof SheepEntity ? ((SheepEntity) other).getColor() : this.getColor());
        }
        return lamb;
    }
}
