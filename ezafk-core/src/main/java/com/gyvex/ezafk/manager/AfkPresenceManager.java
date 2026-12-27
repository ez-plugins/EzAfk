package com.gyvex.ezafk.manager;

import com.gyvex.ezafk.EzAfk;
import com.gyvex.ezafk.compatibility.display.HologramCompat;
import com.gyvex.ezafk.compatibility.platform.PlatformDetector;
import com.gyvex.ezafk.integration.DiscordNotifier;
import com.gyvex.ezafk.integration.LuckPermsIntegration;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Optional side effects of being AFK: sleeping, hologram, LuckPerms context and Discord. */
public class AfkPresenceManager {
    private final EzAfk plugin;
    private final DiscordNotifier discord = new DiscordNotifier();
    private final Map<UUID, Runnable> holograms = new HashMap<>();
    private final Set<UUID> sleepIgnored = new HashSet<>();

    public AfkPresenceManager(EzAfk plugin) {
        this.plugin = plugin;
    }

    /** @param visible false for silent flags, which must not reveal anything to players */
    public void onAfk(Player player, boolean visible) {
        updateContext(player);
        if (!visible) return;

        if (plugin.getConfig().getBoolean("afk.ignore-sleeping", false) && !player.isSleepingIgnored()) {
            player.setSleepingIgnored(true);
            sleepIgnored.add(player.getUniqueId());
        }
        showHologram(player);
        notifyDiscord("afk", player);
    }

    public void onReturn(Player player, boolean visible) {
        updateContext(player);
        clear(player);
        if (visible) notifyDiscord("return", player);
    }

    public void onKick(Player player) {
        notifyDiscord("kick", player);
    }

    /** Undoes everything applied to the player's entity. Safe to call repeatedly. */
    public void clear(Player player) {
        removeHologram(player.getUniqueId());
        if (sleepIgnored.remove(player.getUniqueId())) {
            player.setSleepingIgnored(false);
        }
    }

    public void removeHologram(UUID playerId) {
        Runnable remove = holograms.remove(playerId);
        if (remove != null) remove.run();
    }

    public void shutdown() {
        new HashSet<>(holograms.keySet()).forEach(this::removeHologram);
        for (UUID playerId : sleepIgnored) {
            Player player = plugin.getServer().getPlayer(playerId);
            if (player != null) player.setSleepingIgnored(false);
        }
        sleepIgnored.clear();
    }

    private void showHologram(Player player) {
        if (!plugin.getConfig().getBoolean("afk.hologram.enabled", false)) return;
        // Folia needs region-aware entity handling, which this does not do yet.
        if (PlatformDetector.isFolia() || !HologramCompat.isSupported()) return;
        // Never give away hidden players.
        if (player.getGameMode() == GameMode.SPECTATOR || player.hasMetadata("vanished")
                || player.hasPotionEffect(PotionEffectType.INVISIBILITY)) return;

        removeHologram(player.getUniqueId());
        holograms.put(player.getUniqueId(),
                HologramCompat.show(player, plugin.getConfig().getString("afk.hologram.text", "&7AFK")));
    }

    private void updateContext(Player player) {
        if (IntegrationManager.hasIntegration("luckperms")
                && IntegrationManager.getIntegration("luckperms") instanceof LuckPermsIntegration luckPerms) {
            luckPerms.update(player);
        }
    }

    private void notifyDiscord(String event, Player player) {
        if (!plugin.getConfig().getBoolean("discord.webhook.enabled", false)) return;
        String url = plugin.getConfig().getString("discord.webhook.url", "");
        String template = plugin.getConfig().getString("discord.webhook.messages." + event, "");
        if (url == null || url.isBlank() || template == null || template.isBlank()) return;
        discord.send(url, template.replace("%player%", ChatColor.stripColor(player.getName())));
    }
}
