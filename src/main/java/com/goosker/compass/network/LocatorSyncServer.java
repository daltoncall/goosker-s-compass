package com.goosker.compass.network;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleFactory;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleRegistry;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.SkullBlock;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.GameRules;

import java.util.*;

public final class LocatorSyncServer {
    public static final GameRules.Key<GameRules.BooleanRule> LOCATOR_RULE = GameRuleRegistry.register(
            "compassLocatorBar", GameRules.Category.PLAYER, GameRuleFactory.createBooleanRule(true));
    private static final Map<UUID, Snapshot> LAST = new HashMap<>();
    private static int ticks;

    private LocatorSyncServer() {}

    public static void initialize() {
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> LAST.remove(handler.player.getUuid()));
        // Full online player list, not client entity-tracking range. No chunk loads.
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (++ticks < 2) return;
            ticks = 0;
            var players = server.getPlayerManager().getPlayerList();
            for (ServerPlayerEntity viewer : players) {
                if (!ServerPlayNetworking.canSend(viewer, LocatorDot.PACKET_ID)) continue;
                Snapshot current = snapshot(viewer, players);
                if (current.equals(LAST.get(viewer.getUuid()))) continue;
                var buf = PacketByteBufs.create();
                buf.writeString(current.dimension());
                buf.writeVarInt(current.dots().size());
                for (LocatorDot dot : current.dots()) {
                    buf.writeShort(dot.yaw());
                    buf.writeByte(dot.pitch());
                    buf.writeByte(dot.size());
                }
                ServerPlayNetworking.send(viewer, LocatorDot.PACKET_ID, buf);
                LAST.put(viewer.getUuid(), current);
            }
        });
    }

    public static Snapshot snapshot(ServerPlayerEntity viewer, List<ServerPlayerEntity> players) {
        String dimension = viewer.getWorld().getRegistryKey().getValue().toString();
        if (!viewer.getWorld().getGameRules().getBoolean(LOCATOR_RULE)) return new Snapshot(dimension, List.of());
        List<LocatorDot> dots = new ArrayList<>();
        for (ServerPlayerEntity target : players) {
            if (!eligible(viewer, target)) continue;
            if (dots.size() >= LocatorDot.MAX_DOTS) break;
            dots.add(LocatorDot.fromOffset(target.getX() - viewer.getX(), target.getEyeY() - viewer.getEyeY(),
                    target.getZ() - viewer.getZ()));
        }
        return new Snapshot(dimension, List.copyOf(dots));
    }

    public static boolean eligible(ServerPlayerEntity viewer, ServerPlayerEntity target) {
        if (target == viewer || target.getWorld() != viewer.getWorld()) return false;
        var helmet = target.getEquippedStack(EquipmentSlot.HEAD);
        boolean disguise = helmet.isOf(Items.CARVED_PUMPKIN)
                || helmet.getItem() instanceof BlockItem item && item.getBlock() instanceof SkullBlock;
        boolean invisible = target.hasStatusEffect(StatusEffects.INVISIBILITY)
                || (!target.isSpectator() && target.isInvisible());
        return LocatorDot.visible(false, true, target.isAlive(), target.isSpectator(), viewer.isSpectator(),
                target.isSneaking() || target.isInSneakingPose(), invisible, disguise);
    }

    public record Snapshot(String dimension, List<LocatorDot> dots) {}
}
