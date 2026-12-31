package com.example.adamantium.dragon;

import java.util.Locale;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Visual growth demo used only when the game is started with {@code -Dadamantium.demo=true}.
 * Normal games never run any of this: {@link #ENABLED} is false unless that JVM property is set.
 *
 * On entering a world it spawns one tamed, motionless dark dragon in front of the player and ages it
 * 700 times faster than normal: one in-game day takes ~1.7 seconds, one 25-day stage ~43 seconds and
 * the full 125-day growth ~3.5 minutes. An action bar line shows the current day, stage and size.
 */
public final class DragonGrowthDemo {
    public static final String PROPERTY = "adamantium.demo";
    public static final boolean ENABLED = Boolean.getBoolean(PROPERTY);
    /** Age ticks added every world tick on top of the regular one tick per tick. */
    private static final int AGE_TICKS_PER_TICK = 700;
    private static final int NOTIFY_INTERVAL = 5;
    private static final String[] STAGE_NAMES = {"детёныш", "юный", "подросток", "взрослый", "старейшина"};

    private static InfectedDragonEntity dragon;
    private static ServerPlayerEntity owner;
    private static ServerWorld demoWorld;
    private static int notifyTimer;
    private static boolean finished;

    private DragonGrowthDemo() {
    }

    @SubscribeEvent
    public static void onWorldTick(TickEvent.WorldTickEvent event) {
        if (!ENABLED || event.phase != TickEvent.Phase.END || !(event.world instanceof ServerWorld)) {
            return;
        }
        ServerWorld world = (ServerWorld) event.world;
        if (dragon == null) {
            if (!world.players().isEmpty()) {
                spawn(world, world.players().get(0));
            }
            return;
        }
        if (world != demoWorld || !dragon.isAlive()) {
            return;
        }
        // The entity itself still adds its normal single tick of age per tick; add the demo boost here.
        dragon.setAgeInTicks(dragon.getAgeInTicks() + AGE_TICKS_PER_TICK);
        notifyTimer++;
        if (notifyTimer >= NOTIFY_INTERVAL) {
            notifyTimer = 0;
            if (!finished && dragon.getAgeInDays() >= InfectedDragonEntity.FULL_GROWTH_DAYS) {
                finished = true;
            }
            showStatus();
        }
    }

    private static void spawn(ServerWorld world, ServerPlayerEntity player) {
        InfectedDragonEntity created = InfectedDragonRegistry.DRAGON.get().create(world);
        if (created == null) {
            return;
        }
        Vector3d look = player.getLookAngle();
        double x = player.getX() + look.x * 2.6D;
        double z = player.getZ() + look.z * 2.6D;
        double y = player.getY();
        int baseX = (int) Math.floor(x);
        int baseY = (int) Math.floor(player.getY());
        int baseZ = (int) Math.floor(z);
        for (int i = 0; i < 8; i++) {
            BlockPos pos = new BlockPos(baseX, baseY + i, baseZ);
            if (world.getBlockState(pos).isAir() && world.getBlockState(pos.above()).isAir()) {
                y = pos.getY();
                break;
            }
        }
        created.moveTo(x, y, z, player.yRot + 180.0F, 0.0F);
        created.tame(player);
        created.setNoAi(true);
        created.setPersistenceRequired();
        created.setInvulnerable(true);
        created.setAgingDisabled(false);
        created.setAgeInTicks(0);
        world.addFreshEntity(created);
        dragon = created;
        owner = player;
        demoWorld = world;
        notifyTimer = 0;
        finished = false;
        showStatus();
    }

    private static void showStatus() {
        if (owner == null || dragon == null || owner.connection == null) {
            return;
        }
        int days = dragon.getAgeInDays();
        int stage = dragon.getStage();
        String line = String.format(Locale.ROOT,
                "Дракон: день %d из %d · стадия %d (%s) · размер %.2f%s",
                days, InfectedDragonEntity.FULL_GROWTH_DAYS, stage + 1, STAGE_NAMES[Math.min(stage, STAGE_NAMES.length - 1)],
                dragon.getAgeScale(), finished ? " · рост завершён" : "");
        owner.displayClientMessage(new StringTextComponent(line), true);
    }
}
