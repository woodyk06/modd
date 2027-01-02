package com.example.adamantium.dragon;

import com.example.adamantium.path.PathNetwork;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.ITeleporter;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Persistent tamed-dragon list and pedigree. Every dragon is stored once by UUID together with
 * its parents, its last known entity snapshot and whether it is still alive.
 */
public final class DragonPedigree {
    private static final String DATA_NAME = "adamantium_dragon_pedigree";

    private DragonPedigree() {
    }

    public static void register() {
        MinecraftForge.EVENT_BUS.addListener(DragonPedigree::onEntityJoin);
        MinecraftForge.EVENT_BUS.addListener(DragonPedigree::onLivingDeath);
        MinecraftForge.EVENT_BUS.addListener(DragonPedigree::onLogin);
        MinecraftForge.EVENT_BUS.addListener(DragonPedigree::onRespawn);
    }

    private static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getPlayer() instanceof ServerPlayerEntity) {
            sync((ServerPlayerEntity) event.getPlayer());
        }
    }

    private static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getPlayer() instanceof ServerPlayerEntity) {
            sync((ServerPlayerEntity) event.getPlayer());
        }
    }

    private static void onEntityJoin(EntityJoinWorldEvent event) {
        if (event.getWorld().isClientSide || !(event.getEntity() instanceof InfectedDragonEntity)) {
            return;
        }
        InfectedDragonEntity dragon = (InfectedDragonEntity) event.getEntity();
        if (!dragon.isTame()) {
            return;
        }
        // A dragon recreated from its snapshot may later meet its old, unloaded copy.
        MinecraftServer server = event.getWorld().getServer();
        if (server != null) {
            for (ServerWorld level : server.getAllLevels()) {
                Entity existing = level.getEntity(dragon.getUUID());
                if (existing != null && existing != dragon) {
                    event.setCanceled(true);
                    return;
                }
            }
        }
        if (event.getWorld() instanceof ServerWorld) {
            upsert(dragon, null, null);
        }
    }

    private static void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntityLiving().level.isClientSide
                || !(event.getEntityLiving() instanceof InfectedDragonEntity)) {
            return;
        }
        InfectedDragonEntity dragon = (InfectedDragonEntity) event.getEntityLiving();
        Record record = data((ServerWorld) dragon.level).records.get(dragon.getUUID());
        if (record != null) {
            record.alive = false;
            record.snapshot = snapshot(dragon);
            data((ServerWorld) dragon.level).setDirty();
        }
    }

    public static void onTamed(InfectedDragonEntity dragon) {
        if (!dragon.level.isClientSide && dragon.level instanceof ServerWorld) {
            upsert(dragon, null, null);
        }
    }

    public static void onBorn(InfectedDragonEntity baby, InfectedDragonEntity parentA, InfectedDragonEntity parentB) {
        if (!baby.level.isClientSide && baby.level instanceof ServerWorld) {
            if (parentA != null) {
                upsert(parentA, null, null);
            }
            if (parentB != null) {
                upsert(parentB, null, null);
            }
            upsert(baby, parentA == null ? null : parentA.getUUID(), parentB == null ? null : parentB.getUUID());
        }
    }

    /** Registers a hatchling produced from an incubator egg, keeping the parent UUIDs stored in the egg. */
    public static void onHatched(InfectedDragonEntity baby, @Nullable UUID parentA, @Nullable UUID parentB) {
        if (!baby.level.isClientSide && baby.level instanceof ServerWorld) {
            upsert(baby, parentA, parentB);
        }
    }

    private static Data data(ServerWorld world) {
        MinecraftServer server = world.getServer();
        ServerWorld overworld = server == null ? world : server.overworld();
        return overworld.getDataStorage().computeIfAbsent(() -> new Data(DATA_NAME), DATA_NAME);
    }

    private static Record upsert(InfectedDragonEntity dragon, @Nullable UUID parentA, @Nullable UUID parentB) {
        Data data = data((ServerWorld) dragon.level);
        UUID owner = dragon.getOwnerUUID();
        if (owner == null) {
            return null;
        }
        Record record = data.records.get(dragon.getUUID());
        if (record == null) {
            record = new Record();
            record.uuid = dragon.getUUID();
            record.owner = owner;
            record.parentA = parentA;
            record.parentB = parentB;
            record.born = parentA != null && parentB != null;
            data.records.put(record.uuid, record);
        } else if (parentA != null && parentB != null) {
            record.parentA = parentA;
            record.parentB = parentB;
            record.born = true;
        }
        record.owner = owner;
        ResourceLocation species = ForgeRegistries.ENTITIES.getKey(dragon.getType());
        if (species != null) {
            record.species = species.toString();
        }
        record.name = dragon.getCustomName() == null ? "" : dragon.getCustomName().getString();
        record.mutation = dragon.getMutation();
        record.alive = dragon.isAlive();
        record.snapshot = snapshot(dragon);
        data.setDirty();
        return record;
    }

    private static CompoundNBT snapshot(InfectedDragonEntity dragon) {
        CompoundNBT tag = dragon.saveWithoutId(new CompoundNBT());
        // Never carry a rider or a vehicle into a later recreation.
        tag.remove("Passengers");
        tag.remove("RootVehicle");
        return tag;
    }

    private static void scan(Data data, ServerPlayerEntity player) {
        for (ServerWorld world : player.getServer().getAllLevels()) {
            for (Entity entity : world.getAllEntities()) {
                if (!(entity instanceof InfectedDragonEntity)) {
                    continue;
                }
                InfectedDragonEntity dragon = (InfectedDragonEntity) entity;
                if (dragon.isAlive() && dragon.isTame() && player.getUUID().equals(dragon.getOwnerUUID())) {
                    upsert(dragon, null, null);
                }
            }
        }
    }

    public static void sync(ServerPlayerEntity player) {
        Data data = data((ServerWorld) player.level);
        scan(data, player);
        ListNBT tamed = new ListNBT();
        ListNBT pedigree = new ListNBT();
        List<Record> tamedRecords = new ArrayList<>();
        List<Record> allRecords = new ArrayList<>();
        for (Record record : data.records.values()) {
            if (!player.getUUID().equals(record.owner)) {
                continue;
            }
            allRecords.add(record);
            if (record.alive) {
                tamedRecords.add(record);
            }
        }
        tamedRecords.sort((a, b) -> {
            int bySpecies = a.species.compareTo(b.species);
            return bySpecies != 0 ? bySpecies : a.name.compareToIgnoreCase(b.name);
        });
        for (Record record : tamedRecords) {
            tamed.add(record.toClientNBT());
        }
        for (Record record : allRecords) {
            pedigree.add(record.toClientNBT());
        }
        CompoundNBT root = new CompoundNBT();
        root.put("Tamed", tamed);
        root.put("Pedigree", pedigree);
        PathNetwork.sendDragonData(player, root);
    }

    public static void rename(ServerPlayerEntity player, UUID uuid, String name) {
        Data data = data((ServerWorld) player.level);
        Record record = data.records.get(uuid);
        if (record == null) {
            player.displayClientMessage(
                    new TranslationTextComponent("message.adamantium.dragon_not_found"), false);
            sync(player);
            return;
        }
        if (!player.getUUID().equals(record.owner)) {
            player.displayClientMessage(
                    new TranslationTextComponent("message.adamantium.dragon_not_yours"), false);
            return;
        }
        String clean = name == null ? "" : name.trim().replace("\u00a7", "");
        if (clean.length() > 32) {
            clean = clean.substring(0, 32);
        }
        record.name = clean;
        Entity entity = findEntity(player.getServer(), uuid);
        if (entity instanceof InfectedDragonEntity && entity.isAlive()) {
            InfectedDragonEntity dragon = (InfectedDragonEntity) entity;
            dragon.setCustomName(clean.isEmpty() ? null : new StringTextComponent(clean));
            upsert(dragon, null, null);
        } else {
            data.setDirty();
        }
        player.displayClientMessage(
                new TranslationTextComponent("message.adamantium.dragon_renamed"), false);
        sync(player);
    }

    public static void summon(ServerPlayerEntity player, UUID uuid) {
        Data data = data((ServerWorld) player.level);
        Record record = data.records.get(uuid);
        if (record == null) {
            player.displayClientMessage(
                    new TranslationTextComponent("message.adamantium.dragon_not_found"), false);
            sync(player);
            return;
        }
        if (!player.getUUID().equals(record.owner)) {
            player.displayClientMessage(
                    new TranslationTextComponent("message.adamantium.dragon_not_yours"), false);
            return;
        }
        if (!record.alive) {
            player.displayClientMessage(
                    new TranslationTextComponent("message.adamantium.dragon_dead"), false);
            sync(player);
            return;
        }
        ServerWorld targetWorld = (ServerWorld) player.level;
        InfectedDragonEntity dragon = null;
        for (ServerWorld level : player.getServer().getAllLevels()) {
            Entity entity = level.getEntity(uuid);
            if (entity instanceof InfectedDragonEntity && entity.isAlive()) {
                dragon = (InfectedDragonEntity) entity;
                break;
            }
        }
        Vector3d spot = summonSpot(player, dragon);
        if (dragon != null) {
            dragon.stopRiding();
            dragon.ejectPassengers();
            if (dragon.level != targetWorld) {
                Entity moved = dragon.changeDimension(targetWorld, new SummonTeleporter(spot));
                dragon = moved instanceof InfectedDragonEntity ? (InfectedDragonEntity) moved : null;
            }
            if (dragon != null) {
                dragon.moveTo(spot.x, spot.y, spot.z, player.yRot, 0.0F);
                dragon.setDeltaMovement(Vector3d.ZERO);
                dragon.fallDistance = 0.0F;
                dragon.teleportTo(spot.x, spot.y, spot.z);
            }
        } else {
            dragon = recreate(targetWorld, record, spot, player);
        }
        if (dragon == null) {
            player.displayClientMessage(
                    new TranslationTextComponent("message.adamantium.dragon_not_found"), false);
            return;
        }
        upsert(dragon, null, null);
        player.displayClientMessage(
                new TranslationTextComponent("message.adamantium.dragon_summoned"), false);
        sync(player);
    }

    @Nullable
    private static InfectedDragonEntity recreate(ServerWorld world, Record record, Vector3d spot,
                                                ServerPlayerEntity player) {
        EntityType<?> type = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(record.species));
        if (type == null) {
            return null;
        }
        Entity created = type.create(world);
        if (!(created instanceof InfectedDragonEntity)) {
            return null;
        }
        InfectedDragonEntity dragon = (InfectedDragonEntity) created;
        if (record.snapshot != null && !record.snapshot.isEmpty()) {
            dragon.load(record.snapshot.copy());
        }
        dragon.setUUID(record.uuid);
        dragon.setTame(true);
        dragon.setOwnerUUID(record.owner);
        dragon.setPersistenceRequired();
        dragon.setCustomName(record.name.isEmpty() ? null : new StringTextComponent(record.name));
        dragon.stopRiding();
        dragon.ejectPassengers();
        dragon.moveTo(spot.x, spot.y, spot.z, player.yRot, 0.0F);
        dragon.setDeltaMovement(Vector3d.ZERO);
        dragon.fallDistance = 0.0F;
        world.addFreshEntity(dragon);
        return dragon;
    }

    @Nullable
    private static Entity findEntity(MinecraftServer server, UUID uuid) {
        if (server == null) {
            return null;
        }
        for (ServerWorld level : server.getAllLevels()) {
            Entity entity = level.getEntity(uuid);
            if (entity != null) {
                return entity;
            }
        }
        return null;
    }

    private static Vector3d summonSpot(ServerPlayerEntity player, @Nullable InfectedDragonEntity dragon) {
        Vector3d look = player.getLookAngle();
        double lx = look.x;
        double lz = look.z;
        double length = Math.sqrt(lx * lx + lz * lz);
        if (length < 0.001D) {
            lx = 0.0D;
            lz = 1.0D;
        } else {
            lx /= length;
            lz /= length;
        }
        double[][] offsets = {
                {lx * 2.5D, lz * 2.5D},
                {-lz * 2.5D, lx * 2.5D},
                {lz * 2.5D, -lx * 2.5D},
                {-lx * 3.0D, -lz * 3.0D},
                {lx * 4.5D, lz * 4.5D},
                {0.0D, 0.0D}
        };
        for (double[] offset : offsets) {
            double x = player.getX() + offset[0];
            double y = player.getY() + 0.25D;
            double z = player.getZ() + offset[1];
            if (dragon == null) {
                return new Vector3d(x, y, z);
            }
            net.minecraft.util.math.AxisAlignedBB box = dragon.getBoundingBox()
                    .move(x - dragon.getX(), y - dragon.getY(), z - dragon.getZ());
            if (player.level.noCollision(dragon, box)) {
                return new Vector3d(x, y, z);
            }
        }
        return new Vector3d(player.getX() + lx * 2.5D, player.getY() + 0.25D, player.getZ() + lz * 2.5D);
    }

    private static final class SummonTeleporter implements ITeleporter {
        private final Vector3d spot;

        private SummonTeleporter(Vector3d spot) {
            this.spot = spot;
        }

        @Override
        public Entity placeEntity(Entity entity, ServerWorld currentWorld, ServerWorld destWorld, float yaw,
                                  Function<Boolean, Entity> repositionEntity) {
            Entity placed = repositionEntity.apply(false);
            placed.moveTo(spot.x, spot.y, spot.z, yaw, 0.0F);
            return placed;
        }
    }

    public static final class Record {
        public UUID uuid;
        public UUID owner;
        public String name = "";
        public String species = "adamantium:infected_dragon";
        public int mutation;
        @Nullable public UUID parentA;
        @Nullable public UUID parentB;
        public boolean born;
        public boolean alive = true;
        public CompoundNBT snapshot = new CompoundNBT();

        CompoundNBT toNBT() {
            CompoundNBT tag = new CompoundNBT();
            tag.putUUID("UUID", uuid);
            tag.putUUID("Owner", owner);
            tag.putString("Name", name);
            tag.putString("Species", species);
            tag.putInt("Mutation", mutation);
            if (parentA != null) {
                tag.putUUID("ParentA", parentA);
            }
            if (parentB != null) {
                tag.putUUID("ParentB", parentB);
            }
            tag.putBoolean("Born", born);
            tag.putBoolean("Alive", alive);
            tag.put("Snapshot", snapshot.copy());
            return tag;
        }

        /** Small copy for the client UI: no entity snapshot, no owner UUID. */
        CompoundNBT toClientNBT() {
            CompoundNBT tag = new CompoundNBT();
            tag.putUUID("UUID", uuid);
            tag.putString("Name", name);
            tag.putString("Species", species);
            tag.putInt("Mutation", mutation);
            if (parentA != null) {
                tag.putUUID("ParentA", parentA);
            }
            if (parentB != null) {
                tag.putUUID("ParentB", parentB);
            }
            tag.putBoolean("Born", born);
            tag.putBoolean("Alive", alive);
            return tag;
        }

        static Record fromNBT(CompoundNBT tag) {
            Record record = new Record();
            record.uuid = tag.getUUID("UUID");
            record.owner = tag.getUUID("Owner");
            record.name = tag.getString("Name");
            record.species = tag.getString("Species");
            record.mutation = DragonMutation.clamp(tag.getInt("Mutation"));
            record.parentA = tag.contains("ParentA") ? tag.getUUID("ParentA") : null;
            record.parentB = tag.contains("ParentB") ? tag.getUUID("ParentB") : null;
            record.born = tag.getBoolean("Born");
            record.alive = tag.getBoolean("Alive");
            record.snapshot = tag.getCompound("Snapshot").copy();
            return record;
        }
    }

    private static final class Data extends WorldSavedData {
        final Map<UUID, Record> records = new LinkedHashMap<>();

        Data(String name) {
            super(name);
        }

        @Override
        public void load(CompoundNBT nbt) {
            records.clear();
            ListNBT list = nbt.getList("Records", 10);
            for (int i = 0; i < list.size(); i++) {
                Record record = Record.fromNBT(list.getCompound(i));
                if (record.uuid != null && record.owner != null) {
                    records.put(record.uuid, record);
                }
            }
        }

        @Override
        public CompoundNBT save(CompoundNBT nbt) {
            ListNBT list = new ListNBT();
            for (Record record : records.values()) {
                list.add(record.toNBT());
            }
            nbt.put("Records", list);
            return nbt;
        }
    }
}
