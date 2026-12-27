package com.gyvex.ezafk.manager;

import com.gyvex.ezafk.EzAfk;
import com.gyvex.ezafk.bootstrap.Registry;
import com.gyvex.ezafk.state.AfkState;
import com.gyvex.ezafk.manager.MessageManager;
import com.gyvex.ezafk.integration.Integration;
import com.gyvex.ezafk.integration.EconomyIntegration;
import com.gyvex.ezafk.integration.ezcountdown.EzCountdownIntegration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import com.gyvex.ezafk.zone.RewardEntry;
import com.gyvex.ezafk.zone.RewardRules;
import com.gyvex.ezafk.zone.Zone;

import java.net.InetSocketAddress;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Level;

public final class AfkZoneRewardManager {
    private static final Map<UUID, Map<String, RewardState>> states = new HashMap<>();

    private static final Set<UUID> ipNotified = new HashSet<>();

    private AfkZoneRewardManager() {}

    public static void processRewards() {
        EzAfk plugin = Registry.get().getPlugin();
        if (plugin == null) return;

        long now = System.currentTimeMillis();

        // Players that are no longer AFK must not keep a zone countdown or state.
        for (UUID trackedId : new HashSet<>(states.keySet())) {
            if (!AfkState.afkPlayers.contains(trackedId)) {
                stopAllZoneCountdowns(trackedId);
            }
        }

        for (UUID playerId : new HashSet<>(AfkState.afkPlayers)) {
            Player player = Bukkit.getPlayer(playerId);
            if (player == null) continue;

            Zone zone = AfkZoneManager.getZoneForPlayer(player);
            if (zone == null || !zone.rewardEnabled || zone.rewardIntervalSeconds <= 0
                    || (zone.rewards.isEmpty() && zone.rewardAmount <= 0.0)) {
                // Player left the zone (or rewards are off here): stop every countdown and drop all state.
                stopAllZoneCountdowns(playerId);
                continue;
            }

            Map<String, RewardState> playerStates = states.computeIfAbsent(playerId, k -> new HashMap<>());
            // Moved from another zone into this one: drop the old zone's countdown/state.
            for (String otherZone : new HashSet<>(playerStates.keySet())) {
                if (!otherZone.equals(zone.name)) {
                    playerStates.remove(otherZone);
                    stopZoneCountdownByName(playerId, otherZone);
                }
            }
            RewardState rs = playerStates.get(zone.name);

            if (rs == null) {
                String ip = addressOf(player);
                if (isIpLimitReached(zone, ip)) {
                    if (ipNotified.add(playerId)) {
                        Map<String, String> ph = new HashMap<>();
                        ph.put("zone", zone.name);
                        MessageManager.sendMessage(player, "afkzone.reward.ip-limit",
                                "&cToo many players from your connection are already earning rewards in %zone%.", ph);
                    }
                    continue;
                }
                rs = new RewardState(now + zone.rewardIntervalSeconds * 1000L, 0, 0, 0L);
                rs.ip = ip;
                playerStates.put(zone.name, rs);
                // Start initial countdown to first reward
                startZoneCountdown(player, zone);
                continue; // first interval scheduled
            }

            if (now < rs.nextScheduled) {
                continue; // not yet
            }

            // If a per-player limit is configured, check cooldown and reset if expired
            if (zone.rewardLimit > 0) {
                if (rs.limitCooldownUntil > now) {
                    // still in cooldown, notify player and schedule next check
                    long remainingMs = rs.limitCooldownUntil - now;
                    String timeStr = formatDurationMillis(remainingMs);
                    try {
                        Map<String, String> ph = new HashMap<>();
                        ph.put("reward_limit", String.valueOf(zone.rewardLimit));
                        ph.put("reward_name", zone.name == null ? "" : zone.name);
                        ph.put("time_remaining", timeStr);
                        MessageManager.sendMessage(player, "afkzone.reward.limit.cooldown", "&cYou already reached the %reward_limit% for %reward_name%, come back in %time_remaining%.", ph);
                    } catch (Throwable ignored) {}
                    rs.nextScheduled = now + Math.max(1000L, zone.rewardIntervalSeconds * 1000L);
                    continue;
                } else {
                    // cooldown expired - reset count
                    if (rs.grantCount >= zone.rewardLimit) {
                        rs.grantCount = 0;
                        rs.limitCooldownUntil = 0L;
                    }
                }
            }

            long intervalMs = Math.max(1L, zone.rewardIntervalSeconds) * 1000L;
            long elapsed = now - rs.nextScheduled;
            long intervalsPassed = 1 + (elapsed / intervalMs);

            int toGrant = (int) Math.min(intervalsPassed, Integer.MAX_VALUE);
            if (zone.rewardMaxStack > 0) {
                // cap by max stack
                toGrant = Math.min(toGrant, Math.max(0, zone.rewardMaxStack - rs.stackCount));
            }
            // cap by per-player limit if configured
            if (zone.rewardLimit > 0) {
                int remaining = Math.max(0, zone.rewardLimit - rs.grantCount);
                toGrant = Math.min(toGrant, remaining);
            }

            if (toGrant <= 0) {
                // nothing to grant (stack full or limit reached)
                if (zone.rewardLimit > 0 && rs.grantCount >= zone.rewardLimit) {
                    // set cooldown if configured
                    if (zone.rewardLimitCooldownSeconds > 0) {
                        rs.limitCooldownUntil = now + zone.rewardLimitCooldownSeconds * 1000L;
                    }
                    // notify player
                    try {
                        Map<String, String> ph = new HashMap<>();
                        ph.put("reward_limit", String.valueOf(zone.rewardLimit));
                        ph.put("reward_name", zone.name == null ? "" : zone.name);
                        ph.put("time_remaining", formatDurationMillis(Math.max(0, rs.limitCooldownUntil - now)));
                        MessageManager.sendMessage(player, "afkzone.reward.limit.reached", "&cYou already reached the %reward_limit% for %reward_name%, come back in %time_remaining%.", ph);
                    } catch (Throwable ignored) {}
                }
                rs.nextScheduled = now + intervalMs; // schedule next check
                continue;
            }

            GrantResult result = grantRewards(plugin, player, zone, toGrant);
            boolean grantSuccess = result.success();
            String grantFailReason = result.failReason();

            if (grantSuccess) {
                rs.stackCount += toGrant;
                rs.grantCount += toGrant;
                rs.nextScheduled = now + intervalMs;

                // Track session stats
                ZoneRewardStatsManager.recordGrant(playerId, zone.name, toGrant, result.economyAmount());

                // If grant count reached limit, start cooldown and notify
                if (zone.rewardLimit > 0 && rs.grantCount >= zone.rewardLimit) {
                    if (zone.rewardLimitCooldownSeconds > 0) {
                        rs.limitCooldownUntil = now + zone.rewardLimitCooldownSeconds * 1000L;
                    }
                    try {
                        Map<String, String> ph = new HashMap<>();
                        ph.put("reward_limit", String.valueOf(zone.rewardLimit));
                        ph.put("reward_name", zone.name == null ? "" : zone.name);
                        ph.put("time_remaining", formatDurationMillis(Math.max(0, rs.limitCooldownUntil - now)));
                        MessageManager.sendMessage(player, "afkzone.reward.limit.reached", "&cYou already reached the %reward_limit% for %reward_name%, come back in %time_remaining%.", ph);
                    } catch (Throwable ignored) {}
                }

                // Restart EzCountdown zone reward countdown so the player sees
                // the timer to their NEXT reward in real time.
                startZoneCountdown(player, zone);

            } else {
                rs.nextScheduled = now + intervalMs; // schedule next attempt
                // If the player is an operator, notify them about the failure to aid debugging
                try {
                    if (player.isOp()) {
                        Map<String, String> ph = new HashMap<>();
                        ph.put("zone", zone.name == null ? "" : zone.name);
                        ph.put("reason", grantFailReason == null ? "unknown" : grantFailReason);
                        MessageManager.sendMessage(player, "afkzone.reward.failed", "&cAFK zone reward failed for %zone%: %reason%", ph);
                    }
                } catch (Throwable ignored) {}
            }
        }
    }

    /** Rolls and pays every reward of the zone for {@code intervals} elapsed intervals. */
    private static GrantResult grantRewards(EzAfk plugin, Player player, Zone zone, int intervals) {
        double multiplier = RewardRules.multiplierFor(zone.multipliers, player::hasPermission);
        boolean attempted = false;
        boolean succeeded = false;
        boolean commandPaid = false;
        double economyTotal = 0.0;
        String failReason = null;

        for (RewardEntry entry : zone.effectiveRewards()) {
            int hits = RewardRules.rollHits(entry.chance(), intervals,
                    () -> ThreadLocalRandom.current().nextDouble());
            if (hits == 0) continue;
            attempted = true;
            switch (entry.type()) {
                case "economy" -> {
                    double total = entry.amount() * hits * multiplier;
                    String error = deposit(player, total);
                    if (error == null) {
                        economyTotal += total;
                        succeeded = true;
                    } else {
                        failReason = error;
                    }
                }
                case "command" -> {
                    if (runCommand(plugin, player, entry, hits, multiplier)) {
                        succeeded = true;
                        commandPaid = true;
                    }
                }
                case "item" -> {
                    int count = giveItems(plugin, player, entry, hits, multiplier);
                    if (count > 0) {
                        succeeded = true;
                        Map<String, String> ph = new HashMap<>();
                        ph.put("zone", zone.name);
                        ph.put("item", entry.itemMaterial());
                        ph.put("count", String.valueOf(count));
                        MessageManager.sendMessage(player, "afkzone.reward.granted.item",
                                "&aYou received %count%x %item% for staying AFK in %zone%.", ph);
                    }
                }
                default -> plugin.getLogger().log(Level.FINE, "Unknown reward type for AFK zone: " + entry.type());
            }
        }

        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("zone", zone.name);
        if (economyTotal > 0) {
            placeholders.put("amount", new DecimalFormat("0.##").format(economyTotal));
            MessageManager.sendMessage(player, "afkzone.reward.granted.economy",
                    "&aYou received %amount% for staying AFK in %zone%.", placeholders);
        }
        if (commandPaid) {
            MessageManager.sendMessage(player, "afkzone.reward.granted.command",
                    "&aYou received a command reward for staying AFK in %zone%.", placeholders);
        }
        // An interval where no chance roll hit still counts as used.
        return new GrantResult(succeeded || !attempted, economyTotal, failReason);
    }

    /** Returns null on success, otherwise the reason the deposit failed. */
    private static String deposit(Player player, double amount) {
        if (!IntegrationManager.hasIntegration("economy")
                || !(IntegrationManager.getIntegration("economy") instanceof EconomyIntegration integration)
                || integration.getEconomy() == null) {
            return "no-economy-provider";
        }
        try {
            net.milkbowl.vault.economy.EconomyResponse response = integration.getEconomy().depositPlayer(player, amount);
            return response.transactionSuccess() ? null : "transaction-failed: " + response.errorMessage;
        } catch (Throwable ex) {
            return "exception: " + ex.getClass().getSimpleName();
        }
    }

    private static boolean runCommand(EzAfk plugin, Player player, RewardEntry entry, int times, double multiplier) {
        if (entry.command() == null || entry.command().isBlank()) return false;
        String command = entry.command()
                .replace("%player%", player.getName())
                .replace("%amount%", String.valueOf(entry.amount() * multiplier));
        for (int i = 0; i < times; i++) {
            try {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
            } catch (Throwable ex) {
                plugin.getLogger().log(Level.FINE, "Failed to execute AFK zone command reward: " + command);
            }
        }
        return true;
    }

    /** Returns the number of items handed out, or 0 when the reward is misconfigured. */
    private static int giveItems(EzAfk plugin, Player player, RewardEntry entry, int times, double multiplier) {
        Material material = entry.itemMaterial() == null ? null : Material.matchMaterial(entry.itemMaterial());
        if (material == null) {
            plugin.getLogger().log(Level.FINE, "Invalid material for AFK zone item reward: " + entry.itemMaterial());
            return 0;
        }
        int total = (int) Math.max(1, Math.round(entry.itemAmount() * times * multiplier));
        try {
            int remaining = total;
            while (remaining > 0) {
                int size = Math.min(remaining, Math.max(1, material.getMaxStackSize()));
                for (ItemStack leftover : player.getInventory().addItem(new ItemStack(material, size)).values()) {
                    player.getWorld().dropItemNaturally(player.getLocation(), leftover);
                }
                remaining -= size;
            }
            return total;
        } catch (Throwable ex) {
            plugin.getLogger().log(Level.FINE, "Failed to grant AFK zone item reward: " + ex.getMessage());
            return 0;
        }
    }

    private static String addressOf(Player player) {
        InetSocketAddress address = player.getAddress();
        return address == null || address.getAddress() == null ? null : address.getAddress().getHostAddress();
    }

    private static boolean isIpLimitReached(Zone zone, String ip) {
        if (zone.rewardMaxPerIp <= 0 || ip == null) return false;
        long holders = states.values().stream()
                .map(byZone -> byZone.get(zone.name))
                .filter(state -> state != null && ip.equals(state.ip))
                .count();
        return holders >= zone.rewardMaxPerIp;
    }

    private record GrantResult(boolean success, double economyAmount, String failReason) {}

    /**
     * Starts (or restarts) the EzCountdown zone-reward countdown for the given
     * player/zone when EzCountdown is available and notification is configured.
     * Silently ignored when EzCountdown is not installed or notification is
     * disabled for the zone.
     */
    private static void startZoneCountdown(Player player, Zone zone) {
        if (!zone.notificationEnabled || zone.notificationDisplays.isEmpty()) return;
        if (!IntegrationManager.hasIntegration("ezcountdown")) return;
        try {
            Integration raw = IntegrationManager.getIntegration("ezcountdown");
            if (!(raw instanceof EzCountdownIntegration)) return;
            EzCountdownIntegration ezcd = (EzCountdownIntegration) raw;
            int duration = zone.notificationDuration > 0
                    ? zone.notificationDuration
                    : (int) Math.min(zone.rewardIntervalSeconds, Integer.MAX_VALUE);
            DecimalFormat df = new DecimalFormat("0.##");
            String amountStr = df.format(zone.rewardAmount);
            ezcd.sendZoneRewardCountdown(player, zone.name, zone.notificationMessage,
                    duration, zone.notificationDisplays, zone.name, amountStr);
        } catch (Throwable ignored) {}
    }

    /**
     * Stops the active EzCountdown zone-reward countdown for the given player/zone.
     * Silently ignored when EzCountdown is not installed.
     */
    private static void stopZoneCountdownByName(UUID playerId, String zoneName) {
        if (!IntegrationManager.hasIntegration("ezcountdown")) return;
        try {
            Integration raw = IntegrationManager.getIntegration("ezcountdown");
            if (!(raw instanceof EzCountdownIntegration)) return;
            ((EzCountdownIntegration) raw).removeZoneRewardCountdown(playerId, zoneName);
        } catch (Throwable ignored) {}
    }

    /**
     * Stops all countdowns and clears all tracked reward state for every player.
     * Called on /ezafk reload so state is rebuilt from the new zone configuration.
     */
    public static void reset() {
        for (UUID id : new HashSet<>(states.keySet())) {
            stopAllZoneCountdowns(id);
        }
        states.clear();
        ipNotified.clear();
    }


    /**
     * Stops all active EzCountdown zone-reward countdowns for the given player
     * (e.g. on player quit or global unAFK).
     */
    public static void stopAllZoneCountdowns(UUID playerId) {
        states.remove(playerId);
        if (!AfkState.afkPlayers.contains(playerId)) ipNotified.remove(playerId);
        if (!IntegrationManager.hasIntegration("ezcountdown")) return;
        try {
            Integration raw = IntegrationManager.getIntegration("ezcountdown");
            if (!(raw instanceof EzCountdownIntegration)) return;
            ((EzCountdownIntegration) raw).removeAllZoneCountdowns(playerId);
        } catch (Throwable ignored) {}
    }

    private static final class RewardState {
        long nextScheduled;
        int stackCount;
        int grantCount;
        long limitCooldownUntil;
        String ip;

        RewardState(long nextScheduled, int stackCount, int grantCount, long limitCooldownUntil) {
            this.nextScheduled = nextScheduled;
            this.stackCount = stackCount;
            this.grantCount = grantCount;
            this.limitCooldownUntil = limitCooldownUntil;
        }
    }

    public static void resetPlayerCounts(java.util.UUID playerId) {
        Map<String, RewardState> m = states.get(playerId);
        if (m != null) {
            for (RewardState rs : m.values()) {
                rs.grantCount = 0;
                rs.limitCooldownUntil = 0L;
            }
        }
    }

    public static void resetPlayerCountForZone(java.util.UUID playerId, String zoneName) {
        Map<String, RewardState> m = states.get(playerId);
        if (m != null) {
            RewardState rs = m.get(zoneName);
            if (rs != null) {
                rs.grantCount = 0;
                rs.limitCooldownUntil = 0L;
            }
        }
    }

    private static String formatDurationMillis(long ms) {
        if (ms <= 0) return "0s";
        long s = ms / 1000;
        long hours = s / 3600;
        long minutes = (s % 3600) / 60;
        long seconds = s % 60;
        if (hours > 0) return String.format("%dh %dm %ds", hours, minutes, seconds);
        if (minutes > 0) return String.format("%dm %ds", minutes, seconds);
        return String.format("%ds", seconds);
    }
}
