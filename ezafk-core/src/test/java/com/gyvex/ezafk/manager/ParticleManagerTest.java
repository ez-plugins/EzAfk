package com.gyvex.ezafk.manager;

import com.gyvex.ezafk.repository.StorageRepository;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ParticleManagerTest {

    private static final String CONFIG =
            "effects:\n"
            + "  classic: {particle: CLASSIC, priority: 100}\n"
            + "  hearts: {particle: HEART, permission: p.hearts, priority: 50}\n"
            + "  flames: {particle: FLAME, permission: p.flames, priority: 40}\n";

    private final UUID player = UUID.randomUUID();
    private FakeStorage storage;
    private ParticleManager manager;

    @BeforeEach
    void setUp() throws Exception {
        storage = new FakeStorage();
        manager = new ParticleManager(() -> storage, Logger.getLogger("test"));
        reload("classic", true);
    }

    private void reload(String defaultId, boolean selectable) throws Exception {
        YamlConfiguration config = new YamlConfiguration();
        config.loadFromString(CONFIG);
        manager.reload(config, defaultId, selectable);
    }

    private static Predicate<String> perms(String... nodes) {
        Set<String> set = Set.of(nodes);
        return set::contains;
    }

    @Test
    void withoutCustomizationPlaysClassic() {
        assertEquals("classic", manager.resolveEffect(player, perms()).orElseThrow().getId());
    }

    @Test
    void selectRequiresPermission() {
        assertFalse(manager.select(player, "hearts", perms()));
        assertTrue(storage.choices.isEmpty());
        assertTrue(manager.select(player, "hearts", perms("p.hearts")));
        assertEquals("hearts", storage.choices.get(player));
    }

    @Test
    void selectRejectsUnknownEffect() {
        assertFalse(manager.select(player, "nope", perms("p.hearts")));
    }

    @Test
    void chosenEffectIsUsedWhilePermitted() {
        manager.select(player, "hearts", perms("p.hearts"));
        assertEquals("hearts", manager.resolveEffect(player, perms("p.hearts")).orElseThrow().getId());
        // permission revoked: falls back to the default
        assertEquals("classic", manager.resolveEffect(player, perms()).orElseThrow().getId());
    }

    @Test
    void choiceIsLoadedFromStorageAfterRestart() {
        storage.choices.put(player, "flames");
        assertEquals("flames", manager.resolveEffect(player, perms("p.flames")).orElseThrow().getId());
    }

    @Test
    void defaultEffectRequiresItsPermission() throws Exception {
        reload("hearts", true);
        assertTrue(manager.resolveEffect(player, perms()).isEmpty());
        assertEquals("hearts", manager.resolveEffect(player, perms("p.hearts")).orElseThrow().getId());
    }

    @Test
    void unknownDefaultFallsBackToClassic() throws Exception {
        reload("missing", true);
        assertEquals("classic", manager.resolveEffect(player, perms()).orElseThrow().getId());
    }

    @Test
    void selectionDisabledIgnoresPersonalChoice() throws Exception {
        storage.choices.put(player, "hearts");
        reload("classic", false);
        assertFalse(manager.select(player, "hearts", perms("p.hearts")));
        assertEquals("classic", manager.resolveEffect(player, perms("p.hearts")).orElseThrow().getId());
    }

    @Test
    void reloadAndForgetDropCachedChoices() throws Exception {
        storage.choices.put(player, "hearts");
        assertEquals("hearts", manager.getSelectedId(player).orElseThrow());
        storage.choices.put(player, "flames");
        assertEquals("hearts", manager.getSelectedId(player).orElseThrow()); // cached
        manager.forget(player);
        assertEquals("flames", manager.getSelectedId(player).orElseThrow());
        storage.choices.put(player, "hearts");
        reload("classic", true);
        assertEquals("hearts", manager.getSelectedId(player).orElseThrow());
    }

    @Test
    void canUseTreatsEmptyPermissionAsPublic() {
        assertTrue(ParticleManager.canUse(perms(), manager.getCatalog().get("classic").orElseThrow()));
        assertFalse(ParticleManager.canUse(perms(), manager.getCatalog().get("hearts").orElseThrow()));
    }

    private static final class FakeStorage implements StorageRepository {
        final Map<UUID, String> choices = new HashMap<>();

        @Override public void init() { }
        @Override public Map<UUID, Long> loadAll() { return Map.of(); }
        @Override public void savePlayerAfkTime(UUID player, long seconds) { }
        @Override public void deletePlayer(UUID player) { }
        @Override public long getPlayerAfkTime(UUID player) { return 0; }
        @Override public String getPlayerParticle(UUID player) { return choices.get(player); }
        @Override public void savePlayerParticle(UUID player, String effectId) { choices.put(player, effectId); }
        @Override public void saveAll() { }
        @Override public void shutdown() { }
    }
}
