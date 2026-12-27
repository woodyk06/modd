package com.example.adamantium.demonlord;

import com.example.adamantium.lore.SealedCityData;
import com.example.adamantium.lore.SealedPassageBuilder;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import java.util.List;
import java.util.Random;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.server.ServerWorld;

/**
 * /adamantium arena list        - every Demon Lord arena known in this world
 * /adamantium arena tp [index]  - teleport to the nearest (or numbered) arena, inside it
 * /adamantium arena tp out      - teleport to a viewing spot outside the south gate
 * /adamantium arena build       - build a fresh arena 24 blocks east of the player
 *
 * /adamantium sealed build      - build a sealed passage and Old City in front of the player
 * /adamantium sealed tp         - teleport into the Seal Warden's hall of the nearest built one
 *
 * /adamantium oldcity build     - build a sealed passage and Old City in front of the player
 * /adamantium oldcity tp        - teleport onto the Old City plaza of the nearest built one
 */
public final class DemonArenaCommand {
    private DemonArenaCommand() {
    }

    public static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(Commands.literal("adamantium").then(Commands.literal("arena")
                .then(Commands.literal("list").executes(DemonArenaCommand::list))
                .then(Commands.literal("tp")
                        .executes(ctx -> tp(ctx, -1, false))
                        .then(Commands.literal("out").executes(ctx -> tp(ctx, -1, true)))
                        .then(Commands.argument("index", IntegerArgumentType.integer(1))
                                .executes(ctx -> tp(ctx, IntegerArgumentType.getInteger(ctx, "index") - 1, false))))
                .then(Commands.literal("build").executes(DemonArenaCommand::build)))
                .then(Commands.literal("sealed")
                        .then(Commands.literal("build").executes(DemonArenaCommand::sealedBuild))
                        .then(Commands.literal("tp").executes(DemonArenaCommand::sealedTp)))
                .then(Commands.literal("oldcity")
                        .then(Commands.literal("build").executes(DemonArenaCommand::oldCityBuild))
                        .then(Commands.literal("tp").executes(DemonArenaCommand::oldCityTp))));
    }

    private static int list(CommandContext<CommandSource> ctx) {
        CommandSource source = ctx.getSource();
        ServerWorld world = source.getLevel();
        List<BlockPos> arenas = DemonArenaData.get(world).getArenas();
        if (arenas.isEmpty()) {
            source.sendSuccess(new TranslationTextComponent("command.adamantium.arena.none"), false);
            return 0;
        }
        source.sendSuccess(new TranslationTextComponent("command.adamantium.arena.list_header", arenas.size()), false);
        BlockPos from = new BlockPos(source.getPosition());
        for (int i = 0; i < arenas.size(); i++) {
            BlockPos pos = arenas.get(i);
            int dist = (int) Math.sqrt(pos.distSqr(from));
            source.sendSuccess(new TranslationTextComponent("command.adamantium.arena.entry",
                    i + 1, pos.getX(), pos.getY(), pos.getZ(), dist), false);
        }
        return arenas.size();
    }

    private static int tp(CommandContext<CommandSource> ctx, int index, boolean outside) {
        CommandSource source = ctx.getSource();
        if (!(source.getEntity() instanceof ServerPlayerEntity)) {
            source.sendFailure(new TranslationTextComponent("command.adamantium.arena.player_only"));
            return 0;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) source.getEntity();
        ServerWorld world = player.getLevel();
        DemonArenaData data = DemonArenaData.get(world);
        List<BlockPos> arenas = data.getArenas();
        if (arenas.isEmpty()) {
            source.sendFailure(new TranslationTextComponent("command.adamantium.arena.none"));
            return 0;
        }
        BlockPos target;
        if (index >= 0) {
            // an explicit index from /adamantium arena list picks that exact arena
            if (index >= arenas.size()) {
                source.sendFailure(new TranslationTextComponent("command.adamantium.arena.tp_missing", index + 1));
                return 0;
            }
            target = arenas.get(index);
        } else {
            target = data.nearest(player.blockPosition());
        }
        if (target == null) {
            source.sendFailure(new TranslationTextComponent("command.adamantium.arena.none"));
            return 0;
        }
        if (outside) {
            // south of the arena, well above the dome, looking north at the gate and roof
            player.teleportTo(world, target.getX() + 0.5D, target.getY() + 22.0D, target.getZ() + 22.5D, 0.0F, 38.0F);
        } else {
            // centre of the floor, facing the throne and the lord
            player.teleportTo(world, target.getX() + 0.5D, target.getY() + 1.0D, target.getZ() + 0.5D, 0.0F, 0.0F);
        }
        source.sendSuccess(new TranslationTextComponent("command.adamantium.arena.tp_done",
                target.getX(), target.getY(), target.getZ()), true);
        return 1;
    }

    private static int build(CommandContext<CommandSource> ctx) {
        CommandSource source = ctx.getSource();
        if (!(source.getEntity() instanceof ServerPlayerEntity)) {
            source.sendFailure(new TranslationTextComponent("command.adamantium.arena.player_only"));
            return 0;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) source.getEntity();
        ServerWorld world = player.getLevel();
        int x = player.blockPosition().getX() + 24;
        int z = player.blockPosition().getZ();
        int surface = world.getHeight(Heightmap.Type.WORLD_SURFACE, x, z);
        BlockPos origin = new BlockPos(x, surface, z);
        if (!DemonLordRegistry.ARENA.get().build(world, origin, new Random())) {
            source.sendFailure(new TranslationTextComponent("command.adamantium.arena.build_failed"));
            return 0;
        }
        source.sendSuccess(new TranslationTextComponent("command.adamantium.arena.built", x, surface, z), true);
        return 1;
    }

    /**
     * The sealed passage and Old City of its own: the key-locked facade gate stands three blocks
     * south of the player, with the corridor, the Seal Warden's hall, the second key-locked gate
     * and the Forgotten Sentinel's plaza running on to the south behind it.
     */
    private static int sealedBuild(CommandContext<CommandSource> ctx) {
        CommandSource source = ctx.getSource();
        if (!(source.getEntity() instanceof ServerPlayerEntity)) {
            source.sendFailure(new TranslationTextComponent("command.adamantium.arena.player_only"));
            return 0;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) source.getEntity();
        ServerWorld world = player.getLevel();
        BlockPos feet = player.blockPosition();
        BlockPos origin = new BlockPos(feet.getX(), feet.getY() - 1, feet.getZ() - 8);
        SealedPassageBuilder.buildStandalone(world, origin, new Random());
        SealedCityData.get(world).add(origin);
        source.sendSuccess(new TranslationTextComponent("command.adamantium.sealed.built",
                origin.getX(), origin.getY() + 1, origin.getZ() + 11), true);
        return 1;
    }

    private static int sealedTp(CommandContext<CommandSource> ctx) {
        CommandSource source = ctx.getSource();
        if (!(source.getEntity() instanceof ServerPlayerEntity)) {
            source.sendFailure(new TranslationTextComponent("command.adamantium.arena.player_only"));
            return 0;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) source.getEntity();
        ServerWorld world = player.getLevel();
        BlockPos target = SealedCityData.get(world).nearest(player.blockPosition());
        if (target == null) {
            source.sendFailure(new TranslationTextComponent("command.adamantium.sealed.no_city"));
            return 0;
        }
        // lower hall of the passage: on its floor, facing the Warden at dz 28
        player.teleportTo(world, target.getX() + 0.5D, target.getY() - 6.0D, target.getZ() + 24.5D, 0.0F, 0.0F);
        source.sendSuccess(new TranslationTextComponent("command.adamantium.sealed.tp_done",
                target.getX(), target.getY(), target.getZ()), true);
        return 1;
    }

    /**
     * A standalone sealed passage with the Old City behind it: the key-locked facade gate stands
     * six blocks south of the player; behind it the passage descends to the Warden's hall, the
     * second gate and the Sentinel's plaza.
     */
    private static int oldCityBuild(CommandContext<CommandSource> ctx) {
        CommandSource source = ctx.getSource();
        if (!(source.getEntity() instanceof ServerPlayerEntity)) {
            source.sendFailure(new TranslationTextComponent("command.adamantium.arena.player_only"));
            return 0;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) source.getEntity();
        ServerWorld world = player.getLevel();
        BlockPos feet = player.blockPosition();
        // the facade gate (dz 11) lands at feet.z + 6; the corridor floor replaces the ground block
        BlockPos origin = new BlockPos(feet.getX(), feet.getY() - 1, feet.getZ() - 5);
        SealedPassageBuilder.buildStandalone(world, origin, new Random());
        SealedCityData.get(world).add(origin);
        source.sendSuccess(new TranslationTextComponent("command.adamantium.oldcity.built",
                origin.getX(), origin.getY() + 1, origin.getZ() + 11), true);
        return 1;
    }

    private static int oldCityTp(CommandContext<CommandSource> ctx) {
        CommandSource source = ctx.getSource();
        if (!(source.getEntity() instanceof ServerPlayerEntity)) {
            source.sendFailure(new TranslationTextComponent("command.adamantium.arena.player_only"));
            return 0;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) source.getEntity();
        ServerWorld world = player.getLevel();
        BlockPos target = SealedCityData.get(world).nearest(player.blockPosition());
        if (target == null) {
            source.sendFailure(new TranslationTextComponent("command.adamantium.oldcity.no_city"));
            return 0;
        }
        // Old City plaza: on the floor at dz 48, facing the Forgotten Sentinel at dz 52
        player.teleportTo(world, target.getX() + 0.5D, target.getY() - 6.0D, target.getZ() + 48.5D, 0.0F, 0.0F);
        source.sendSuccess(new TranslationTextComponent("command.adamantium.oldcity.tp_done",
                target.getX(), target.getY(), target.getZ()), true);
        return 1;
    }
}
