package com.example.adamantium.dark;

import java.util.List;

import com.example.adamantium.infection.InfectedMob;
import com.example.adamantium.path.DarkBowItem;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Dark adamantium bonuses: sword and bow damage against infected mobs and full-set infected resistance. */
public class DarkEvents {
    private static final float SWORD_INFECTED_BONUS = 0.25F;
    private static final float ARMOR_INFECTED_RESIST = 0.50F;

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        LivingEntity victim = event.getEntityLiving();
        DamageSource source = event.getSource();

        // Full dark set: take 50% less damage from infected mobs, including their projectiles.
        if (isFullDarkSet(victim) && isInfectedSource(source)) {
            event.setAmount(event.getAmount() * (1.0F - ARMOR_INFECTED_RESIST));
        }

        // Dark sword in the main hand: +25% melee damage to every infected mob.
        Entity attacker = source.getEntity();
        if (attacker instanceof PlayerEntity
                && source.getDirectEntity() == attacker
                && victim instanceof InfectedMob
                && ((PlayerEntity) attacker).getMainHandItem().getItem() == DarkRegistry.SWORD.get()) {
            event.setAmount(event.getAmount() * (1.0F + SWORD_INFECTED_BONUS));
        }

        // Arrows of the dark bow: +25% damage to every infected mob.
        if (victim instanceof InfectedMob
                && source.getDirectEntity() instanceof AbstractArrowEntity
                && source.getDirectEntity().getPersistentData().getBoolean(DarkBowItem.ARROW_TAG)) {
            event.setAmount(event.getAmount() * (1.0F + SWORD_INFECTED_BONUS));
        }
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        Item item = event.getItemStack().getItem();
        List<ITextComponent> tooltip = event.getToolTip();
        if (item == DarkRegistry.SWORD.get() || item == DarkRegistry.BOW.get()) {
            tooltip.add(new TranslationTextComponent("tooltip.adamantium.dark_sword")
                    .withStyle(TextFormatting.LIGHT_PURPLE));
        } else if (isDarkArmor(item)) {
            tooltip.add(new TranslationTextComponent("tooltip.adamantium.dark_armor")
                    .withStyle(TextFormatting.LIGHT_PURPLE));
        }
    }

    private static boolean isInfectedSource(DamageSource source) {
        return source.getEntity() instanceof InfectedMob || source.getDirectEntity() instanceof InfectedMob;
    }

    private static boolean isDarkArmor(Item item) {
        return item instanceof ArmorItem && ((ArmorItem) item).getMaterial() instanceof DarkArmorMaterial;
    }

    private static boolean isFullDarkSet(LivingEntity entity) {
        int pieces = 0;
        for (ItemStack stack : entity.getArmorSlots()) {
            if (isDarkArmor(stack.getItem())) {
                pieces++;
            }
        }
        return pieces == 4;
    }
}
