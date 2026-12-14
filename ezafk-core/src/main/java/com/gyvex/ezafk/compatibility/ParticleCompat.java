package com.gyvex.ezafk.compatibility;

import org.bukkit.Particle;

public class ParticleCompat {
    /** Modern name -> legacy (pre-1.20.5) name, for particles that were renamed. */
    private static final java.util.Map<String, String> LEGACY_ALIASES = java.util.Map.ofEntries(
            java.util.Map.entry("HAPPY_VILLAGER", "VILLAGER_HAPPY"),
            java.util.Map.entry("ANGRY_VILLAGER", "VILLAGER_ANGRY"),
            java.util.Map.entry("ENCHANT", "ENCHANTMENT_TABLE"),
            java.util.Map.entry("SMOKE", "SMOKE_NORMAL"),
            java.util.Map.entry("LARGE_SMOKE", "SMOKE_LARGE"),
            java.util.Map.entry("TOTEM_OF_UNDYING", "TOTEM"),
            java.util.Map.entry("DRIPPING_WATER", "DRIP_WATER"),
            java.util.Map.entry("DRIPPING_LAVA", "DRIP_LAVA"),
            java.util.Map.entry("FIREWORK", "FIREWORKS_SPARK"),
            java.util.Map.entry("POOF", "EXPLOSION_NORMAL"),
            java.util.Map.entry("EXPLOSION", "EXPLOSION_LARGE"),
            java.util.Map.entry("EXPLOSION_EMITTER", "EXPLOSION_HUGE"),
            java.util.Map.entry("WITCH", "SPELL_WITCH"),
            java.util.Map.entry("SPLASH", "WATER_SPLASH"),
            java.util.Map.entry("BUBBLE", "WATER_BUBBLE"),
            java.util.Map.entry("UNDERWATER", "SUSPENDED"),
            java.util.Map.entry("ELDER_GUARDIAN", "MOB_APPEARANCE"));

    /**
     * Resolves a particle by name, trying the legacy alias when the modern name is unknown.
     *
     * @return the particle, or {@code null} when it does not exist on this server version
     */
    public static Particle resolve(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        String upper = name.trim().toUpperCase(java.util.Locale.ROOT);
        try {
            return Particle.valueOf(upper);
        } catch (IllegalArgumentException e) {
            String legacy = LEGACY_ALIASES.get(upper);
            if (legacy == null) {
                // Allow admins to use a legacy name on a modern server too.
                for (java.util.Map.Entry<String, String> entry : LEGACY_ALIASES.entrySet()) {
                    if (entry.getValue().equals(upper)) {
                        legacy = entry.getKey();
                        break;
                    }
                }
            }
            if (legacy == null) {
                return null;
            }
            try {
                return Particle.valueOf(legacy);
            } catch (IllegalArgumentException e2) {
                return null;
            }
        }
    }

    public static Particle getHappyVillager() {
        try {
            return Particle.valueOf("HAPPY_VILLAGER");
        } catch (IllegalArgumentException e) {
            try {
                return Enum.valueOf(Particle.class, "VILLAGER_HAPPY");
            } catch (IllegalArgumentException e2) {
                return null;
            }
        }
    }

    public static Particle getBlock() {
        try {
            return Particle.valueOf("BLOCK");
        } catch (IllegalArgumentException e) {
            try {
                return Enum.valueOf(Particle.class, "BLOCK_CRACK");
            } catch (IllegalArgumentException e2) {
                return null;
            }
        }
    }

    public static Particle getCherryLeaves() {
        try {
            return Particle.valueOf("CHERRY_LEAVES");
        } catch (IllegalArgumentException e) {
            return null; // not available in older versions
        }
    }

    public static Particle getSmoke() {
        try {
            return Particle.valueOf("SMOKE");
        } catch (IllegalArgumentException e) {
            try {
                return Enum.valueOf(Particle.class, "SMOKE_NORMAL");
            } catch (IllegalArgumentException e2) {
                return null;
            }
        }
    }
}
