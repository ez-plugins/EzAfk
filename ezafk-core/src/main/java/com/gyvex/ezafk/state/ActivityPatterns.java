package com.gyvex.ezafk.state;

import org.bukkit.Location;
import org.bukkit.World;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Cheap, allocation-light heuristics that decide whether player input is genuine
 * activity or a repetitive pattern produced by AFK machines and macros.
 *
 * <ul>
 *   <li><b>Movement</b>: walking back and forth, circling, bouncing in a pen or being
 *   shuffled around a small area keeps revisiting the same coarse cells. Entering a cell
 *   that is not in the recent history is "novel" and always counts. Revisiting known cells
 *   only counts for a grace period after the last novel cell.</li>
 *   <li><b>Input</b>: auto-clickers fire many interactions with a bit-identical view
 *   direction, which a human hand cannot do. Once the streak passes a threshold the
 *   interactions stop counting until the view changes.</li>
 * </ul>
 *
 * Per-player state is O(1) (a 32 entry ring buffer) and the hot path is a few integer ops.
 */
public final class ActivityPatterns {
    private static final int HISTORY = 32;
    /** Cells are 4x4x4 blocks. */
    private static final int CELL_SHIFT = 2;

    private static final Map<UUID, MoveTrack> MOVES = new ConcurrentHashMap<>();
    private static final Map<UUID, InputTrack> INPUTS = new ConcurrentHashMap<>();

    private ActivityPatterns() {
    }

    private static final class MoveTrack {
        final long[] cells = new long[HISTORY];
        int size;
        int next;
        long currentCell;
        boolean hasCell;
        long lastNovelMs;
    }

    private static final class InputTrack {
        int yawBits;
        int pitchBits;
        boolean hasView;
        int streak;
    }

    /**
     * @return true if this movement should count as activity.
     */
    public static boolean isGenuineMovement(UUID playerId, Location to, long nowMs, long graceMs) {
        World world = to.getWorld();
        long cell = cellKey(world, to);
        MoveTrack track = MOVES.computeIfAbsent(playerId, k -> new MoveTrack());

        synchronized (track) {
            if (track.hasCell && track.currentCell == cell) {
                return nowMs - track.lastNovelMs <= graceMs;
            }
            track.currentCell = cell;
            track.hasCell = true;

            for (int i = 0; i < track.size; i++) {
                if (track.cells[i] == cell) {
                    return nowMs - track.lastNovelMs <= graceMs;
                }
            }

            track.cells[track.next] = cell;
            track.next = (track.next + 1) % HISTORY;
            if (track.size < HISTORY) {
                track.size++;
            }
            track.lastNovelMs = nowMs;
            return true;
        }
    }

    /**
     * @return true if this interaction should count as activity.
     */
    public static boolean isGenuineInput(UUID playerId, float yaw, float pitch, int maxIdenticalStreak) {
        InputTrack track = INPUTS.computeIfAbsent(playerId, k -> new InputTrack());
        int yawBits = Float.floatToIntBits(yaw);
        int pitchBits = Float.floatToIntBits(pitch);

        synchronized (track) {
            if (track.hasView && track.yawBits == yawBits && track.pitchBits == pitchBits) {
                if (track.streak < Integer.MAX_VALUE) {
                    track.streak++;
                }
            } else {
                track.streak = 0;
                track.yawBits = yawBits;
                track.pitchBits = pitchBits;
                track.hasView = true;
            }
            return track.streak < maxIdenticalStreak;
        }
    }

    public static void forget(UUID playerId) {
        MOVES.remove(playerId);
        INPUTS.remove(playerId);
    }

    private static long cellKey(World world, Location loc) {
        long x = (long) Math.floor(loc.getX()) >> CELL_SHIFT;
        long y = (long) Math.floor(loc.getY()) >> CELL_SHIFT;
        long z = (long) Math.floor(loc.getZ()) >> CELL_SHIFT;
        long key = ((x & 0x3FFFFFFL) << 38) | ((z & 0x3FFFFFFL) << 12) | (y & 0xFFFL);
        return world == null ? key : key ^ (world.getUID().getLeastSignificantBits() * 0x9E3779B97F4A7C15L);
    }
}
