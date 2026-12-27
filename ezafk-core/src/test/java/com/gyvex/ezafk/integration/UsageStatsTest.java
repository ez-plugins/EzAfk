package com.gyvex.ezafk.integration;

import org.junit.jupiter.api.Test;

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
    void listsOnlyEnabledToggles() {
        assertEquals(Map.of("b", 1), UsageStats.enabled("x.b"::equals, "x.", "a", "b"));
    }
}
