package com.example.adamantium.path;

import com.example.adamantium.AdamantiumMod;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.particles.ParticleType;
import net.minecraft.particles.BasicParticleType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** Stage 5 ability: the player leaps, spins and strikes the ground; a white wave hurts hostile mobs. */
public class SwordStorm {
    public static final float RADIUS = 7.0F;
    public static final float DAMAGE = 18.0F;
    public static final int COOLDOWN = 20 * 12;
    public static final int WINDUP = 10; // ticks between the leap and the strike

    public static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, AdamantiumMod.MOD_ID);
    public static final RegistryObject<BasicParticleType> SPARK =
            PARTICLES.register("storm_spark", () -> new BasicParticleType(false));
    public static final RegistryObject<BasicParticleType> SHARD =
            PARTICLES.register("storm_shard", () -> new BasicParticleType(false));

    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, AdamantiumMod.MOD_ID);
    public static final RegistryObject<SoundEvent> SOUND = SOUNDS.register("item.sword.storm",
            () -> new SoundEvent(new ResourceLocation(AdamantiumMod.MOD_ID, "item.sword.storm")));

    private static final List<Wave> WAVES = new ArrayList<>();

    private static class Wave {
        final UUID player;
        final ServerWorld world;
        Vector3d center;
        final Set<Integer> hit = new HashSet<>();
        int age;

        Wave(ServerPlayerEntity player) {
            this.player = player.getUUID();
            this.world = player.getLevel();
            this.center = player.position();
        }
    }

    public static void registerSounds(IEventBus bus) {
        SOUNDS.register(bus);
        PARTICLES.register(bus);
    }

    static void register() {
        MinecraftForge.EVENT_BUS.addListener(SwordStorm::onTick);
    }

    public static void cast(ServerPlayerEntity player) {
        Item sword = player.getMainHandItem().getItem();
        if (!player.isAlive() || player.isSpectator() || !SwordPath.isAdamantiumSword(player.getMainHandItem())
                || SwordPath.stage(SwordPath.kills(player)) < 5 || player.getCooldowns().isOnCooldown(sword)) {
            return;
        }
        // every adamantium sword shares the cooldown
        for (Item item : ForgeRegistries.ITEMS) {
            if (SwordPath.isAdamantiumSword(item.getDefaultInstance())) player.getCooldowns().addCooldown(item, COOLDOWN);
        }
        ServerWorld world = player.getLevel();
        world.playSound(null, player.blockPosition(), SOUND.get(), SoundCategory.PLAYERS, 0.55F, 1.0F);
        // leap into the air; the client plays the spin
        Vector3d motion = player.getDeltaMovement();
        player.setDeltaMovement(motion.x, 0.55D, motion.z);
        player.hurtMarked = true;
        PathNetwork.playStorm(player);
        WAVES.add(new Wave(player));
    }

    /** White sparks circle the player while the sword is raised. */
    private static void gather(ServerWorld world, ServerPlayerEntity player, int age) {
        for (int i = 0; i < 6; i++) {
            double angle = age * 0.7 + i * Math.PI / 3;
            double reach = 1.6 - age * 0.11;
            world.sendParticles(SPARK.get(), player.getX() + Math.cos(angle) * reach, player.getY() + 0.2 + age * 0.19,
                    player.getZ() + Math.sin(angle) * reach, 0, 0.0D, 0.04D, 0.0D, 1.0D);
        }
    }

    private static void strike(Wave wave, ServerPlayerEntity player) {
        wave.center = player.position();
        player.swing(Hand.MAIN_HAND, true);
        ServerWorld world = wave.world;
        world.playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 0.6F, 0.8F);
        world.sendParticles(ParticleTypes.FLASH, player.getX(), player.getY() + 1.0, player.getZ(), 1, 0, 0, 0, 0);
        for (int i = 0; i < 70; i++) {
            double angle = world.random.nextDouble() * Math.PI * 2;
            double push = 0.15 + world.random.nextDouble() * 0.35;
            world.sendParticles(SPARK.get(), player.getX(), player.getY() + 0.3, player.getZ(), 0,
                    Math.cos(angle) * push, world.random.nextDouble() * 0.35, Math.sin(angle) * push, 1.0D);
        }
    }

    private static void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Iterator<Wave> waves = WAVES.iterator();
        while (waves.hasNext()) {
            Wave wave = waves.next();
            ServerPlayerEntity player = wave.world.getServer().getPlayerList().getPlayer(wave.player);
            wave.age++;
            double radius = (wave.age - WINDUP) * 0.8;
            if (player == null || !player.isAlive() || player.getLevel() != wave.world || radius > RADIUS) {
                waves.remove();
                continue;
            }
            player.fallDistance = 0.0F; // the leap never hurts
            if (wave.age < WINDUP) {
                gather(wave.world, player, wave.age);
                continue;
            }
            if (wave.age == WINDUP) {
                strike(wave, player);
                continue;
            }
            ring(wave, radius);
            for (LivingEntity target : wave.world.getEntitiesOfClass(LivingEntity.class,
                    player.getBoundingBox().inflate(RADIUS + 2), e -> e instanceof IMob && e.isAlive())) {
                double dx = target.getX() - wave.center.x;
                double dz = target.getZ() - wave.center.z;
                double distance = Math.sqrt(dx * dx + dz * dz);
                if (distance > radius + 0.6 || Math.abs(target.getY() - wave.center.y) > 3 || !wave.hit.add(target.getId())) {
                    continue;
                }
                target.hurt(DamageSource.playerAttack(player), DAMAGE);
                double length = Math.max(distance, 0.1);
                target.setDeltaMovement(dx / length * 0.9, 0.55, dz / length * 0.9);
                wave.world.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY() + 1, target.getZ(),
                        1, 0, 0, 0, 0);
            }
        }
    }

    /** Two rings: tall white shards with sparks flying off them, and soft dust behind. */
    private static void ring(Wave wave, double radius) {
        int points = (int) (radius * 9) + 6;
        for (int i = 0; i < points; i++) {
            double angle = i * Math.PI * 2 / points + wave.age * 0.13;
            double cos = Math.cos(angle);
            double sin = Math.sin(angle);
            double x = wave.center.x + cos * radius;
            double z = wave.center.z + sin * radius;
            wave.world.sendParticles(SHARD.get(), x, wave.center.y + 0.35, z, 0, cos * 0.06, 0.07, sin * 0.06, 1.0D);
            if (i % 2 == 0) {
                wave.world.sendParticles(SPARK.get(), x, wave.center.y + 0.8, z, 0, cos * 0.1, 0.16, sin * 0.1, 1.0D);
            }
            if (i % 5 == 0) {
                wave.world.sendParticles(ParticleTypes.CLOUD, x - cos * 0.5, wave.center.y + 0.1, z - sin * 0.5,
                        0, cos * 0.08, 0.01, sin * 0.08, 1.0D);
            }
        }
    }
}
