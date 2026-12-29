package com.example.adamantium.path;

import com.example.adamantium.AdamantiumMod;
import com.example.adamantium.lore.LoreClient;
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

    public static class UseStorm {
        static void encode(UseStorm message, PacketBuffer buffer) { }

        static UseStorm decode(PacketBuffer buffer) {
            return new UseStorm();
        }

        static void handle(UseStorm message, Supplier<NetworkEvent.Context> context) {
            context.get().enqueueWork(() -> {
                ServerPlayerEntity player = context.get().getSender();
                if (player != null) SwordStorm.cast(player);
            });
            context.get().setPacketHandled(true);
        }
    }

    public static void useStorm() {
        CHANNEL.sendToServer(new UseStorm());
    }

    /** Server to clients: this player starts the storm animation. */
    public static class Animate {
        private final int entity;

        public Animate(int entity) {
            this.entity = entity;
        }

        static void encode(Animate message, PacketBuffer buffer) {
            buffer.writeVarInt(message.entity);
        }

        static Animate decode(PacketBuffer buffer) {
            return new Animate(buffer.readVarInt());
        }

        static void handle(Animate message, Supplier<NetworkEvent.Context> context) {
            context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> StormAnimation.start(message.entity)));
            context.get().setPacketHandled(true);
        }
    }

    public static void playStorm(ServerPlayerEntity player) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), new Animate(player.getId()));
    }

    public static class BowSync {
        private final int kills;
        private final boolean unlocked;

        public BowSync(int kills, boolean unlocked) {
            this.kills = kills;
            this.unlocked = unlocked;
        }

        static void encode(BowSync message, PacketBuffer buffer) {
            buffer.writeVarInt(message.kills);
            buffer.writeBoolean(message.unlocked);
        }

        static BowSync decode(PacketBuffer buffer) {
            int kills = buffer.readVarInt();
            return new BowSync(kills, buffer.readBoolean());
        }

        static void handle(BowSync message, Supplier<NetworkEvent.Context> context) {
            context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ClientPath.acceptBow(message.kills, message.unlocked)));
            context.get().setPacketHandled(true);
        }
    }

    public static void sendBow(ServerPlayerEntity player, int kills, boolean unlocked) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new BowSync(kills, unlocked));
    }

    public static class FireSync {
        private final int kills;
        private final boolean unlocked;

        public FireSync(int kills, boolean unlocked) {
            this.kills = kills;
            this.unlocked = unlocked;
        }

        static void encode(FireSync message, PacketBuffer buffer) {
            buffer.writeVarInt(message.kills);
            buffer.writeBoolean(message.unlocked);
        }

        static FireSync decode(PacketBuffer buffer) {
            return new FireSync(buffer.readVarInt(), buffer.readBoolean());
        }

        static void handle(FireSync message, Supplier<NetworkEvent.Context> context) {
            context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ClientPath.acceptFire(message.kills, message.unlocked)));
            context.get().setPacketHandled(true);
        }
    }

    public static void sendFire(ServerPlayerEntity player, int kills, boolean unlocked) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new FireSync(kills, unlocked));
    }

    public static class LoreSync {
        private final int mask;
        private final int found;

        public LoreSync(int mask, int found) {
            this.mask = mask;
            this.found = found;
        }

        static void encode(LoreSync message, PacketBuffer buffer) {
            buffer.writeVarInt(message.mask);
            buffer.writeVarInt(message.found);
        }

        static LoreSync decode(PacketBuffer buffer) {
            int mask = buffer.readVarInt();
            return new LoreSync(mask, buffer.readVarInt());
        }

        static void handle(LoreSync message, Supplier<NetworkEvent.Context> context) {
            context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> LoreClient.accept(message.mask, message.found)));
            context.get().setPacketHandled(true);
        }
    }

    public static void sendLore(ServerPlayerEntity player, int mask, int found) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new LoreSync(mask, found));
    }

    /** Server to one client: the record that was just opened calls up the echo of its narrator. */
    public static class Echo {
        private final int faction;
        private final int found;

        public Echo(int faction, int found) {
            this.faction = faction;
            this.found = found;
        }

        static void encode(Echo message, PacketBuffer buffer) {
            buffer.writeVarInt(message.faction);
            buffer.writeVarInt(message.found);
        }

        static Echo decode(PacketBuffer buffer) {
            int faction = buffer.readVarInt();
            return new Echo(faction, buffer.readVarInt());
        }

        static void handle(Echo message, Supplier<NetworkEvent.Context> context) {
            context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> LoreClient.acceptEcho(message.faction, message.found)));
            context.get().setPacketHandled(true);
        }
    }

    public static void sendEcho(ServerPlayerEntity player, int faction, int found) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Echo(faction, found));
    }

    public static void register() {
        CHANNEL.registerMessage(5, Echo.class, Echo::encode, Echo::decode, Echo::handle);
        CHANNEL.registerMessage(6, FireSync.class, FireSync::encode, FireSync::decode, FireSync::handle);
        CHANNEL.registerMessage(4, LoreSync.class, LoreSync::encode, LoreSync::decode, LoreSync::handle);
        CHANNEL.registerMessage(3, BowSync.class, BowSync::encode, BowSync::decode, BowSync::handle);
        CHANNEL.registerMessage(2, Animate.class, Animate::encode, Animate::decode, Animate::handle);
        CHANNEL.registerMessage(1, UseStorm.class, UseStorm::encode, UseStorm::decode, UseStorm::handle);
        CHANNEL.registerMessage(0, Sync.class, Sync::encode, Sync::decode, Sync::handle);
    }

    public static void send(ServerPlayerEntity player, int kills, int unlocked) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Sync(kills, unlocked));
    }
}
