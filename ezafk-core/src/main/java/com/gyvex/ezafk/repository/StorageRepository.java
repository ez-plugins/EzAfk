package com.gyvex.ezafk.repository;

import java.util.Map;
import java.util.UUID;

/**
 * StorageRepository: abstraction for storing AFK-related persistent data.
 */
public interface StorageRepository {
    void init() throws Exception;
    Map<UUID, Long> loadAll();
    void savePlayerAfkTime(UUID player, long seconds);
    void deletePlayer(UUID player);
    long getPlayerAfkTime(UUID player);
    /** Returns the stored AFK particle effect id for the player, or {@code null} when none was chosen. */
    String getPlayerParticle(UUID player);
    /** Persists the player's selected AFK particle effect id. */
    void savePlayerParticle(UUID player, String effectId);
    void saveAll() throws Exception;
    void shutdown();
}
