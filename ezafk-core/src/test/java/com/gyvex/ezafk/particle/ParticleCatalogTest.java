package com.gyvex.ezafk.particle;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ParticleCatalogTest {

    private static final Logger LOG = Logger.getLogger("test");

    private static YamlConfiguration parse(String yaml) {
        YamlConfiguration config = new YamlConfiguration();
        try {
            config.loadFromString(yaml);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
        return config;
    }

    private static List<String> ids(ParticleCatalog catalog) {
        return catalog.getEffects().stream().map(ParticleEffect::getId).collect(Collectors.toList());
    }

    @Test
    void emptyConfigFallsBackToClassic() {
        ParticleCatalog catalog = ParticleCatalog.fromConfig(parse(""), LOG);
        assertEquals(List.of("classic"), ids(catalog));
        assertTrue(catalog.get("classic").orElseThrow().isClassic());
        assertFalse(catalog.get("classic").orElseThrow().requiresPermission());
    }

    @Test
    void nullConfigFallsBackToClassic() {
        assertEquals(List.of("classic"), ids(ParticleCatalog.fromConfig(null, LOG)));
    }

    @Test
    void sortsByPriorityDescendingThenId() {
        ParticleCatalog catalog = ParticleCatalog.fromConfig(parse(
                "effects:\n"
                + "  b: {particle: HEART, priority: 10}\n"
                + "  a: {particle: FLAME, priority: 10}\n"
                + "  top: {particle: NOTE, priority: 99}\n"
                + "  low: {particle: CLOUD}\n"), LOG);
        assertEquals(List.of("top", "a", "b", "low"), ids(catalog));
    }

    @Test
    void parsesFieldsAndAppliesDefaults() {
        ParticleCatalog catalog = ParticleCatalog.fromConfig(parse(
                "effects:\n"
                + "  Hearts:\n"
                + "    display-name: '&cHearts'\n"
                + "    description: ['&7line']\n"
                + "    particle: heart\n"
                + "    permission: ezafk.particle.hearts\n"
                + "    priority: 5\n"
                + "    icon: RED_DYE\n"
                + "    count: 7\n"), LOG);
        ParticleEffect e = catalog.get("HEARTS").orElseThrow();
        assertEquals("hearts", e.getId());
        assertEquals("&cHearts", e.getDisplayName());
        assertEquals(List.of("&7line"), e.getDescription());
        assertEquals("HEART", e.getParticleType());
        assertEquals("ezafk.particle.hearts", e.getPermission());
        assertTrue(e.requiresPermission());
        assertEquals(5, e.getPriority());
        assertEquals("RED_DYE", e.getIcon());
        assertEquals(7, e.getCount());
        assertEquals(1.0, e.getSpread());
        assertEquals(0.1, e.getSpeed());
    }

    @Test
    void skipsEntriesWithoutParticleAndClampsCount() {
        ParticleCatalog catalog = ParticleCatalog.fromConfig(parse(
                "effects:\n"
                + "  broken: {display-name: x}\n"
                + "  scalar: 5\n"
                + "  big: {particle: HEART, count: 99999}\n"), LOG);
        assertEquals(List.of("big"), ids(catalog));
        assertEquals(500, catalog.get("big").orElseThrow().getCount());
    }

    @Test
    void onlyInvalidEntriesFallBackToClassic() {
        ParticleCatalog catalog = ParticleCatalog.fromConfig(parse("effects:\n  broken: {display-name: x}\n"), LOG);
        assertEquals(List.of("classic"), ids(catalog));
    }

    @Test
    void shippedDefaultFileParses() throws Exception {
        File file = Path.of("src", "main", "resources", "particles.yml").toFile();
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        ParticleCatalog catalog = ParticleCatalog.fromConfig(config, LOG);
        assertEquals("classic", ids(catalog).get(0));
        assertTrue(catalog.size() > 2);
        assertTrue(catalog.get("none").orElseThrow().isNone());
        assertEquals("BARRIER", config.getString("gui.locked-material"));
    }
}
