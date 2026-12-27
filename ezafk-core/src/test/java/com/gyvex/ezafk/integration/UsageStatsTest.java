package com.gyvex.ezafk.integration;

import com.gyvex.ezafk.zone.Zone;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UsageStatsTest {
    @Test
    void neverReportsUnknownValuesVerbatim() {
        assertEquals("mysql", UsageStats.storageType(" MySQL "));
        assertEquals("other", UsageStats.language("my-private-server"));
        assertEquals("en", UsageStats.language(null));
    }

    @Test
    void countsRewardTypesOfEnabledZones() {
        assertEquals(Map.of("item", 1), UsageStats.rewardTypes(List.of(zone(true), zone(false))));
    }

    private static Zone zone(boolean rewards) {
        return new Zone("a", "world", 0, 0, 0, 1, 1, 1, rewards, 60, 0, 1, "item", null, "DIAMOND", 1,
                0, 0, false, List.of(), "", 0);
    }

    @Test
    void listsOnlyEnabledToggles() {
        assertEquals(Map.of("b", 1), UsageStats.enabled("x.b"::equals, "x.", "a", "b"));
    }
}
