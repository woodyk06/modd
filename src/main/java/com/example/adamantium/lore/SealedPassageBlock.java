package com.example.adamantium.lore;

import com.example.adamantium.AdamantiumMod;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.advancements.Advancement;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.ToolType;

/**
 * The sealed south gate of the arena. A player holding the Key of Three Parts
 * opens the whole gate: every connected seal block turns into air.
 */
public class SealedPassageBlock extends Block {
    /** Safety cap so a player-placed seal never opens more than the 3x4x2 gate volume. */
    private static final int MAX_BLOCKS = 64;
    private static final ResourceLocation ADVANCEMENT =
            new ResourceLocation(AdamantiumMod.MOD_ID, "lore/open_passage");

    public SealedPassageBlock() {
        super(Properties.of(Material.STONE).strength(50.0F, 1200.0F).sound(SoundType.STONE)
                .harvestTool(ToolType.PICKAXE).harvestLevel(2));
    }

    @Override
    public ActionResultType use(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand,
                                BlockRayTraceResult hit) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.getItem() != Lore.KEY.get()) return ActionResultType.PASS;
        if (world.isClientSide) return ActionResultType.SUCCESS;
        Set<BlockPos> opened = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(pos);
        while (!queue.isEmpty() && opened.size() < MAX_BLOCKS) {
            BlockPos current = queue.poll();
            if (opened.contains(current)) continue;
            if (world.getBlockState(current).getBlock() != this) continue;
            opened.add(current);
            for (Direction direction : Direction.values()) {
                BlockPos next = current.relative(direction);
                if (!opened.contains(next) && world.getBlockState(next).getBlock() == this) {
                    queue.add(next);
                }
            }
        }
        double sx = 0.0D;
        double sy = 0.0D;
        double sz = 0.0D;
        for (BlockPos p : opened) {
            world.setBlock(p, net.minecraft.block.Blocks.CAVE_AIR.defaultBlockState(), 3);
            sx += p.getX() + 0.5D;
            sy += p.getY() + 0.5D;
            sz += p.getZ() + 0.5D;
        }
        sx /= opened.size();
        sy /= opened.size();
        sz /= opened.size();
        world.playSound(null, sx, sy, sz, SoundEvents.BEACON_DEACTIVATE, SoundCategory.BLOCKS, 1.4F, 0.6F);
        world.playSound(null, sx, sy, sz, SoundEvents.END_PORTAL_FRAME_FILL, SoundCategory.BLOCKS, 0.9F, 1.2F);
        if (world instanceof ServerWorld) {
            ((ServerWorld) world).sendParticles(ParticleTypes.REVERSE_PORTAL, sx, sy, sz, 60, 1.2D, 1.8D, 1.2D, 0.08D);
            ((ServerWorld) world).sendParticles(ParticleTypes.SMOKE, sx, sy, sz, 30, 1.2D, 1.8D, 1.2D, 0.02D);
        }
        if (!player.abilities.instabuild) stack.shrink(1);
        player.displayClientMessage(new TranslationTextComponent("lore.adamantium.passage_open"), true);
        award(player);
        return ActionResultType.CONSUME;
    }

    private static void award(PlayerEntity player) {
        if (!(player instanceof net.minecraft.entity.player.ServerPlayerEntity)) return;
        net.minecraft.entity.player.ServerPlayerEntity sp = (net.minecraft.entity.player.ServerPlayerEntity) player;
        Advancement advancement = sp.getLevel().getServer().getAdvancements().getAdvancement(ADVANCEMENT);
        if (advancement == null) return;
        if (!sp.getAdvancements().getOrStartProgress(advancement).isDone()) {
            sp.getAdvancements().award(advancement, "opened");
        }
    }
}
