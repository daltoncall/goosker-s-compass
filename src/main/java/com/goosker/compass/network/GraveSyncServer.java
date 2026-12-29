package com.goosker.compass.network;

import com.goosker.compass.GooskersCompass;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import java.lang.reflect.Method;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Reads the grave mod's persisted records on the server thread. No chunk loading. */
public final class GraveSyncServer {
    public static final Identifier PACKET_ID = new Identifier(GooskersCompass.MOD_ID, "graves_sync_v1");
    public static final int MAX_RECORDS = 256;
    private static final Map<UUID, List<GraveRecord>> LAST_SENT = new HashMap<>();
    private static Method getPlayerState;
    private static Field gravesField;
    private static boolean warned;
    private static int ticks;

    private GraveSyncServer() {}

    public static void initialize() {
        if (!FabricLoader.getInstance().isModLoaded("forgottengraves")) return;
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> sendIfChanged(handler.player, true));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> LAST_SENT.remove(handler.player.getUuid()));
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (++ticks < 10) return;
            ticks = 0;
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) sendIfChanged(player, false);
        });
    }

    private static void sendIfChanged(ServerPlayerEntity player, boolean force) {
        if (!ServerPlayNetworking.canSend(player, PACKET_ID)) return;
        try {
            List<GraveRecord> current = readActiveGraves(player.getServer(), player.getUuid());
            if (!force && current.equals(LAST_SENT.get(player.getUuid()))) return;
            PacketByteBuf buf = PacketByteBufs.create();
            buf.writeVarInt(current.size());
            for (GraveRecord grave : current) {
                buf.writeString(grave.dimension());
                buf.writeBlockPos(new BlockPos(grave.x(), grave.y(), grave.z()));
                buf.writeLong(grave.createdAt());
            }
            ServerPlayNetworking.send(player, PACKET_ID, buf);
            LAST_SENT.put(player.getUuid(), current);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            if (!warned) {
                GooskersCompass.LOGGER.warn("Could not read Forgotten Graves records; grave sync unavailable.", e);
                warned = true;
            }
            // A read failure is not an authoritative empty list.
        }
    }

    public static List<GraveRecord> readActiveGraves(MinecraftServer server, UUID owner) throws ReflectiveOperationException {
        if (getPlayerState == null || gravesField == null) {
            Class<?> state = Class.forName("me.mgin.graves.state.ServerState");
            Method getter = state.getMethod("getPlayerState", MinecraftServer.class, UUID.class);
            Field field = getter.getReturnType().getField("graves");
            getPlayerState = getter;
            gravesField = field;
        }
        Object playerState = getPlayerState.invoke(null, server, owner);
        Object graves = gravesField.get(playerState);
        if (!(graves instanceof NbtList list)) throw new IllegalStateException("Unexpected Forgotten Graves record type");
        return activeFromNbt(list);
    }

    /** Package-independent of live worlds; each record stores its own dimension. */
    public static List<GraveRecord> activeFromNbt(NbtList list) {
        List<GraveRecord> result = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            NbtCompound nbt = list.getCompound(i);
            if (nbt.getBoolean("retrieved")) continue;
            String dimension = nbt.getString("dimension");
            if (Identifier.tryParse(dimension) == null || dimension.isBlank()
                    || !nbt.contains("x", 99) || !nbt.contains("y", 99)
                    || !nbt.contains("z", 99) || !nbt.contains("mstime", 99)) continue;
            result.add(new GraveRecord(dimension, nbt.getInt("x"), nbt.getInt("y"),
                    nbt.getInt("z"), nbt.getLong("mstime")));
        }
        return result.stream().distinct().sorted(Comparator.comparingLong(GraveRecord::createdAt).reversed()
                .thenComparing(GraveRecord::dimension).thenComparingInt(GraveRecord::x)
                .thenComparingInt(GraveRecord::y).thenComparingInt(GraveRecord::z))
                .limit(MAX_RECORDS).toList();
    }
}
