package com.goosker.compass.client.hud;

import com.goosker.compass.network.GraveRecord;
import com.goosker.compass.network.GraveSyncServer;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import java.util.List;

/** Tests the real NBT record parser and client snapshot lifecycle. */
public final class GraveRecoveryTest {
    private static final String OVERWORLD = "minecraft:overworld";
    private static final String NETHER = "minecraft:the_nether";
    private static final String END = "minecraft:the_end";

    private static NbtCompound grave(String dim, long time, boolean retrieved) {
        NbtCompound nbt = new NbtCompound();
        nbt.putString("dimension", dim);
        nbt.putInt("x", 10); nbt.putInt("y", 65); nbt.putInt("z", 20);
        nbt.putLong("mstime", time); nbt.putBoolean("retrieved", retrieved);
        return nbt;
    }

    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        NbtList state = new NbtList();
        NbtCompound ow = grave(OVERWORLD, 1, false);
        NbtCompound nether = grave(NETHER, 2, false);
        NbtCompound end = grave(END, 3, true);
        state.add(ow); state.add(nether); state.add(end);
        state.add(grave(NETHER, 4, true)); // old recovered at the same location
        state.add(grave(NETHER, 2, false)); // duplicate
        state.add(new NbtCompound()); // invalid record

        var ghost = new CompassMarker(MarkerType.DEATH, "Old Xaero death", 500, 100, 500, NETHER, 99, null);
        var waypoint = new CompassMarker(MarkerType.NORMAL, "Home", 0, 64, 0, OVERWORLD, 0, null);
        var active = GraveSyncServer.activeFromNbt(state);
        check(active.size() == 2, "retrieved, invalid or duplicate grave entered the snapshot");
        check(active.get(0).dimension().equals(NETHER), "wrong placement dimension");
        check(GraveSnapshot.useGraves(true), "legacy cache allowed before first snapshot");
        check(GraveSnapshot.merge(List.of(ghost, waypoint)).equals(List.of(waypoint)), "legacy ghost before sync");
        GraveSnapshot.replace(active);
        for (int travel = 0; travel < 10; travel++) {
            var markers = GraveSnapshot.merge(List.of(ghost, waypoint));
            check(markers.size() == 3 && markers.contains(waypoint) && !markers.contains(ghost),
                    "dimension travel/refresh lost grave or reimported ghost");
        }
        // Forgotten Graves marks the saved record retrieved, even when the client changes dimension.
        nether.putBoolean("retrieved", true);
        state.getCompound(4).putBoolean("retrieved", true);
        GraveSnapshot.replace(GraveSyncServer.activeFromNbt(state));
        check(GraveSnapshot.merge(List.of(ghost)).stream().noneMatch(m -> NETHER.equals(m.dimensionId())),
                "Nether pickup did not remove marker");
        check(GraveSnapshot.merge(List.of()).size() == 1, "unrelated Overworld grave removed");
        ow.putBoolean("retrieved", true);
        GraveSnapshot.replace(GraveSyncServer.activeFromNbt(state));
        check(GraveSnapshot.merge(List.of(ghost)).isEmpty(), "empty snapshot failed to clear last grave");
        GraveSnapshot.disconnect();
        check(!GraveSnapshot.useGraves(false), "snapshot leaked into another server");
        GraveSnapshot.replace(GraveSyncServer.activeFromNbt(state));
        check(GraveSnapshot.merge(List.of(ghost)).isEmpty(), "reconnect resurrected recovered grave");
        state.add(grave(NETHER, 5, false));
        GraveSnapshot.replace(GraveSyncServer.activeFromNbt(state));
        check(GraveSnapshot.merge(List.of(ghost)).equals(List.of(new CompassMarker(MarkerType.DEATH, "Death",
                10, 65, 20, NETHER, 5, null))), "new grave at previous coordinates hidden");
        GraveSnapshot.disconnect();
        System.out.println("PASS: actual NBT retrieval flags, dimensions, duplicates, ghost suppression, empty snapshot, reconnect, new grave at same position, normal waypoints");
    }
}
