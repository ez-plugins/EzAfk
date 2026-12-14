package com.gyvex.ezafk.particle;

import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * Immutable, priority-ordered set of {@link ParticleEffect}s parsed from {@code particles.yml}.
 */
public final class ParticleCatalog {

    /** Highest priority first; ties are broken alphabetically by id so ordering is stable. */
    static final Comparator<ParticleEffect> ORDER = Comparator
            .comparingInt(ParticleEffect::getPriority).reversed()
            .thenComparing(ParticleEffect::getId);

    private final Map<String, ParticleEffect> byId;

    private ParticleCatalog(List<ParticleEffect> effects) {
        List<ParticleEffect> sorted = new ArrayList<>(effects);
        sorted.sort(ORDER);
        Map<String, ParticleEffect> map = new LinkedHashMap<>();
        for (ParticleEffect effect : sorted) {
            map.putIfAbsent(effect.getId(), effect);
        }
        this.byId = Collections.unmodifiableMap(map);
    }

    /** A catalog containing only the built-in classic effect (legacy behaviour). */
    public static ParticleCatalog defaults() {
        return new ParticleCatalog(List.of(ParticleEffect.classic()));
    }

    /**
     * Parses the {@code effects} section of {@code particles.yml}. Invalid entries are skipped with a
     * warning; if nothing valid remains the classic effect is used so existing behaviour is preserved.
     */
    public static ParticleCatalog fromConfig(ConfigurationSection root, Logger logger) {
        List<ParticleEffect> parsed = new ArrayList<>();
        ConfigurationSection effects = root == null ? null : root.getConfigurationSection("effects");

        if (effects != null) {
            for (String key : effects.getKeys(false)) {
                ConfigurationSection section = effects.getConfigurationSection(key);
                if (section == null) {
                    warn(logger, "particles.yml: effect '" + key + "' is not a section; skipping.");
                    continue;
                }
                String type = section.getString("particle");
                if (type == null || type.isBlank()) {
                    warn(logger, "particles.yml: effect '" + key + "' has no 'particle' type; skipping.");
                    continue;
                }
                String id = key.toLowerCase(Locale.ROOT);
                boolean duplicate = parsed.stream().anyMatch(e -> e.getId().equals(id));
                if (duplicate) {
                    warn(logger, "particles.yml: duplicate effect id '" + id + "'; skipping.");
                    continue;
                }
                parsed.add(new ParticleEffect(
                        id,
                        section.getString("display-name", id),
                        section.getStringList("description"),
                        type,
                        section.getString("permission", ""),
                        section.getInt("priority", 0),
                        section.getString("icon", "NETHER_STAR"),
                        section.getInt("count", 20),
                        section.getDouble("spread", 1.0),
                        section.getDouble("speed", 0.1),
                        section.getDouble("y-offset", 0.0)));
            }
        }

        if (parsed.isEmpty()) {
            return defaults();
        }
        return new ParticleCatalog(parsed);
    }

    private static void warn(Logger logger, String message) {
        if (logger != null) {
            logger.warning(message);
        }
    }

    /** Effects ordered for display: highest priority first. */
    public List<ParticleEffect> getEffects() {
        return List.copyOf(byId.values());
    }

    public Optional<ParticleEffect> get(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(byId.get(id.toLowerCase(Locale.ROOT)));
    }

    public boolean contains(String id) {
        return get(id).isPresent();
    }

    public int size() {
        return byId.size();
    }
}
