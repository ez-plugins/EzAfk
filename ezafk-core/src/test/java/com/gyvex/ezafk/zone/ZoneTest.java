package com.gyvex.ezafk.zone;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ZoneTest {
    private final Zone zone = new Zone("test", "world", -2, 60, -3, 2, 65, 3,
            false, 60, 0, 1, "item", null, "DIAMOND", 1, 0, 0,
            false, List.of(), "", 0);

    @Test
    void includesBothCornerBlocks() {
        assertTrue(zone.containsBlock(-2, 60, -3));
        assertTrue(zone.containsBlock(2, 65, 3));
    }

    @Test
    void excludesAdjacentBlocks() {
        assertFalse(zone.containsBlock(-3, 60, -3));
        assertFalse(zone.containsBlock(2, 66, 3));
        assertFalse(zone.containsBlock(2, 65, 4));
    }
}
