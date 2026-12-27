package com.gyvex.ezafk.zone;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.DoubleSupplier;
import java.util.function.Predicate;

/** Server-independent parsing and maths for zone rewards. */
public final class RewardRules {
    private RewardRules() {}

    /** Parses a {@code rewards:} list. Entries that are not maps are skipped. */
    public static List<RewardEntry> parseEntries(Object raw) {
        List<RewardEntry> entries = new ArrayList<>();
        if (!(raw instanceof List<?> list)) return entries;
        for (Object element : list) {
            if (!(element instanceof Map<?, ?> map)) continue;
            String material = null;
            int itemAmount = 1;
            if (map.get("item") instanceof Map<?, ?> item) {
                material = text(item.get("material"));
                itemAmount = Math.max(1, (int) number(item.get("amount"), 1));
            }
            String type = map.get("type") == null ? "economy" : String.valueOf(map.get("type"));
            entries.add(new RewardEntry(type.toLowerCase(Locale.ROOT),
                    number(map.get("chance"), 100), number(map.get("amount"), 1),
                    text(map.get("command")), material, itemAmount));
        }
        return entries;
    }

    /** Parses a {@code multipliers:} list of {@code permission} / {@code multiplier} pairs. */
    public static List<PermissionMultiplier> parseMultipliers(Object raw) {
        List<PermissionMultiplier> multipliers = new ArrayList<>();
        if (!(raw instanceof List<?> list)) return multipliers;
        for (Object element : list) {
            if (!(element instanceof Map<?, ?> map)) continue;
            String permission = text(map.get("permission"));
            double multiplier = number(map.get("multiplier"), 0);
            if (permission != null && multiplier > 0) {
                multipliers.add(new PermissionMultiplier(permission, multiplier));
            }
        }
        return multipliers;
    }

    /** The highest multiplier the player qualifies for, or 1 when none applies. */
    public static double multiplierFor(List<PermissionMultiplier> multipliers, Predicate<String> hasPermission) {
        return multipliers.stream()
                .filter(m -> hasPermission.test(m.permission()))
                .mapToDouble(PermissionMultiplier::multiplier)
                .max()
                .orElse(1.0);
    }

    /** Rolls a percentage chance {@code trials} times; {@code random} returns values in [0, 1). */
    public static int rollHits(double chance, int trials, DoubleSupplier random) {
        if (chance >= 100) return Math.max(0, trials);
        int hits = 0;
        for (int i = 0; i < trials; i++) {
            if (random.getAsDouble() * 100 < chance) hits++;
        }
        return hits;
    }

    private static String text(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private static double number(Object value, double fallback) {
        if (value instanceof Number n) return n.doubleValue();
        if (value == null) return fallback;
        try {
            return Double.parseDouble(String.valueOf(value));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
