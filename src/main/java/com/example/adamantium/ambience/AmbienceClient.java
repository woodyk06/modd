package com.example.adamantium.ambience;

import com.example.adamantium.AdamantiumMod;
import com.example.adamantium.creature.SpiderEaterEntity;
import com.example.adamantium.demonlord.DarkBatEntity;
import com.example.adamantium.demonlord.DemonLordEntity;
import com.example.adamantium.golem.GolemEntity;
import com.example.adamantium.golem.GolemRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.TickableSound;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.Heightmap;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Picks a looping sound bed for the place the player is standing in: the surface ruins, the
 * buried vault or the arena. A living Demon Lord within earshot replaces everything with his
 * fight theme. The surroundings are re-checked once a second, so the bed follows the player.
 */
@Mod.EventBusSubscriber(modid = AdamantiumMod.MOD_ID, value = Dist.CLIENT)
public final class AmbienceClient {
    private static final int NONE = 0;
    private static final int RUINS = 1;
    private static final int DUNGEON = 2;
    private static final int ARENA = 3;
    private static final int FIGHT = 4;

    private static final int SCAN_RADIUS = 11;
    private static final int SCAN_BELOW = 7;
    private static final int SCAN_ABOVE = 9;
    private static final int SCAN_PERIOD = 20;
    private static final double FIGHT_RANGE = 44.0D;
    private static final double CREATURE_RANGE = 22.0D;

    private static LoopSound loop;
    private static int zone = NONE;
    private static int sinceScan;

    private AmbienceClient() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) {
            if (loop != null) silence(minecraft);
            zone = NONE;
            sinceScan = 0;
            return;
        }
        if (sinceScan > 0) {
            sinceScan--;
            return;
        }
        sinceScan = SCAN_PERIOD;
        int next = detect(minecraft);
        if (next != zone) {
            zone = next;
            play(minecraft, next);
        }
    }

    private static int detect(Minecraft minecraft) {
        ClientPlayerEntity player = minecraft.player;
        ClientWorld world = minecraft.level;
        BlockPos feet = player.blockPosition();

        AxisAlignedBB far = player.getBoundingBox().inflate(FIGHT_RANGE);
        for (DemonLordEntity lord : world.getEntitiesOfClass(DemonLordEntity.class, far)) {
            if (lord.isAlive() && Math.abs(lord.getY() - feet.getY()) < 30.0D) return FIGHT;
        }

        boolean arena = false;
        boolean open = false;
        boolean buried = false;
        for (int dx = -SCAN_RADIUS; dx <= SCAN_RADIUS; dx++) {
            for (int dz = -SCAN_RADIUS; dz <= SCAN_RADIUS; dz++) {
                if (dx * dx + dz * dz > SCAN_RADIUS * SCAN_RADIUS) continue;
                for (int dy = -SCAN_BELOW; dy <= SCAN_ABOVE; dy++) {
                    BlockPos pos = feet.offset(dx, dy, dz);
                    if (!world.hasChunkAt(pos)) continue;
                    Block block = world.getBlockState(pos).getBlock();
                    if (block == Blocks.POLISHED_BLACKSTONE_BRICKS) {
                        arena = true;
                    } else if (isGolemBlock(block)) {
                        if (world.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ()) <= pos.getY()) {
                            open = true;
                        } else {
                            buried = true;
                        }
                    }
                }
            }
        }

        AxisAlignedBB near = player.getBoundingBox().inflate(CREATURE_RANGE);
        if (arena || !world.getEntitiesOfClass(DarkBatEntity.class, near).isEmpty()) return ARENA;
        if (!world.getEntitiesOfClass(GolemEntity.class, near).isEmpty()) return DUNGEON;
        if (!world.getEntitiesOfClass(SpiderEaterEntity.class, near).isEmpty()) return RUINS;
        if (open && !buried) return RUINS;
        if (buried && !open) return DUNGEON;
        if (open) return RUINS;
        return NONE;
    }

    /** The masonry shared by the ruins and the vault; only those two structures use it. */
    private static boolean isGolemBlock(Block block) {
        return block == GolemRegistry.BRICKS.get() || block == GolemRegistry.TILES.get()
                || block == GolemRegistry.CRACKED.get() || block == GolemRegistry.PILLAR.get()
                || block == GolemRegistry.CHISELED.get() || block == GolemRegistry.CRYSTAL.get()
                || block == GolemRegistry.LAMP.get();
    }

    private static void play(Minecraft minecraft, int zone) {
        silence(minecraft);
        if (zone == NONE) return;
        SoundEvent event;
        SoundCategory category = SoundCategory.AMBIENT;
        float volume;
        switch (zone) {
            case RUINS:
                event = AmbienceSounds.RUINS.get();
                volume = 0.5F;
                break;
            case DUNGEON:
                event = AmbienceSounds.DUNGEON.get();
                volume = 0.55F;
                break;
            case ARENA:
                event = AmbienceSounds.ARENA.get();
                volume = 0.6F;
                break;
            case FIGHT:
                event = AmbienceSounds.FIGHT.get();
                category = SoundCategory.MUSIC;
                volume = 0.62F;
                break;
            default:
                return;
        }
        loop = new LoopSound(event, category, volume);
        minecraft.getSoundManager().play(loop);
    }

    private static void silence(Minecraft minecraft) {
        if (loop == null) return;
        loop.halt();
        minecraft.getSoundManager().stop(loop);
        loop = null;
    }

    /** Endless, non-positional bed; the engine keeps calling tick() until it is stopped. */
    private static final class LoopSound extends TickableSound {
        LoopSound(SoundEvent event, SoundCategory category, float volume) {
            super(event, category);
            this.volume = volume;
            this.pitch = 1.0F;
            this.looping = true;
            this.relative = true;
            this.attenuation = AttenuationType.NONE;
        }

        @Override
        public void tick() {
        }

        /** stop() is protected, so the outer class asks through this small door. */
        void halt() {
            stop();
        }
    }
}
