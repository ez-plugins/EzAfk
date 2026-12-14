package com.gyvex.ezafk.listener;

import com.gyvex.ezafk.EzAfk;
import com.gyvex.ezafk.manager.AfkZoneManager;
import com.gyvex.ezafk.manager.MessageManager;
import com.gyvex.ezafk.state.AfkActivationMode;
import com.gyvex.ezafk.state.AfkReason;
import com.gyvex.ezafk.state.ActivityPatterns;
import com.gyvex.ezafk.state.AfkState;
import com.gyvex.ezafk.state.LastActiveState;
import com.gyvex.ezafk.zone.Zone;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Levelled;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class MoveListener implements Listener {
    private final EzAfk plugin;
    private static final long SETTINGS_TTL_NANOS = 2_000_000_000L;

    private static final Set<UUID> vehicleBypassHandled = ConcurrentHashMap.newKeySet();
    private static final Set<UUID> infiniteWaterFlowHandled = ConcurrentHashMap.newKeySet();
    private static final Set<UUID> bubbleColumnHandled = ConcurrentHashMap.newKeySet();
    /** Tracks the AFK zone name each player was in after their last position change. */
    private static final Map<UUID, String> playerZoneCache = new ConcurrentHashMap<>();

    /** Snapshot of the anti-bypass config so the hot move path avoids repeated config lookups. */
    private static final class Settings {
        final boolean antiVehicle;
        final boolean antiWater;
        final boolean antiBubble;
        final boolean flagOnly;
        final boolean repetitiveMovement;
        final long repetitiveGraceMs;

        Settings(EzAfk plugin) {
            antiVehicle = plugin.getConfig().getBoolean("afk.anti.infinite-vehicle");
            antiWater = plugin.getConfig().getBoolean("afk.anti.infinite-waterflow");
            antiBubble = plugin.getConfig().getBoolean("afk.anti.bubble-column");
            flagOnly = plugin.getConfig().getBoolean("afk.anti.flag-only");
            repetitiveMovement = plugin.getConfig().getBoolean("afk.anti.repetitive-movement");
            repetitiveGraceMs = Math.max(1L, plugin.getConfig().getLong("afk.anti.repetitive-movement-grace", 30L)) * 1000L;
        }
    }

    private volatile Settings settings;
    private volatile long settingsLoadedAt;

    private Settings settings() {
        long now = System.nanoTime();
        Settings current = settings;
        if (current == null || now - settingsLoadedAt > SETTINGS_TTL_NANOS) {
            current = new Settings(plugin);
            settings = current;
            settingsLoadedAt = now;
        }
        return current;
    }

    public MoveListener(EzAfk plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        UUID playerId = player.getUniqueId();

        Settings cfg = settings();
        boolean antiVehicle = cfg.antiVehicle;
        boolean flagOnly = cfg.flagOnly;

        if (antiVehicle && player.isInsideVehicle()) {
            if (flagOnly) {
                if (vehicleBypassHandled.add(playerId)) {
                    markBypass(player, AfkReason.ANTI_VEHICLE,
                            "Vehicle movement detected at " + formatLocation(player.getLocation()));
                }
            } else {
                if (vehicleBypassHandled.add(playerId)) {
                    MessageManager.sendMessage(player, "anti.vehicle",
                            "&cYou cannot AFK while inside a vehicle.");
                }
                if (player.isInsideVehicle()) {
                    player.leaveVehicle();
                }
            }
            return;
        }

        boolean antiInfiniteWaterFlow = cfg.antiWater;

        if (antiInfiniteWaterFlow && isInInfiniteWaterFlow(player)) {
            if (flagOnly) {
                if (infiniteWaterFlowHandled.add(playerId)) {
                    markBypass(player, AfkReason.ANTI_INFINITE_WATER,
                            "Water flow detected at " + formatLocation(player.getLocation()));
                }
            } else {
                if (infiniteWaterFlowHandled.add(playerId)) {
                    MessageManager.sendMessage(player, "anti.infinite-waterflow",
                            "&cYou cannot use water flow to avoid AFK detection.");
                }
            }
            return;
        }

        boolean antiBubbleColumn = cfg.antiBubble;

        if (antiBubbleColumn && isInBubbleColumn(player)) {
            if (flagOnly) {
                if (bubbleColumnHandled.add(playerId)) {
                    markBypass(player, AfkReason.ANTI_BUBBLE_COLUMN,
                            "Bubble column detected at " + formatLocation(player.getLocation()));
                }
            } else {
                if (bubbleColumnHandled.add(playerId)) {
                    MessageManager.sendMessage(player, "anti.bubble-column",
                            "&cYou cannot use bubble columns to avoid AFK detection.");
                }
            }
            return;
        }

        if (!hasMeaningfulPositionChange(event)) {
            // Ignore orientation-only updates so AFK detection only reacts to real movement.
            return;
        }

        checkZoneTransition(player);
        vehicleBypassHandled.remove(playerId);
        infiniteWaterFlowHandled.remove(playerId);
        bubbleColumnHandled.remove(playerId);

        // Back-and-forth walking, circling or being shuffled around known cells is not activity.
        if (cfg.repetitiveMovement && event.getTo() != null
                && !ActivityPatterns.isGenuineMovement(playerId, event.getTo(), System.currentTimeMillis(), cfg.repetitiveGraceMs)) {
            return;
        }

        LastActiveState.update(player);

        if (AfkState.isAfk(playerId)) {
            AfkState.disable(this.plugin, player);
        }
    }

    private void checkZoneTransition(Player player) {
        Zone current = AfkZoneManager.getZoneForPlayer(player);
        String currentName = current == null ? null : current.name;
        UUID playerId = player.getUniqueId();
        String previousName = playerZoneCache.get(playerId);

        if (currentName == null && previousName == null) return;
        if (currentName != null && currentName.equals(previousName)) return;

        if (currentName != null) {
            // Entered a zone (or moved from one zone directly into another)
            Map<String, String> ph = new HashMap<>();
            ph.put("zone", currentName);
            MessageManager.sendMessage(player, "afkzone.enter",
                    "&aYou have entered the AFK zone &e%zone%&a.", ph);
            playerZoneCache.put(playerId, currentName);
        } else {
            // Exited a zone
            Map<String, String> ph = new HashMap<>();
            ph.put("zone", previousName);
            MessageManager.sendMessage(player, "afkzone.exit",
                    "&7You have left the AFK zone &e%zone%&7.", ph);
            playerZoneCache.remove(playerId);
        }
    }

    /** Called by {@link PlayerQuitListener} to clean up cached zone state. */
    public static void clearZoneState(UUID playerId) {
        playerZoneCache.remove(playerId);
        vehicleBypassHandled.remove(playerId);
        infiniteWaterFlowHandled.remove(playerId);
        bubbleColumnHandled.remove(playerId);
        ActivityPatterns.forget(playerId);
    }

    private void markBypass(Player player, AfkReason reason, String detail) {
        AfkState.markAfk(this.plugin, player, reason, detail, AfkActivationMode.SILENT);
    }

    private String formatLocation(Location location) {
        if (location.getWorld() == null) {
            return String.format("(%.1f, %.1f, %.1f)",
                    location.getX(), location.getY(), location.getZ());
        }

        return String.format("%s (%.1f, %.1f, %.1f)",
                location.getWorld().getName(),
                location.getX(),
                location.getY(),
                location.getZ());
    }

    private boolean hasMeaningfulPositionChange(PlayerMoveEvent event) {
        Location from = event.getFrom();
        Location to = event.getTo();

        if (to == null) {
            return false;
        }

        if (from.getWorld() != to.getWorld()) {
            return true;
        }

        double dx = to.getX() - from.getX();
        double dy = to.getY() - from.getY();
        double dz = to.getZ() - from.getZ();

        double distanceSquared = dx * dx + dy * dy + dz * dz;

        return distanceSquared > 1.0E-4;
    }

    private boolean isInInfiniteWaterFlow(Player player) {
        Block feetBlock = player.getLocation().getBlock();
        Block bodyBlock = feetBlock.getRelative(BlockFace.UP);

        return isFlowingWaterThatPushes(feetBlock) || isFlowingWaterThatPushes(bodyBlock);
    }

    private boolean isFlowingWaterThatPushes(Block block) {
        if (block.getType() != Material.WATER) {
            return false;
        }

        Block below = block.getRelative(BlockFace.DOWN);
        if (below.getType() == Material.BUBBLE_COLUMN) {
            return false;
        }

        BlockData blockData = block.getBlockData();
        if (!(blockData instanceof Levelled)) {
            return false;
        }
        Levelled levelled = (Levelled) blockData;

        int level = levelled.getLevel();

        if (level == 0) {
            // Still source water; normal swimming is allowed.
            return false;
        }

        // Falling water (maximum level) should only flag if there is space to fall into.
        if (level >= levelled.getMaximumLevel()) {
            return below.isPassable();
        }

        for (BlockFace face : new BlockFace[]{BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST}) {
            Block relative = block.getRelative(face);

            if (relative.isPassable() && relative.getType() != Material.WATER) {
                return true;
            }

            if (relative.getType() == Material.WATER && relative.getBlockData() instanceof Levelled) {
                Levelled adjacentLevelled = (Levelled) relative.getBlockData();
                if (adjacentLevelled.getLevel() > level) {
                    return true;
                }
            }
        }

        return false;
    }

    boolean isInBubbleColumn(Player player) {
        Block feet = player.getLocation().getBlock();
        Block body = feet.getRelative(BlockFace.UP);
        Block below = feet.getRelative(BlockFace.DOWN);

        return feet.getType() == Material.BUBBLE_COLUMN
                || body.getType() == Material.BUBBLE_COLUMN
                || below.getType() == Material.BUBBLE_COLUMN;
    }
}
