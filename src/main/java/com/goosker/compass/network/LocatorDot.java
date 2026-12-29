package com.goosker.compass.network;

import net.minecraft.util.Identifier;

/** Angle-only locator data; never sends player names, UUIDs or exact coordinates. */
public record LocatorDot(int yaw, int pitch, int size) {
    public static final Identifier PACKET_ID = new Identifier("gooskers_compass", "locator_sync_v1");
    public static final int MAX_DOTS = 4096;

    public static LocatorDot fromOffset(double dx, double dy, double dz) {
        double horizontal = Math.hypot(dx, dz);
        int yaw = (int)Math.round(Math.toDegrees(Math.atan2(-dx, dz)));
        int pitch = (int)Math.round(Math.toDegrees(Math.atan2(-dy, horizontal)));
        double distance = Math.hypot(horizontal, dy);
        int stage = Math.max(0, Math.min(3, (int)Math.floor((distance - 128.0) / (332.0 - 128.0) * 4)));
        return new LocatorDot(yaw, pitch, 5 - stage);
    }

    public static boolean visible(boolean self, boolean sameDimension, boolean alive, boolean targetSpectator,
                                  boolean viewerSpectator, boolean crouching, boolean invisible, boolean disguise) {
        return !self && sameDimension && alive && (!targetSpectator || viewerSpectator)
                && !crouching && !invisible && !disguise;
    }
}
