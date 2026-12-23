package com.example.adamantium.perfect;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectType;
import net.minecraft.util.DamageSource;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.PotionEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Armor bonuses. All of them run on the server. */
public class PerfectEvents {
    // damage taken off by every piece and by the full set, for levels 1..3
    private static final float[] PER_PIECE = {0.035F, 0.045F, 0.055F};
    private static final float[] FULL_SET = {0.06F, 0.07F, 0.08F};
    private static final float[] RESIST_EFFECT = {0.30F, 0.45F, 0.60F};

    /** Level of one armor piece, 0 if it is not perfect armor. */
    private static int level(ItemStack stack) {
        if (stack.getItem() instanceof ArmorItem
                && ((ArmorItem) stack.getItem()).getMaterial() instanceof PerfectArmorMaterial) {
            return ((PerfectArmorMaterial) ((ArmorItem) stack.getItem()).getMaterial()).level;
        }
        return 0;
    }

    /** Level of a full set (the weakest piece counts), 0 if the set is not full. */
    private static int setLevel(LivingEntity entity) {
        int lowest = 3;
        for (ItemStack stack : entity.getArmorSlots()) {
            lowest = Math.min(lowest, level(stack));
        }
        return lowest;
    }

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (!(event.getEntityLiving() instanceof PlayerEntity)) return;
        if (event.getSource() == DamageSource.OUT_OF_WORLD || event.getSource() == DamageSource.STARVE) return;
        float reduction = 0.0F;
        for (ItemStack stack : event.getEntityLiving().getArmorSlots()) {
            int level = level(stack);
            if (level > 0) reduction += PER_PIECE[level - 1];
        }
        int set = setLevel(event.getEntityLiving());
        if (set > 0) reduction += FULL_SET[set - 1];
        event.setAmount(event.getAmount() * (1.0F - reduction));
    }

    @SubscribeEvent
    public static void onEffect(PotionEvent.PotionApplicableEvent event) {
        LivingEntity entity = event.getEntityLiving();
        if (entity.level.isClientSide || event.getPotionEffect().getEffect().getCategory() != EffectType.HARMFUL) return;
        int set = setLevel(entity);
        if (set > 0 && entity.getRandom().nextFloat() < RESIST_EFFECT[set - 1]) {
            event.setResult(Event.Result.DENY);
        }
    }

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event) {
        PlayerEntity player = event.player;
        if (event.phase != TickEvent.Phase.END || !(player.level instanceof ServerWorld)
                || player.tickCount % 8 != 0 || player.isInvisible() || player.isSpectator()) return;
        int set = setLevel(player);
        if (set == 0) return;
        ServerWorld world = (ServerWorld) player.level;
        world.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 0.3, player.getZ(),
                set == 1 ? 1 : 2, 0.35, 0.3, 0.35, 0.005);
        if (set == 3) {
            world.sendParticles(ParticleTypes.ENCHANT, player.getX(), player.getY() + 1.6, player.getZ(),
                    8, 0.4, 0.2, 0.4, 0.4);
        }
    }
}
