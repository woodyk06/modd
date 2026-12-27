package com.example.adamantium.creature;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.monster.AbstractSkeletonEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;

/**
 * The fallen champion of the warriors: an armoured skeleton that guards the chronicle of the ruins.
 * He does not burn in daylight and fights with sword and shield of iron until he crumbles.
 */
public class FallenChampionEntity extends AbstractSkeletonEntity {
    public FallenChampionEntity(EntityType<? extends FallenChampionEntity> type, World world) {
        super(type, world);
        xpReward = 40;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 160D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, 9D)
                .add(Attributes.ARMOR, 8D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.4D)
                .add(Attributes.FOLLOW_RANGE, 28.0D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new SwimGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2D, true));
        goalSelector.addGoal(6, new WaterAvoidingRandomWalkingGoal(this, 0.7D));
        goalSelector.addGoal(7, new LookAtGoal(this, PlayerEntity.class, 10.0F));
        goalSelector.addGoal(8, new LookRandomlyGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, true));
    }

    /** The champion never switches to the vanilla bow goal: his own goals above are final. */
    @Override
    public void reassessWeaponGoal() {
    }

    /** Unlike ordinary skeletons the champion is not harmed by sunlight: the ruins stand under the open sky. */
    @Override
    protected boolean isSunBurnTick() {
        return false;
    }

    @Override
    protected void populateDefaultEquipmentSlots(DifficultyInstance difficulty) {
        setItemSlot(EquipmentSlotType.MAINHAND, new ItemStack(Items.IRON_SWORD));
        setItemSlot(EquipmentSlotType.HEAD, new ItemStack(Items.IRON_HELMET));
    }

    @Override
    protected SoundEvent getStepSound() {
        return CreatureRegistry.CHAMPION_SOUNDS.get(1).get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(getStepSound(), 0.45F, 0.85F + random.nextFloat() * 0.2F);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return CreatureRegistry.CHAMPION_SOUNDS.get(0).get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return CreatureRegistry.CHAMPION_SOUNDS.get(2).get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return CreatureRegistry.CHAMPION_SOUNDS.get(3).get();
    }

    @Override
    protected ResourceLocation getDefaultLootTable() {
        return new ResourceLocation(AdamantiumMod.MOD_ID, "entities/fallen_champion");
    }
}
