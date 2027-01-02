package com.example.adamantium.path;

import com.example.adamantium.AdamantiumMod;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.Item;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.BasicParticleType;
import net.minecraft.particles.ParticleType;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.ArrowLooseEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** The archer branch: kills with arrows from any bow unlock damage and draw speed bonuses. */
public class ArcherPath {
    public static final int[] KILLS = {15, 30};
    public static final int[] BONUS = {5, 10}; // percent of damage and draw speed, for each stage
    public static final String ARROW_TAG = "AdamantiumRadiant";
    private static final String BOW_ARROW_TAG = "AdamantiumBowArrow";
    private static final String TAG = "AdamantiumBowKills";
    private static final Map<UUID, Long> BOW_RELEASE = new HashMap<>();

    public static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, AdamantiumMod.MOD_ID);
    public static final RegistryObject<BasicParticleType> TRAIL =
            PARTICLES.register("radiant_trail", () -> new BasicParticleType(false));
    public static final RegistryObject<BasicParticleType> DARK_TRAIL =
            PARTICLES.register("dark_trail", () -> new BasicParticleType(false));
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, AdamantiumMod.MOD_ID);
    public static final RegistryObject<SoundEvent> SHOOT = SOUNDS.register("item.radiant_bow.shoot",
            () -> new SoundEvent(new ResourceLocation(AdamantiumMod.MOD_ID, "item.radiant_bow.shoot")));
    public static final RegistryObject<Item> BOW = AdamantiumMod.ITEMS.register("radiant_bow",
            () -> new RadiantBowItem(new Item.Properties().durability(1200).tab(AdamantiumMod.TAB)));

    private static final List<AbstractArrowEntity> FLYING = new ArrayList<>();

    public static void register(IEventBus bus) {
        PARTICLES.register(bus);
        SOUNDS.register(bus);
        MinecraftForge.EVENT_BUS.addListener(ArcherPath::onDeath);
        MinecraftForge.EVENT_BUS.addListener(ArcherPath::onHurt);
        MinecraftForge.EVENT_BUS.addListener(ArcherPath::onImpact);
        MinecraftForge.EVENT_BUS.addListener(ArcherPath::onTick);
        MinecraftForge.EVENT_BUS.addListener(ArcherPath::onLogin);
        MinecraftForge.EVENT_BUS.addListener(ArcherPath::onRespawn);
        MinecraftForge.EVENT_BUS.addListener(ArcherPath::onArrowLoose);
        MinecraftForge.EVENT_BUS.addListener(ArcherPath::onEntityJoin);
    }

    public static int kills(PlayerEntity player) {
        return player.getPersistentData().getCompound(PlayerEntity.PERSISTED_NBT_TAG).getInt(TAG);
    }

    /** How many stages are open (0..2). */
    public static int stage(int kills) {
        int stage = 0;
        while (stage < KILLS.length && kills >= KILLS[stage]) stage++;
        return stage;
    }

    /** Current bonus in percent for the opened stage. */
    public static float bonus(int kills) {
        int stage = stage(kills);
        return stage > 0 ? BONUS[stage - 1] : 0.0F;
    }

    static void track(AbstractArrowEntity arrow) {
        FLYING.add(arrow);
    }

    private static boolean radiant(Object source) {
        return source instanceof AbstractArrowEntity
                && ((AbstractArrowEntity) source).getPersistentData().getBoolean(ARROW_TAG);
    }

    private static boolean dark(Object source) {
        return source instanceof AbstractArrowEntity
                && ((AbstractArrowEntity) source).getPersistentData().getBoolean(DarkBowItem.ARROW_TAG);
    }

    /** Only arrows released from a bow count, whatever the bow; crossbows do not. */
    private static boolean bowArrow(Object source) {
        return source instanceof AbstractArrowEntity
                && ((AbstractArrowEntity) source).getPersistentData().getBoolean(BOW_ARROW_TAG);
    }

    /** Draw speed bonus for every bow, plus marking the arrow that is about to be fired. */
    private static void onArrowLoose(ArrowLooseEvent event) {
        PlayerEntity player = event.getPlayer();
        float percent = bonus(kills(player));
        if (percent > 0.0F && event.getCharge() > 0) {
            event.setCharge(Math.round(event.getCharge() * (1.0F + percent / 100.0F)));
        }
        if (!event.getWorld().isClientSide && event.hasAmmo() && event.getCharge() >= 3) {
            BOW_RELEASE.put(player.getUUID(), event.getWorld().getGameTime());
        }
    }

    private static void onEntityJoin(EntityJoinWorldEvent event) {
        if (event.getWorld().isClientSide || !(event.getEntity() instanceof AbstractArrowEntity)) return;
        AbstractArrowEntity arrow = (AbstractArrowEntity) event.getEntity();
        Entity owner = arrow.getOwner();
        if (!(owner instanceof ServerPlayerEntity)) return;
        Long tick = BOW_RELEASE.remove(owner.getUUID());
        if (tick != null && tick == event.getWorld().getGameTime()) {
            arrow.getPersistentData().putBoolean(BOW_ARROW_TAG, true);
        }
    }

    private static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntityLiving() instanceof IMob) || !bowArrow(event.getSource().getDirectEntity())
                || !(event.getSource().getEntity() instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) event.getSource().getEntity();
        int before = kills(player);
        int after = before + 1;
        CompoundNBT data = player.getPersistentData();
        CompoundNBT saved = data.getCompound(PlayerEntity.PERSISTED_NBT_TAG);
        saved.putInt(TAG, after);
        data.put(PlayerEntity.PERSISTED_NBT_TAG, saved);
        PathNetwork.sendBow(player, after, stage(after) > stage(before));
    }

    private static void onHurt(LivingHurtEvent event) {
        if (bowArrow(event.getSource().getDirectEntity()) && event.getSource().getEntity() instanceof ServerPlayerEntity) {
            float percent = bonus(kills((ServerPlayerEntity) event.getSource().getEntity()));
            if (percent > 0.0F) {
                event.setAmount(event.getAmount() * (1.0F + percent / 100.0F));
            }
        }
    }

    /** A small flash of sparks where a radiant arrow lands. */
    private static void onImpact(ProjectileImpactEvent.Arrow event) {
        if (radiant(event.getArrow()) && event.getArrow().level instanceof ServerWorld) {
            AbstractArrowEntity arrow = event.getArrow();
            ((ServerWorld) arrow.level).sendParticles(dark(arrow) ? DARK_TRAIL.get() : TRAIL.get(),
                    arrow.getX(), arrow.getY(), arrow.getZ(), 10, 0.15, 0.15, 0.15, 0.06);
        }
    }

    private static void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Iterator<AbstractArrowEntity> arrows = FLYING.iterator();
        while (arrows.hasNext()) {
            AbstractArrowEntity arrow = arrows.next();
            Vector3d motion = arrow.getDeltaMovement();
            // gone, stuck in a block, or very old
            if (!arrow.isAlive() || motion.lengthSqr() < 0.05 || arrow.tickCount > 100) {
                arrows.remove();
                continue;
            }
            if (arrow.level instanceof ServerWorld) {
                // two points per tick so that the thin trail has no gaps
                for (int i = 0; i < 2; i++) {
                    ((ServerWorld) arrow.level).sendParticles(dark(arrow) ? DARK_TRAIL.get() : TRAIL.get(),
                            arrow.getX() - motion.x * i * 0.5,
                            arrow.getY() - motion.y * i * 0.5, arrow.getZ() - motion.z * i * 0.5, 1, 0, 0, 0, 0);
                }
            }
        }
    }

    private static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        sync(event.getPlayer());
    }

    private static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        sync(event.getPlayer());
    }

    private static void sync(PlayerEntity player) {
        if (player instanceof ServerPlayerEntity) PathNetwork.sendBow((ServerPlayerEntity) player, kills(player), false);
    }
}
