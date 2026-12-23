package com.example.adamantium.golem;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.world.BossInfo;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerBossInfo;

public class AdamantiumGolemEntity extends GolemEntity {
    private final ServerBossInfo bar = new ServerBossInfo(getDisplayName(), BossInfo.Color.YELLOW, BossInfo.Overlay.NOTCHED_10);

    public AdamantiumGolemEntity(EntityType<? extends AdamantiumGolemEntity> type, World world) {
        super(type, world);
        xpReward = 60;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 200D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 18D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ARMOR, 10D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected SoundEvent sound(int kind) {
        return GolemRegistry.GOLEM_SOUNDS.get(kind).get();
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        bar.setPercent(getHealth() / getMaxHealth());
    }

    @Override
    public void startSeenByPlayer(ServerPlayerEntity player) {
        super.startSeenByPlayer(player);
        bar.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayerEntity player) {
        super.stopSeenByPlayer(player);
        bar.removePlayer(player);
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT nbt) {
        super.readAdditionalSaveData(nbt);
        if (hasCustomName()) bar.setName(getDisplayName());
    }

    @Override
    public void setCustomName(ITextComponent name) {
        super.setCustomName(name);
        bar.setName(getDisplayName());
    }
}
