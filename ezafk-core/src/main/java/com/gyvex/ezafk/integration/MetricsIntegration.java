package com.gyvex.ezafk.integration;

import com.gyvex.ezafk.EzAfk;
import com.gyvex.ezafk.bootstrap.Registry;
import com.gyvex.ezafk.manager.AfkZoneManager;
import com.gyvex.ezafk.manager.IntegrationManager;
import com.gyvex.ezafk.state.AfkState;
import org.bstats.bukkit.Metrics;
import org.bstats.charts.AdvancedPie;
import org.bstats.charts.SimplePie;
import org.bstats.charts.SingleLineChart;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;

public class MetricsIntegration extends Integration {
    private Metrics metrics;

    private void setupMetrics() {
        this.metrics = new Metrics(Registry.get().getPlugin(), 22316);
        // The "tab" integration is also set up without TAB (it has a fallback), so ask the server instead.
        this.metrics.addCustomChart(new SingleLineChart("tab_integration_count", () -> Bukkit.getPluginManager().isPluginEnabled("TAB") ? 1 : 0));
        this.metrics.addCustomChart(new SingleLineChart("worldguard_integration_count", () -> IntegrationManager.hasIntegration("worldguard") ? 1 : 0));
        this.metrics.addCustomChart(new SingleLineChart("afk_players", () -> AfkState.afkPlayers.size()));
        this.metrics.addCustomChart(new SimplePie("storage_type",
                () -> UsageStats.storageType(config().getString("storage.type"))));
        this.metrics.addCustomChart(new SimplePie("language",
                () -> UsageStats.language(config().getString("messages.language"))));
        this.metrics.addCustomChart(new SimplePie("zones_enabled",
                () -> String.valueOf(!AfkZoneManager.getZones().isEmpty())));
        this.metrics.addCustomChart(new AdvancedPie("zone_reward_types",
                () -> UsageStats.rewardTypes(AfkZoneManager.getZones())));
        this.metrics.addCustomChart(new AdvancedPie("anti_bypass_toggles",
                () -> UsageStats.enabled(config()::getBoolean, "afk.anti.", "infinite-waterflow",
                        "infinite-vehicle", "bubble-column", "repetitive-movement", "repetitive-input")));
        this.metrics.addCustomChart(new AdvancedPie("optional_features",
                () -> UsageStats.enabled(config()::getBoolean, "", "afk.ignore-sleeping",
                        "afk.hologram.enabled", "discord.webhook.enabled", "kick.enabled", "economy.enabled")));
    }

    private static FileConfiguration config() {
        return Registry.get().getPlugin().getConfig();
    }

    public Metrics getMetrics() {
        return this.metrics;
    }

    @Override
    public void load() {
        try {
            this.setupMetrics();
            this.isSetup = true;
        } catch (IllegalStateException | NoClassDefFoundError ex) {
            Registry.get().getLogger().warning("bStats Metrics unavailable or not relocated; skipping metrics setup in this environment.");
            this.metrics = null;
            this.isSetup = false;
        }
    }

    @Override
    public void unload() {
        if (metrics != null) {
            metrics.shutdown();
        }
    }
}
