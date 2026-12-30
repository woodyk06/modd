package com.example.adamantium.artifact;

import com.example.adamantium.creature.CreatureRegistry;
import com.example.adamantium.demonlord.DemonLordRegistry;
import com.example.adamantium.golem.GolemRegistry;
import com.example.adamantium.path.PathNetwork;
import java.util.UUID;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.SSetSlotPacket;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

/** Server-side artifact slots: moving items and applying the bonuses. */
public final class ArtifactEvents {
    private static final UUID CHAMPION_SPEED = UUID.fromString("8f2f3c1a-6a52-4a5e-9d3c-0a5f9b7e1c04");

    private ArtifactEvents() { }

    public static void register() {
        MinecraftForge.EVENT_BUS.addListener(ArtifactEvents::playerTick);
        MinecraftForge.EVENT_BUS.addListener(ArtifactEvents::loggedIn);
        MinecraftForge.EVENT_BUS.addListener(ArtifactEvents::respawn);
        MinecraftForge.EVENT_BUS.addListener(ArtifactEvents::changedDimension);
    }

    private static void loggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity player = (ServerPlayerEntity) event.getPlayer();
        PathNetwork.sendArtifacts(player, ArtifactData.read(player));
        refresh(player, true);
    }

    private static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity player = (ServerPlayerEntity) event.getPlayer();
        PathNetwork.sendArtifacts(player, ArtifactData.read(player));
        refresh(player, true);
    }

    private static void changedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity player = (ServerPlayerEntity) event.getPlayer();
        PathNetwork.sendArtifacts(player, ArtifactData.read(player));
        refresh(player, true);
    }

    private static void playerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.player instanceof ServerPlayerEntity)) return;
        if (event.player.tickCount % 10 != 0) return;
        refresh((ServerPlayerEntity) event.player, false);
    }

    /** Number of extra half-hearts (2 per heart) granted by the artifacts in the slots. */
    private static int bonusHalfHearts(ItemStack[] stacks) {
        boolean crown = ArtifactData.contains(stacks, DemonLordRegistry.CROWN.get());
        boolean core = ArtifactData.contains(stacks, GolemRegistry.ANCIENT_CORE.get());
        boolean heart = ArtifactData.contains(stacks, DemonLordRegistry.HEART.get());
        return (crown ? 4 : 0) + (core ? 2 : 0) + (heart ? 2 : 0);
    }

    /**
     * Applies extra hearts as absorption (rendered purple/blue on the HUD) and the champion's
     * attack speed. With {@code fill} the hearts are refilled to full right away.
     */
    public static void refresh(ServerPlayerEntity player, boolean fill) {
        ItemStack[] stacks = ArtifactData.read(player);
        int bonus = bonusHalfHearts(stacks);
        int old = player.getPersistentData().getInt("AdamantiumAbsorptionBonus");
        float absorption = player.getAbsorptionAmount();
        if (fill) {
            if (absorption < bonus) absorption = bonus;
        } else if (bonus > old) {
            absorption += bonus - old;
        } else if (bonus < old) {
            absorption = Math.max(0.0F, absorption - (old - bonus));
        }
        if (bonus > 0 && absorption < bonus && player.tickCount % 40 == 0) {
            absorption = Math.min(bonus, absorption + 1.0F);
        }
        player.getPersistentData().putInt("AdamantiumAbsorptionBonus", bonus);
        if (absorption != player.getAbsorptionAmount()) player.setAbsorptionAmount(absorption);
        boolean champion = ArtifactData.contains(stacks, CreatureRegistry.CHAMPION_SWORD.get());
        ModifiableAttributeInstance speed = player.getAttribute(Attributes.ATTACK_SPEED);
        if (speed != null) {
            AttributeModifier existing = speed.getModifier(CHAMPION_SPEED);
            if (existing != null) speed.removeModifier(existing);
            if (champion) {
                speed.addPermanentModifier(new AttributeModifier(CHAMPION_SPEED,
                        "artifact.adamantium.speed.champion", 0.10D,
                        AttributeModifier.Operation.MULTIPLY_TOTAL));
            }
        }
    }

    /** Handles a click on artifact slot {@code slot}; -1 just asks for a fresh sync. */
    public static void click(ServerPlayerEntity player, int slot, ItemStack clientCarried) {
        ItemStack[] stacks = ArtifactData.read(player);
        if (slot < 0 || slot >= ArtifactData.SLOTS) {
            PathNetwork.sendArtifacts(player, stacks);
            refresh(player, false);
            return;
        }
        // In creative the cursor item may exist only on the client, so the client reports it.
        ItemStack carried = player.isCreative() ? clientCarried : player.inventory.getCarried();
        ItemStack stored = stacks[slot];
        if (carried.isEmpty()) {
            if (stored.isEmpty()) return;
            carried = stored;
            stacks[slot] = ItemStack.EMPTY;
        } else if (ArtifactData.isArtifact(carried)) {
            if (stored.isEmpty()) {
                stacks[slot] = carried.copy();
                carried = ItemStack.EMPTY;
            } else if (stored.getItem() != carried.getItem()) {
                stacks[slot] = carried.copy();
                carried = stored.copy();
            } else {
                return;
            }
        } else {
            return;
        }
        ArtifactData.write(player, stacks);
        player.inventory.setCarried(carried);
        player.connection.send(new SSetSlotPacket(-1, -1, carried));
        PathNetwork.sendArtifacts(player, stacks);
        refresh(player, false);
    }
}
