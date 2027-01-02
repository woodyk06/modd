package com.example.adamantium.path;

import com.example.adamantium.AdamantiumMod;
import com.example.adamantium.artifact.ArtifactClient;
import com.example.adamantium.artifact.ArtifactData;
import com.example.adamantium.artifact.ArtifactEvents;
import com.example.adamantium.bestiary.BestiaryClient;
import com.example.adamantium.dragon.DragonHornClient;
import com.example.adamantium.dragon.DragonInventoryContainer;
import com.example.adamantium.dragon.DragonPedigree;
import com.example.adamantium.dragon.InfectedDragonEntity;
import com.example.adamantium.lore.LoreClient;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.INamedContainerProvider;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.network.NetworkHooks;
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
        private final int oldCityMask;
        private final int found;

        public LoreSync(int mask, int oldCityMask, int found) {
            this.mask = mask;
            this.oldCityMask = oldCityMask;
            this.found = found;
        }

        static void encode(LoreSync message, PacketBuffer buffer) {
            buffer.writeVarInt(message.mask);
            buffer.writeVarInt(message.oldCityMask);
            buffer.writeVarInt(message.found);
        }

        static LoreSync decode(PacketBuffer buffer) {
            int mask = buffer.readVarInt();
            int oldCityMask = buffer.readVarInt();
            return new LoreSync(mask, oldCityMask, buffer.readVarInt());
        }

        static void handle(LoreSync message, Supplier<NetworkEvent.Context> context) {
            context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> LoreClient.accept(message.mask, message.oldCityMask, message.found)));
            context.get().setPacketHandled(true);
        }
    }

    public static void sendLore(ServerPlayerEntity player, int mask, int oldCityMask, int found) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new LoreSync(mask, oldCityMask, found));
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

    /** Server to one client: contents of the six artifact slots. */
    public static class ArtifactSync {
        private final ItemStack[] stacks;
        private final ItemStack carried;

        public ArtifactSync(ItemStack[] stacks, ItemStack carried) {
            this.stacks = stacks;
            this.carried = carried;
        }

        static void encode(ArtifactSync message, PacketBuffer buffer) {
            for (int i = 0; i < ArtifactData.SLOTS; i++) {
                ItemStack stack = i < message.stacks.length ? message.stacks[i] : ItemStack.EMPTY;
                buffer.writeNbt(stack.save(new net.minecraft.nbt.CompoundNBT()));
            }
            buffer.writeNbt(message.carried.save(new net.minecraft.nbt.CompoundNBT()));
        }

        static ArtifactSync decode(PacketBuffer buffer) {
            ItemStack[] stacks = new ItemStack[ArtifactData.SLOTS];
            for (int i = 0; i < ArtifactData.SLOTS; i++) {
                net.minecraft.nbt.CompoundNBT tag = buffer.readNbt();
                stacks[i] = tag == null ? ItemStack.EMPTY : ItemStack.of(tag);
            }
            net.minecraft.nbt.CompoundNBT carriedTag = buffer.readNbt();
            ItemStack carried = carriedTag == null ? ItemStack.EMPTY : ItemStack.of(carriedTag);
            return new ArtifactSync(stacks, carried);
        }

        static void handle(ArtifactSync message, Supplier<NetworkEvent.Context> context) {
            context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ArtifactClient.accept(message.stacks, message.carried)));
            context.get().setPacketHandled(true);
        }
    }

    public static void sendArtifacts(ServerPlayerEntity player, ItemStack[] stacks) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new ArtifactSync(stacks, player.inventory.getCarried()));
    }

    /** Client to server: click on an artifact slot (slot -1 only requests a sync). */
    public static class ArtifactClick {
        private final int slot;
        private final ItemStack carried;

        public ArtifactClick(int slot, ItemStack carried) {
            this.slot = slot;
            this.carried = carried == null ? ItemStack.EMPTY : carried;
        }

        static void encode(ArtifactClick message, PacketBuffer buffer) {
            buffer.writeVarInt(message.slot);
            buffer.writeNbt(message.carried.save(new net.minecraft.nbt.CompoundNBT()));
        }

        static ArtifactClick decode(PacketBuffer buffer) {
            int slot = buffer.readVarInt();
            net.minecraft.nbt.CompoundNBT tag = buffer.readNbt();
            return new ArtifactClick(slot, tag == null ? ItemStack.EMPTY : ItemStack.of(tag));
        }

        static void handle(ArtifactClick message, Supplier<NetworkEvent.Context> context) {
            context.get().enqueueWork(() -> {
                ServerPlayerEntity player = context.get().getSender();
                if (player != null) ArtifactEvents.click(player, message.slot, message.carried);
            });
            context.get().setPacketHandled(true);
        }
    }

    public static void clickArtifact(int slot, ItemStack carried) {
        CHANNEL.sendToServer(new ArtifactClick(slot, carried));
    }

    public static void requestArtifacts() {
        clickArtifact(-1, ItemStack.EMPTY);
    }

    /** Server to one client: the bestiary discovery mask and the creature that was just found. */
    public static class BestiarySync {
        private final int mask;
        private final int found;

        public BestiarySync(int mask, int found) {
            this.mask = mask;
            this.found = found;
        }

        static void encode(BestiarySync message, PacketBuffer buffer) {
            buffer.writeVarInt(message.mask);
            buffer.writeVarInt(message.found);
        }

        static BestiarySync decode(PacketBuffer buffer) {
            int mask = buffer.readVarInt();
            return new BestiarySync(mask, buffer.readVarInt());
        }

        static void handle(BestiarySync message, Supplier<NetworkEvent.Context> context) {
            context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> BestiaryClient.accept(message.mask, message.found)));
            context.get().setPacketHandled(true);
        }
    }

    public static void sendBestiary(ServerPlayerEntity player, int mask, int found) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new BestiarySync(mask, found));
    }

    /** Server to one client: the tamed dragon list and the full pedigree. */
    public static class DragonDataSync {
        private final CompoundNBT data;

        public DragonDataSync(CompoundNBT data) {
            this.data = data == null ? new CompoundNBT() : data;
        }

        static void encode(DragonDataSync message, PacketBuffer buffer) {
            buffer.writeNbt(message.data);
        }

        static DragonDataSync decode(PacketBuffer buffer) {
            CompoundNBT tag = buffer.readNbt();
            return new DragonDataSync(tag);
        }

        static void handle(DragonDataSync message, Supplier<NetworkEvent.Context> context) {
            context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> DragonHornClient.accept(message.data)));
            context.get().setPacketHandled(true);
        }
    }

    public static void sendDragonData(ServerPlayerEntity player, CompoundNBT data) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new DragonDataSync(data));
    }

    /** Client to server: open horn / refresh request for the dragon list and pedigree. */
    public static class RequestDragonData {
        static void encode(RequestDragonData message, PacketBuffer buffer) { }

        static RequestDragonData decode(PacketBuffer buffer) {
            return new RequestDragonData();
        }

        static void handle(RequestDragonData message, Supplier<NetworkEvent.Context> context) {
            context.get().enqueueWork(() -> {
                ServerPlayerEntity player = context.get().getSender();
                if (player != null) {
                    DragonPedigree.sync(player);
                }
            });
            context.get().setPacketHandled(true);
        }
    }

    public static void requestDragonData() {
        CHANNEL.sendToServer(new RequestDragonData());
    }

    /** Client to server: rename one of the player's tamed dragons. */
    public static class RenameDragon {
        private final UUID uuid;
        private final String name;

        public RenameDragon(UUID uuid, String name) {
            this.uuid = uuid;
            this.name = name == null ? "" : name;
        }

        static void encode(RenameDragon message, PacketBuffer buffer) {
            buffer.writeUUID(message.uuid);
            buffer.writeUtf(message.name, 64);
        }

        static RenameDragon decode(PacketBuffer buffer) {
            return new RenameDragon(buffer.readUUID(), buffer.readUtf(64));
        }

        static void handle(RenameDragon message, Supplier<NetworkEvent.Context> context) {
            context.get().enqueueWork(() -> {
                ServerPlayerEntity player = context.get().getSender();
                if (player != null) {
                    DragonPedigree.rename(player, message.uuid, message.name);
                }
            });
            context.get().setPacketHandled(true);
        }
    }

    public static void renameDragon(UUID uuid, String name) {
        if (uuid != null) {
            CHANNEL.sendToServer(new RenameDragon(uuid, name));
        }
    }

    /** Client to server: summon one of the player's tamed dragons. */
    public static class SummonDragon {
        private final UUID uuid;

        public SummonDragon(UUID uuid) {
            this.uuid = uuid;
        }

        static void encode(SummonDragon message, PacketBuffer buffer) {
            buffer.writeUUID(message.uuid);
        }

        static SummonDragon decode(PacketBuffer buffer) {
            return new SummonDragon(buffer.readUUID());
        }

        static void handle(SummonDragon message, Supplier<NetworkEvent.Context> context) {
            context.get().enqueueWork(() -> {
                ServerPlayerEntity player = context.get().getSender();
                if (player != null) {
                    DragonPedigree.summon(player, message.uuid);
                }
            });
            context.get().setPacketHandled(true);
        }
    }

    public static void summonDragon(UUID uuid) {
        if (uuid != null) {
            CHANNEL.sendToServer(new SummonDragon(uuid));
        }
    }

    /** Client to server: dragon rider control bits (up/down/dismount) plus WASD input. */
    public static class DragonControl {
        private final int dragonId;
        private final byte controlState;
        private final float forward;
        private final float strafe;
        private final double posX;
        private final double posY;
        private final double posZ;

        public DragonControl(int dragonId, byte controlState, float forward, float strafe,
                             double posX, double posY, double posZ) {
            this.dragonId = dragonId;
            this.controlState = controlState;
            this.forward = forward;
            this.strafe = strafe;
            this.posX = posX;
            this.posY = posY;
            this.posZ = posZ;
        }

        static void encode(DragonControl message, PacketBuffer buffer) {
            buffer.writeVarInt(message.dragonId);
            buffer.writeByte(message.controlState);
            buffer.writeFloat(message.forward);
            buffer.writeFloat(message.strafe);
            buffer.writeDouble(message.posX);
            buffer.writeDouble(message.posY);
            buffer.writeDouble(message.posZ);
        }

        static DragonControl decode(PacketBuffer buffer) {
            int dragonId = buffer.readVarInt();
            byte controlState = buffer.readByte();
            float forward = buffer.readFloat();
            float strafe = buffer.readFloat();
            double posX = buffer.readDouble();
            double posY = buffer.readDouble();
            double posZ = buffer.readDouble();
            return new DragonControl(dragonId, controlState, forward, strafe, posX, posY, posZ);
        }

        static void handle(DragonControl message, Supplier<NetworkEvent.Context> context) {
            context.get().enqueueWork(() -> {
                ServerPlayerEntity player = context.get().getSender();
                if (player == null) {
                    return;
                }
                net.minecraft.entity.Entity entity = player.level.getEntity(message.dragonId);
                if (entity instanceof com.example.adamantium.dragon.InfectedDragonEntity) {
                    com.example.adamantium.dragon.InfectedDragonEntity dragon =
                            (com.example.adamantium.dragon.InfectedDragonEntity) entity;
                    if (dragon.isRidingPlayer(player)) {
                        dragon.setControlState(message.controlState);
                        dragon.setRiderInput(message.forward, message.strafe);
                    }
                }
            });
            context.get().setPacketHandled(true);
        }
    }

    public static void sendDragonControl(int dragonId, byte controlState, float forward, float strafe,
                                         double posX, double posY, double posZ) {
        CHANNEL.sendToServer(new DragonControl(dragonId, controlState, forward, strafe, posX, posY, posZ));
    }

    /** Client to server: the rider pressed the inventory key and wants the dragon's armor window. */
    public static class OpenDragonInventory {
        static void encode(OpenDragonInventory message, PacketBuffer buffer) { }

        static OpenDragonInventory decode(PacketBuffer buffer) {
            return new OpenDragonInventory();
        }

        static void handle(OpenDragonInventory message, Supplier<NetworkEvent.Context> context) {
            context.get().enqueueWork(() -> {
                ServerPlayerEntity player = context.get().getSender();
                if (player == null) {
                    return;
                }
                Entity vehicle = player.getVehicle();
                if (!(vehicle instanceof InfectedDragonEntity)) {
                    return;
                }
                InfectedDragonEntity dragon = (InfectedDragonEntity) vehicle;
                if (!dragon.isAlive() || !dragon.isTame() || !dragon.isOwnedBy(player)) {
                    return;
                }
                NetworkHooks.openGui(player, new INamedContainerProvider() {
                    @Override
                    public ITextComponent getDisplayName() {
                        return new TranslationTextComponent("container.adamantium.dragon_inventory");
                    }

                    @Override
                    public Container createMenu(int id, PlayerInventory inventory, PlayerEntity owner) {
                        return new DragonInventoryContainer(id, inventory, dragon);
                    }
                }, buffer -> buffer.writeVarInt(dragon.getId()));
            });
            context.get().setPacketHandled(true);
        }
    }

    public static void sendOpenDragonInventory() {
        CHANNEL.sendToServer(new OpenDragonInventory());
    }

    public static void register() {
        CHANNEL.registerMessage(15, SummonDragon.class, SummonDragon::encode, SummonDragon::decode, SummonDragon::handle);
        CHANNEL.registerMessage(14, RenameDragon.class, RenameDragon::encode, RenameDragon::decode, RenameDragon::handle);
        CHANNEL.registerMessage(13, RequestDragonData.class, RequestDragonData::encode, RequestDragonData::decode, RequestDragonData::handle);
        CHANNEL.registerMessage(12, DragonDataSync.class, DragonDataSync::encode, DragonDataSync::decode, DragonDataSync::handle);
        CHANNEL.registerMessage(11, OpenDragonInventory.class, OpenDragonInventory::encode, OpenDragonInventory::decode, OpenDragonInventory::handle);
        CHANNEL.registerMessage(10, DragonControl.class, DragonControl::encode, DragonControl::decode, DragonControl::handle);
        CHANNEL.registerMessage(9, BestiarySync.class, BestiarySync::encode, BestiarySync::decode, BestiarySync::handle);
        CHANNEL.registerMessage(8, ArtifactClick.class, ArtifactClick::encode, ArtifactClick::decode, ArtifactClick::handle);
        CHANNEL.registerMessage(7, ArtifactSync.class, ArtifactSync::encode, ArtifactSync::decode, ArtifactSync::handle);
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
