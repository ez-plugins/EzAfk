package com.gyvex.ezafk.integration;

import com.gyvex.ezafk.zone.RewardEntry;
import com.gyvex.ezafk.zone.Zone;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

/** Turns configuration into anonymous bStats values. Unknown input is bucketed, never sent verbatim. */
final class UsageStats {
    private static final Set<String> STORAGE_TYPES = Set.of("yaml", "sqlite", "mysql");
    private static final Set<String> LANGUAGES = Set.of("en", "es", "nl", "ru", "zh", "ja", "de");
    private static final Set<String> REWARD_TYPES = Set.of("economy", "command", "item");

    private UsageStats() {}

    static String storageType(String configured) {
        return bucket(configured, "yaml", STORAGE_TYPES);
    }

    static String language(String configured) {
        return bucket(configured, "en", LANGUAGES);
    }

    static Map<String, Integer> rewardTypes(List<Zone> zones) {
        Map<String, Integer> counts = new HashMap<>();
        for (Zone zone : zones) {
            if (!zone.rewardEnabled) continue;
            for (RewardEntry entry : zone.effectiveRewards()) {
                counts.merge(bucket(entry.type(), "economy", REWARD_TYPES), 1, Integer::sum);
            }
        }
        return counts;
    }

    static Map<String, Integer> enabled(Predicate<String> isEnabled, String prefix, String... keys) {
        Map<String, Integer> result = new HashMap<>();
        for (String key : keys) {
            if (isEnabled.test(prefix + key)) result.put(key, 1);
        }
        return result;
    }

    private static String bucket(String value, String fallback, Set<String> known) {
        if (value == null) return fallback;
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        return known.contains(normalized) ? normalized : "other";
    }
}
