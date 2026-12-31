package com.example.adamantium.dragon;

import java.util.EnumSet;
import net.minecraft.entity.EntityPredicate;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.TargetGoal;

/**
 * Ice and Fire style owner defence: a tamed dragon that is not sitting and is close to its owner
 * retaliates against whoever hurt the owner ({@code respondToAttacker = true}) or helps the owner
 * attack the mob the owner hit ({@code respondToAttacker = false}).
 */
public class DragonDefendOwnerGoal extends TargetGoal {
    private final InfectedDragonEntity dragon;
    private final boolean respondToAttacker;
    private LivingEntity candidate;
    private int timestamp;

    public DragonDefendOwnerGoal(InfectedDragonEntity dragon, boolean respondToAttacker) {
        super(dragon, false);
        this.dragon = dragon;
        this.respondToAttacker = respondToAttacker;
        this.setFlags(EnumSet.of(Goal.Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        if (!dragon.isTame() || dragon.isOrderedToSit() || dragon.isInSittingPose()
                || dragon.getControllingPassenger() != null || dragon.isFlying() || dragon.isHovering()) {
            return false;
        }
        LivingEntity owner = dragon.getOwner();
        if (owner == null || !owner.isAlive()) {
            return false;
        }
        candidate = respondToAttacker ? owner.getLastHurtByMob() : owner.getLastHurtMob();
        int currentTimestamp = respondToAttacker
                ? owner.getLastHurtByMobTimestamp() : owner.getLastHurtMobTimestamp();
        if (currentTimestamp == timestamp || candidate == null || candidate == owner || candidate == dragon
                || !candidate.isAlive()) {
            return false;
        }
        // Only defend when the dragon is actually near its owner.
        double range = dragon.getAttributeValue(Attributes.FOLLOW_RANGE);
        if (dragon.distanceToSqr(owner) > range * range) {
            return false;
        }
        return canAttack(candidate, EntityPredicate.DEFAULT) && dragon.wantsToAttack(candidate, owner);
    }

    @Override
    public void start() {
        dragon.setTarget(candidate);
        LivingEntity owner = dragon.getOwner();
        if (owner != null) {
            timestamp = respondToAttacker
                    ? owner.getLastHurtByMobTimestamp() : owner.getLastHurtMobTimestamp();
        }
        super.start();
    }
}
