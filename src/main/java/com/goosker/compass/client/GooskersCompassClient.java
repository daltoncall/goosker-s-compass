package com.goosker.compass.client;

import com.goosker.compass.client.config.ConfigManager;
import com.goosker.compass.client.hud.CompassHudRenderer;
import com.goosker.compass.client.hud.MarkerManager;
import com.goosker.compass.client.hud.DeathTracker;
import com.goosker.compass.network.SpawnState;
import com.goosker.compass.network.GraveRecord;
import com.goosker.compass.network.LocatorDot;

import com.goosker.compass.client.hud.LocatorState;
import com.goosker.compass.network.GraveSyncServer;
import com.goosker.compass.client.hud.GraveSnapshot;
import java.util.ArrayList;
import com.goosker.compass.network.SpawnSyncServer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.util.math.BlockPos;

public final class GooskersCompassClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ConfigManager.load();

        ClientPlayNetworking.registerGlobalReceiver(SpawnSyncServer.PACKET_ID, (client, handler, buf, responseSender) -> {
            boolean hasSpawn = buf.readBoolean();
            String dimension = hasSpawn ? buf.readString() : null;
            BlockPos pos = hasSpawn ? buf.readBlockPos() : null;
            client.execute(() -> {
                if (hasSpawn) {
                    SpawnState.set(dimension, pos);
                } else {
                    SpawnState.clear();
                }
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(GraveSyncServer.PACKET_ID, (client, handler, buf, responseSender) -> {
            int count = buf.readVarInt();
            if (count < 0 || count > GraveSyncServer.MAX_RECORDS) return;
            var records = new ArrayList<GraveRecord>(count);
            for (int i = 0; i < count; i++) {
                String dimension = buf.readString();
                BlockPos pos = buf.readBlockPos();
                records.add(new GraveRecord(dimension, pos.getX(), pos.getY(), pos.getZ(), buf.readLong()));
            }
            client.execute(() -> {
                // Ignore a packet from a connection that has already closed.
                if (client.getNetworkHandler() != handler) return;
                GraveSnapshot.replace(records);
                MarkerManager.gravesChanged();
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(LocatorDot.PACKET_ID, (client, handler, buf, responseSender) -> {
            String dimension = buf.readString();
            int count = buf.readVarInt();
            if (count < 0 || count > LocatorDot.MAX_DOTS) return;
            var dots = new ArrayList<LocatorDot>(count);
            for (int i = 0; i < count; i++) {
                int yaw = buf.readShort(), pitch = buf.readByte(), size = buf.readUnsignedByte();
                if (yaw < -180 || yaw > 180 || pitch < -90 || pitch > 90 || size < 2 || size > 5) return;
                dots.add(new LocatorDot(yaw, pitch, size));
            }
            client.execute(() -> {
                if (client.getNetworkHandler() == handler) LocatorState.replace(dimension, dots);
            });
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            DeathTracker.disconnect();
            GraveSnapshot.disconnect();
            LocatorState.clear();
            SpawnState.clear();
            MarkerManager.clear();
        });

        ClientTickEvents.END_CLIENT_TICK.register(MarkerManager::tick);
        HudRenderCallback.EVENT.register(CompassHudRenderer::render);
    }
}
