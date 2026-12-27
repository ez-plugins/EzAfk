package com.gyvex.ezafk.zone;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RewardRulesTest {
    @Test
    void parsesEntriesWithDefaults() {
        List<RewardEntry> entries = RewardRules.parseEntries(List.of(
                Map.of("amount", 5),
                Map.of("type", "Item", "chance", "2.5", "item", Map.of("material", "DIAMOND", "amount", 3)),
                "not a map"));

        assertEquals(new RewardEntry("economy", 100, 5, null, null, 1), entries.get(0));
        assertEquals(new RewardEntry("item", 2.5, 1, null, "DIAMOND", 3), entries.get(1));
        assertEquals(2, entries.size());
        assertTrue(RewardRules.parseEntries(null).isEmpty());
    }

    @Test
    void picksHighestMultiplierThePlayerHas() {
        List<PermissionMultiplier> multipliers = RewardRules.parseMultipliers(List.of(
                Map.of("permission", "vip", "multiplier", 1.5),
                Map.of("permission", "mvp", "multiplier", 2),
                Map.of("permission", "owner", "multiplier", 5),
                Map.of("permission", "broken", "multiplier", -1)));

        assertEquals(3, multipliers.size());
        assertEquals(2.0, RewardRules.multiplierFor(multipliers, p -> !p.equals("owner")));
        assertEquals(1.0, RewardRules.multiplierFor(multipliers, p -> false));
    }

    @Test
    void rollsChancePerInterval() {
        double[] rolls = {0.05, 0.50, 0.09};
        int[] next = {0};

        assertEquals(2, RewardRules.rollHits(10, 3, () -> rolls[next[0]++]));
        assertEquals(3, RewardRules.rollHits(100, 3, () -> 0.99));
        assertEquals(0, RewardRules.rollHits(0, 3, () -> 0.0));
    }
}
