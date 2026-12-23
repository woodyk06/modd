package com.example.adamantium.golem;

import java.util.function.Supplier;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUseContext;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;

public class GolemEggItem extends Item {
    private final Supplier<? extends EntityType<?>> type;

    public GolemEggItem(Supplier<? extends EntityType<?>> type, Properties properties) {
        super(properties);
        this.type = type;
    }

    @Override
    public ActionResultType useOn(ItemUseContext context) {
        if (context.getLevel() instanceof ServerWorld) {
            BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
            if (type.get().spawn((ServerWorld) context.getLevel(), context.getItemInHand(), context.getPlayer(),
                    pos, SpawnReason.SPAWN_EGG, true, false) != null) {
                context.getItemInHand().shrink(1);
            }
        }
        return ActionResultType.sidedSuccess(context.getLevel().isClientSide);
    }
}
