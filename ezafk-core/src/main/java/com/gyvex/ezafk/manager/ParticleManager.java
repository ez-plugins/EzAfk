package com.gyvex.ezafk.manager;

import com.gyvex.ezafk.particle.ParticleCatalog;
import com.gyvex.ezafk.particle.ParticleEffect;
import com.gyvex.ezafk.repository.StorageRepository;
import org.bukkit.configuration.ConfigurationSection;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.logging.Logger;

/**
 * Business logic for selectable AFK particle effects: which effects exist, which a player may use,
 * and which one is active for them. Persistence goes through the {@link StorageRepository}.
 */
public final class ParticleManager {

    /** Cache marker for "player has no stored choice", so storage is not queried repeatedly. */
    private static final String NO_CHOICE = "";

    private final Supplier<StorageRepository> storage;
    private final Logger logger;
    private final Map<UUID, String> choiceCache = new ConcurrentHashMap<>();

    private volatile ParticleCatalog catalog = ParticleCatalog.defaults();
    private volatile String defaultEffectId = ParticleEffect.CLASSIC_ID;
    private volatile boolean playerSelectable = true;

    public ParticleManager(Supplier<StorageRepository> storage, Logger logger) {
        this.storage = storage;
        this.logger = logger;
    }

    /**
     * (Re)loads the catalog and global settings. Cached player choices are dropped so changes to
     * {@code particles.yml} (and to storage) apply immediately.
     *
     * @param particlesConfig parsed {@code particles.yml}
     * @param defaultEffectId the global default effect ({@code afk.animation.default-particle})
     * @param playerSelectable whether players may pick their own effect
     */
    public void reload(ConfigurationSection particlesConfig, String defaultEffectId, boolean playerSelectable) {
        this.catalog = ParticleCatalog.fromConfig(particlesConfig, logger);
        this.defaultEffectId = defaultEffectId == null || defaultEffectId.isBlank()
                ? ParticleEffect.CLASSIC_ID : defaultEffectId.trim();
        this.playerSelectable = playerSelectable;
        this.choiceCache.clear();

        if (!catalog.contains(this.defaultEffectId) && logger != null) {
            logger.warning("Default AFK particle '" + this.defaultEffectId
                    + "' (afk.animation.default-particle) is not defined in particles.yml; falling back to '"
                    + ParticleEffect.CLASSIC_ID + "'.");
        }
    }

    public ParticleCatalog getCatalog() {
        return catalog;
    }

    public String getDefaultEffectId() {
        return defaultEffectId;
    }

    public boolean isPlayerSelectable() {
        return playerSelectable;
    }

    /** Effects in GUI order (highest priority first). */
    public List<ParticleEffect> getEffects() {
        return catalog.getEffects();
    }

    /** Whether the holder of the given permission check may use {@code effect}. */
    public static boolean canUse(Predicate<String> hasPermission, ParticleEffect effect) {
        return !effect.requiresPermission() || hasPermission.test(effect.getPermission());
    }

    /** The id the player explicitly selected, if any (may reference an effect they can no longer use). */
    public Optional<String> getSelectedId(UUID playerId) {
        if (playerId == null) {
            return Optional.empty();
        }
        String cached = choiceCache.computeIfAbsent(playerId, id -> {
            StorageRepository repository = storage.get();
            if (repository == null) {
                return NO_CHOICE;
            }
            try {
                String stored = repository.getPlayerParticle(id);
                return stored == null ? NO_CHOICE : stored;
            } catch (Exception e) {
                if (logger != null) {
                    logger.warning("Failed to read particle choice: " + e.getMessage());
                }
                return NO_CHOICE;
            }
        });
        return cached.isEmpty() ? Optional.empty() : Optional.of(cached);
    }

    /**
     * Resolves the effect to play for a player: their own choice when selection is enabled and
     * still permitted, otherwise the global default if permitted. Empty means no particles.
     */
    public Optional<ParticleEffect> resolveEffect(UUID playerId, Predicate<String> hasPermission) {
        if (playerSelectable) {
            Optional<ParticleEffect> chosen = getSelectedId(playerId)
                    .flatMap(catalog::get)
                    .filter(effect -> canUse(hasPermission, effect));
            if (chosen.isPresent()) {
                return chosen;
            }
        }
        return resolveDefault(hasPermission);
    }

    /** The effective effect when the player has no (usable) personal choice. */
    public Optional<ParticleEffect> resolveDefault(Predicate<String> hasPermission) {
        Optional<ParticleEffect> configured = catalog.get(defaultEffectId)
                .or(() -> catalog.get(ParticleEffect.CLASSIC_ID));
        return configured.filter(effect -> canUse(hasPermission, effect));
    }

    /**
     * Stores the player's selection if the effect exists and is permitted.
     *
     * @return {@code true} when the choice was accepted and persisted
     */
    public boolean select(UUID playerId, String effectId, Predicate<String> hasPermission) {
        if (playerId == null || !playerSelectable) {
            return false;
        }
        Optional<ParticleEffect> effect = catalog.get(effectId);
        if (effect.isEmpty() || !canUse(hasPermission, effect.get())) {
            return false;
        }
        choiceCache.put(playerId, effect.get().getId());
        StorageRepository repository = storage.get();
        if (repository != null) {
            try {
                repository.savePlayerParticle(playerId, effect.get().getId());
            } catch (Exception e) {
                if (logger != null) {
                    logger.warning("Failed to save particle choice: " + e.getMessage());
                }
            }
        }
        return true;
    }

    /** Drops cached state for a player (call on quit). */
    public void forget(UUID playerId) {
        if (playerId != null) {
            choiceCache.remove(playerId);
        }
    }
}
