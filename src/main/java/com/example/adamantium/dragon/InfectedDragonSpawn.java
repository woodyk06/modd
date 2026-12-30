package com.example.adamantium.dragon;

import com.example.adamantium.InfectedDimension;
import com.example.adamantium.InfectedWastesChunkGenerator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Places exactly one small dark dragon in the top chamber of the Infected Wastes tower.
 * The check is cheap: once the dragon has been spawned, the flag in {@link InfectedDragonSpawnData}
 * short-circuits every later tick. The chunk containing the tower is loaded only when the player
 * approaches it, so the spawn happens on the first tick after that chunk becomes available.
 */
public final class InfectedDragonSpawn {
    private InfectedDragonSpawn() {
    }

    @SubscribeEvent
    public static void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.world instanceof ServerWorld)) {
            return;
        }
        ServerWorld world = (ServerWorld) event.world;
        if (world.dimension() != InfectedDimension.DIMENSION) {
            return;
        }
        InfectedDragonSpawnData data = InfectedDragonSpawnData.get(world);
        if (data.isSpawned()) {
            return;
        }
        if (!world.getChunkSource().hasChunk(0, 0)) {
            return;
        }
        int base = InfectedWastesChunkGenerator.height(world.getSeed(), 0, 0);
        int roomY = base + InfectedWastesChunkGenerator.ROOM_HEIGHT;
        BlockPos feet = new BlockPos(0, roomY + 1, 0);
        // Wait until the generated tower actually has its chamber at this height.
        if (!world.getBlockState(feet).isAir() || !world.getBlockState(feet.above()).isAir()) {
            return;
        }
        InfectedDragonEntity dragon = InfectedDragonRegistry.DRAGON.get().create(world);
        if (dragon == null) {
            return;
        }
        dragon.moveTo(0.5D, roomY + 1.0D, 0.5D, 0.0F, 0.0F);
        dragon.setPersistenceRequired();
        world.addFreshEntity(dragon);
        data.setSpawned(true);
    }
}
