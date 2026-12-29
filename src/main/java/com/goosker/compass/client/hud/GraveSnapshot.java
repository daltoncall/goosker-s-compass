package com.goosker.compass.client.hud;

import com.goosker.compass.network.GraveRecord;
import java.util.ArrayList;
import java.util.List;

/** Connection-scoped authoritative replacement, including an authoritative empty list. */
public final class GraveSnapshot {
    private static boolean received;
    private static List<CompassMarker> graves = List.of();

    private GraveSnapshot() {}

    public static void replace(List<GraveRecord> records) {
        graves = records.stream().distinct().map(grave -> new CompassMarker(MarkerType.DEATH, "Death",
                grave.x(), grave.y(), grave.z(), grave.dimension(), grave.createdAt(), null)).toList();
        received = true;
    }

    public static boolean useGraves(boolean graveModPresent) {
        return received || graveModPresent;
    }

    public static List<CompassMarker> merge(List<CompassMarker> live) {
        List<CompassMarker> result = new ArrayList<>();
        for (CompassMarker marker : live) if (marker.type() != MarkerType.DEATH) result.add(marker);
        result.addAll(graves);
        return List.copyOf(result);
    }

    public static void disconnect() {
        received = false;
        graves = List.of();
    }
}
