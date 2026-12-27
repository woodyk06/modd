package com.example.adamantium.golem;

import java.util.List;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.World;
import net.minecraftforge.fml.RegistryObject;

/**
 * The Forgotten Sentinel: the Sunken Idol of the Old City, floating over its plaza on a stone
 * keel. It is no knight - a legless stone colossus with two colossal fists, a broken halo and
 * chained censers (see ForgottenSentinelModel), lit by the pale teal light of the Old City lamps.
 * In battle it keeps the three-distance seal fighting style (shockwave, seal slam, bolt) with
 * longer reach and heavier blows, and its cry can call up to three Cave Guardians, not two.
 */
public class ForgottenSentinelEntity extends SealWardenEntity {
    /** Pale teal light of the Old City's lamps, in place of the Warden's warm amber. */
    protected static final float[] TEAL = {0.35F, 0.9F, 0.82F};

    public ForgottenSentinelEntity(EntityType<? extends ForgottenSentinelEntity> type, World world) {
        super(type, world);
        xpReward = 80;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 190D)
                .add(Attributes.MOVEMENT_SPEED, 0.34D)
                .add(Attributes.ATTACK_DAMAGE, 17D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ARMOR, 14D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected List<RegistryObject<SoundEvent>> soundSet() {
        return GolemRegistry.SENTINEL_SOUNDS;
    }

    @Override
    protected float[] glow() {
        return TEAL;
    }

    @Override
    protected double pulseRadius() {
        return 5.6D;
    }

    @Override
    protected float pulseDamage() {
        return 11.0F;
    }

    @Override
    protected float boltDamage() {
        return 12.0F;
    }

    @Override
    protected float slamDamage() {
        return 14.0F;
    }

    @Override
    protected int maxSummons() {
        return 3;
    }

    @Override
    public float getVoicePitch() {
        return 0.62F + random.nextFloat() * 0.1F;
    }
}
