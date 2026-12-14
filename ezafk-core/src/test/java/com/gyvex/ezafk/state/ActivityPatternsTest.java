package com.gyvex.ezafk.state;

import org.bukkit.Location;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ActivityPatternsTest {

    private static final long GRACE = 1_000L;

    private final UUID player = UUID.randomUUID();

    @AfterEach
    void cleanUp() {
        ActivityPatterns.forget(player);
    }

    private static Location at(double x, double y, double z) {
        return new Location(null, x, y, z);
    }

    // ---- movement ----

    @Test
    void firstMovementIsGenuine() {
        assertTrue(ActivityPatterns.isGenuineMovement(player, at(0, 64, 0), 0, GRACE));
    }

    @Test
    void enteringNewCellsAlwaysCounts() {
        long now = 0;
        for (int i = 0; i < 20; i++) {
            // Each step moves 4 blocks, i.e. into a brand new cell.
            assertTrue(ActivityPatterns.isGenuineMovement(player, at(i * 4.0, 64, 0), now, GRACE));
            now += 10_000; // far beyond the grace period
        }
    }

    @Test
    void stayingInSameCellFollowsGracePeriod() {
        assertTrue(ActivityPatterns.isGenuineMovement(player, at(0.5, 64, 0.5), 0, GRACE));
        assertTrue(ActivityPatterns.isGenuineMovement(player, at(1.5, 64, 1.5), GRACE, GRACE));
        assertFalse(ActivityPatterns.isGenuineMovement(player, at(2.5, 64, 2.5), GRACE + 1, GRACE));
    }

    @Test
    void revisitingKnownCellsStopsCountingAfterGrace() {
        // Walk A -> B, then bounce between them.
        assertTrue(ActivityPatterns.isGenuineMovement(player, at(0, 64, 0), 0, GRACE));
        assertTrue(ActivityPatterns.isGenuineMovement(player, at(8, 64, 0), 100, GRACE));

        // Within grace of the last novel cell, revisits still count.
        assertTrue(ActivityPatterns.isGenuineMovement(player, at(0, 64, 0), 500, GRACE));

        // After the grace period the loop no longer counts.
        long now = 100 + GRACE + 1;
        for (int i = 0; i < 10; i++) {
            double x = (i % 2 == 0) ? 8 : 0;
            assertFalse(ActivityPatterns.isGenuineMovement(player, at(x, 64, 0), now, GRACE));
            now += 100;
        }
    }

    @Test
    void novelCellAfterLoopResetsGrace() {
        ActivityPatterns.isGenuineMovement(player, at(0, 64, 0), 0, GRACE);
        ActivityPatterns.isGenuineMovement(player, at(8, 64, 0), 0, GRACE);
        assertFalse(ActivityPatterns.isGenuineMovement(player, at(0, 64, 0), 5_000, GRACE));

        // Real exploration resumes.
        assertTrue(ActivityPatterns.isGenuineMovement(player, at(100, 64, 0), 5_100, GRACE));
        // And revisits count again for a moment.
        assertTrue(ActivityPatterns.isGenuineMovement(player, at(0, 64, 0), 5_200, GRACE));
    }

    @Test
    void historyIsBoundedSoOldCellsBecomeNovelAgain() {
        // Visit 33 distinct cells; the first one falls out of the 32 entry ring buffer.
        for (int i = 0; i < 33; i++) {
            assertTrue(ActivityPatterns.isGenuineMovement(player, at(i * 4.0, 64, 0), 0, GRACE));
        }
        assertTrue(ActivityPatterns.isGenuineMovement(player, at(0, 64, 0), 10_000, GRACE),
                "evicted cell should be treated as novel again");
        // A recent cell is still remembered.
        assertFalse(ActivityPatterns.isGenuineMovement(player, at(32 * 4.0, 64, 0), 20_000, GRACE));
    }

    @Test
    void negativeCoordinatesMapToDistinctCells() {
        assertTrue(ActivityPatterns.isGenuineMovement(player, at(-1, 64, -1), 0, GRACE));
        assertTrue(ActivityPatterns.isGenuineMovement(player, at(1, 64, 1), 0, GRACE));
    }

    @Test
    void playersAreTrackedIndependently() {
        UUID other = UUID.randomUUID();
        try {
            ActivityPatterns.isGenuineMovement(player, at(0, 64, 0), 0, GRACE);
            ActivityPatterns.isGenuineMovement(player, at(8, 64, 0), 0, GRACE);
            assertFalse(ActivityPatterns.isGenuineMovement(player, at(0, 64, 0), 5_000, GRACE));

            assertTrue(ActivityPatterns.isGenuineMovement(other, at(0, 64, 0), 5_000, GRACE));
        } finally {
            ActivityPatterns.forget(other);
        }
    }

    @Test
    void forgetClearsMovementHistory() {
        ActivityPatterns.isGenuineMovement(player, at(0, 64, 0), 0, GRACE);
        ActivityPatterns.isGenuineMovement(player, at(8, 64, 0), 0, GRACE);
        assertFalse(ActivityPatterns.isGenuineMovement(player, at(0, 64, 0), 5_000, GRACE));

        ActivityPatterns.forget(player);

        assertTrue(ActivityPatterns.isGenuineMovement(player, at(0, 64, 0), 6_000, GRACE));
    }

    // ---- input ----

    @Test
    void firstInputIsGenuine() {
        assertTrue(ActivityPatterns.isGenuineInput(player, 10f, 20f, 3));
    }

    @Test
    void identicalViewStopsCountingAtThreshold() {
        // streak 0 on first sight, then 1, 2 count; 3 reaches the threshold.
        assertTrue(ActivityPatterns.isGenuineInput(player, 10f, 20f, 3));
        assertTrue(ActivityPatterns.isGenuineInput(player, 10f, 20f, 3));
        assertTrue(ActivityPatterns.isGenuineInput(player, 10f, 20f, 3));
        assertFalse(ActivityPatterns.isGenuineInput(player, 10f, 20f, 3));
        assertFalse(ActivityPatterns.isGenuineInput(player, 10f, 20f, 3));
    }

    @Test
    void changingViewResetsStreak() {
        for (int i = 0; i < 6; i++) {
            ActivityPatterns.isGenuineInput(player, 10f, 20f, 3);
        }
        assertFalse(ActivityPatterns.isGenuineInput(player, 10f, 20f, 3));

        assertTrue(ActivityPatterns.isGenuineInput(player, 10.001f, 20f, 3));
        assertTrue(ActivityPatterns.isGenuineInput(player, 10.001f, 20f, 3));
    }

    @Test
    void pitchChangeAloneResetsStreak() {
        for (int i = 0; i < 6; i++) {
            ActivityPatterns.isGenuineInput(player, 10f, 20f, 3);
        }
        assertTrue(ActivityPatterns.isGenuineInput(player, 10f, 20.5f, 3));
    }

    @Test
    void thresholdOfOneRejectsAnyRepeat() {
        assertTrue(ActivityPatterns.isGenuineInput(player, 1f, 2f, 1));
        assertFalse(ActivityPatterns.isGenuineInput(player, 1f, 2f, 1));
    }

    @Test
    void inputPlayersAreTrackedIndependently() {
        UUID other = UUID.randomUUID();
        try {
            for (int i = 0; i < 6; i++) {
                ActivityPatterns.isGenuineInput(player, 5f, 5f, 3);
            }
            assertFalse(ActivityPatterns.isGenuineInput(player, 5f, 5f, 3));
            assertTrue(ActivityPatterns.isGenuineInput(other, 5f, 5f, 3));
        } finally {
            ActivityPatterns.forget(other);
        }
    }

    @Test
    void forgetClearsInputStreak() {
        for (int i = 0; i < 6; i++) {
            ActivityPatterns.isGenuineInput(player, 5f, 5f, 3);
        }
        ActivityPatterns.forget(player);
        assertTrue(ActivityPatterns.isGenuineInput(player, 5f, 5f, 3));
    }
}
