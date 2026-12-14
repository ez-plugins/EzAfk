package com.gyvex.ezafk.particle;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Immutable description of one selectable AFK particle effect, as defined in {@code particles.yml}.
 *
 * <p>This class is intentionally free of Bukkit types so it can be unit tested without a server.</p>
 */
public final class ParticleEffect {

    /** Reserved particle type that replays the original (pre-3.2) AFK animation. */
    public static final String TYPE_CLASSIC = "CLASSIC";
    /** Reserved particle type that spawns nothing (lets players opt out of particles). */
    public static final String TYPE_NONE = "NONE";
    /** Id of the built-in effect that reproduces the legacy behaviour. */
    public static final String CLASSIC_ID = "classic";

    private final String id;
    private final String displayName;
    private final List<String> description;
    private final String particleType;
    private final String permission;
    private final int priority;
    private final String icon;
    private final int count;
    private final double spread;
    private final double speed;
    private final double yOffset;

    public ParticleEffect(String id, String displayName, List<String> description, String particleType,
                          String permission, int priority, String icon, int count, double spread,
                          double speed, double yOffset) {
        this.id = Objects.requireNonNull(id, "id").toLowerCase(Locale.ROOT);
        this.displayName = displayName == null || displayName.isEmpty() ? this.id : displayName;
        this.description = description == null ? List.of() : List.copyOf(description);
        this.particleType = Objects.requireNonNull(particleType, "particleType").trim().toUpperCase(Locale.ROOT);
        this.permission = permission == null ? "" : permission.trim();
        this.priority = priority;
        this.icon = icon == null || icon.isBlank() ? "NETHER_STAR" : icon.trim();
        this.count = Math.max(1, Math.min(500, count));
        this.spread = Math.max(0.0, spread);
        this.speed = Math.max(0.0, speed);
        this.yOffset = yOffset;
    }

    /** The built-in effect that reproduces the original AFK animation. */
    public static ParticleEffect classic() {
        return new ParticleEffect(CLASSIC_ID, "&aClassic",
                List.of("&7The original AFK animation."), TYPE_CLASSIC, "", 100, "OAK_LOG", 20, 1.0, 0.1, 0.0);
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public List<String> getDescription() {
        return Collections.unmodifiableList(description);
    }

    public String getParticleType() {
        return particleType;
    }

    /** Permission node required to use this effect; empty means everyone may use it. */
    public String getPermission() {
        return permission;
    }

    /** Higher priority effects are listed first in the GUI. */
    public int getPriority() {
        return priority;
    }

    public String getIcon() {
        return icon;
    }

    public int getCount() {
        return count;
    }

    public double getSpread() {
        return spread;
    }

    public double getSpeed() {
        return speed;
    }

    public double getYOffset() {
        return yOffset;
    }

    public boolean isClassic() {
        return TYPE_CLASSIC.equals(particleType);
    }

    public boolean isNone() {
        return TYPE_NONE.equals(particleType);
    }

    public boolean requiresPermission() {
        return !permission.isEmpty();
    }
}
