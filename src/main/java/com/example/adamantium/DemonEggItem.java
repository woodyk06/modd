package com.example.adamantium;

import net.minecraft.entity.SpawnReason;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUseContext;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;

public class DemonEggItem extends Item {
    public DemonEggItem(Properties properties) {
        super(properties);
    }

    @Override
    public ActionResultType useOn(ItemUseContext context) {
        if (context.getLevel() instanceof ServerWorld) {
            BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
            if (Demon.TYPE.get().spawn((ServerWorld) context.getLevel(), context.getItemInHand(),
                    context.getPlayer(), pos, SpawnReason.SPAWN_EGG, true, false) != null) {
                context.getItemInHand().shrink(1);
            }
        }
        return ActionResultType.sidedSuccess(context.getLevel().isClientSide);
    }
}
