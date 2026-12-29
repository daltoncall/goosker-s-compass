package com.goosker.compass.client.hud;

import com.goosker.compass.network.LocatorDot;
import java.util.List;

public final class LocatorState {
    private static String dimension;
    private static List<LocatorDot> dots = List.of();

    private LocatorState() {}

    public static void replace(String newDimension, List<LocatorDot> newDots) {
        dimension = newDimension;
        dots = List.copyOf(newDots);
    }

    public static List<LocatorDot> dots(String currentDimension) {
        return currentDimension.equals(dimension) ? dots : List.of();
    }

    public static void clear() {
        dimension = null;
        dots = List.of();
    }

    /** Same yaw convention and span as the existing compass. */
    public static double relativeYaw(double target, double camera) {
        double delta = (target - camera) % 360.0;
        if (delta >= 180.0) delta -= 360.0;
        if (delta < -180.0) delta += 360.0;
        return delta;
    }

    public static int dotX(double relativeYaw, int center, int width, double halfSpan, int size) {
        int left = center - width / 2;
        int x = center + (int)Math.round(relativeYaw / halfSpan * width / 2.0);
        int margin = (size + 1) / 2 + 1;
        return Math.max(left + margin, Math.min(left + width - margin, x));
    }

    public static int verticalDirection(double targetPitch, double cameraPitch, double verticalFov) {
        double relative = targetPitch - cameraPitch;
        return relative < -verticalFov / 2 ? -1 : relative > verticalFov / 2 ? 1 : 0;
    }
}
