package com.example.adamantium.path;

import com.example.adamantium.AdamantiumMod;
import java.util.function.Supplier;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.simple.SimpleChannel;

/** Tells the client how many kills the player has. */
public class PathNetwork {
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(AdamantiumMod.MOD_ID, "path"), () -> "1", "1"::equals, "1"::equals);

    public static class Sync {
        private final int kills;
        private final int unlocked;

        public Sync(int kills, int unlocked) {
            this.kills = kills;
            this.unlocked = unlocked;
        }

        static void encode(Sync message, PacketBuffer buffer) {
            buffer.writeVarInt(message.kills);
            buffer.writeVarInt(message.unlocked);
        }

        static Sync decode(PacketBuffer buffer) {
            int kills = buffer.readVarInt();
            return new Sync(kills, buffer.readVarInt());
        }

        static void handle(Sync message, Supplier<NetworkEvent.Context> context) {
            context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ClientPath.accept(message.kills, message.unlocked)));
            context.get().setPacketHandled(true);
        }
    }

    public static void register() {
        CHANNEL.registerMessage(0, Sync.class, Sync::encode, Sync::decode, Sync::handle);
    }

    public static void send(ServerPlayerEntity player, int kills, int unlocked) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Sync(kills, unlocked));
    }
}
