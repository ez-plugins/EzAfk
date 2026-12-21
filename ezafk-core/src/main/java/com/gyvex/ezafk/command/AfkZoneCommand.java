package com.gyvex.ezafk.command;

import com.gyvex.ezafk.EzAfk;
import com.gyvex.ezafk.bootstrap.Registry;
import com.gyvex.ezafk.manager.AfkZoneManager;
import com.gyvex.ezafk.manager.MessageManager;
import com.gyvex.ezafk.util.CommandUtil;
import org.bukkit.Bukkit;
import com.gyvex.ezafk.zone.ZoneCache;
import com.gyvex.ezafk.integration.WorldEditIntegration;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AfkZoneCommand {
    private final EzAfk plugin;
    
    public AfkZoneCommand(EzAfk plugin) {
        this.plugin = plugin;
    }

    public void handleAfkZone(CommandSender sender, String[] args) {
        if (args.length < 2) {
            MessageManager.sendMessage(sender, "command.usage", "&cUsage: /afkzone <list|add|remove> [name]");
            return;
        }

        String action = args[1].toLowerCase(Locale.ROOT);

        switch (action) {
            case "list":
                if (!CommandUtil.checkPermission(sender, "ezafk.zone.list", "command.usage", "&cYou don't have permission.")) return;
                List<?> rawList = Registry.get().getZonesConfig().getMapList("regions");
                if (rawList == null || rawList.isEmpty()) {
                    MessageManager.sendMessage(sender, "afkzone.list.empty", "&eNo AFK zones configured.");
                    return;
                }
                MessageManager.sendMessage(sender, "afkzone.list.header", "&6AFK Zones:");
                for (Object o : rawList) {
                    if (!(o instanceof java.util.Map)) continue;
                    @SuppressWarnings("unchecked")
                    java.util.Map<Object, Object> map = (java.util.Map<Object, Object>) o;
                    String name = String.valueOf(map.getOrDefault("name", "<unnamed>"));
                    String world = String.valueOf(map.getOrDefault("world", ""));
                    String coords = String.format("%s,%s,%s - %s,%s,%s",
                            map.getOrDefault("x1", ""), map.getOrDefault("y1", ""), map.getOrDefault("z1", ""),
                            map.getOrDefault("x2", ""), map.getOrDefault("y2", ""), map.getOrDefault("z2", "")
                    );
                    MessageManager.sendMessage(sender, "afkzone.list.entry", "&e%name% &7(%world%): &f%coords%", Map.of("name", name, "world", world, "coords", coords));
                }
                return;
            case "players":
                if (!CommandUtil.checkPermission(sender, "ezafk.zone.list", "command.usage", "&cYou don't have permission.")) return;
                java.util.List<com.gyvex.ezafk.zone.Zone> loadedZones = AfkZoneManager.getZones();
                if (loadedZones == null || loadedZones.isEmpty()) {
                    // Try to (re)load zones from configuration in case they were not loaded yet
                    try {
                        AfkZoneManager.load(plugin);
                    } catch (Exception ignored) {}
                    loadedZones = AfkZoneManager.getZones();
                }
                if (loadedZones == null || loadedZones.isEmpty()) {
                    // Fallback: if still empty, enumerate configured regions so command shows something useful
                    List<?> regionsList = Registry.get().getZonesConfig().getMapList("regions");
                    if (regionsList == null || regionsList.isEmpty()) {
                        MessageManager.sendMessage(sender, "afkzone.list.empty", "&eNo AFK zones configured.");
                        return;
                    }
                    java.util.Map<String, java.util.List<String>> playersByZoneCfg = new java.util.LinkedHashMap<>();
                    for (Object o : regionsList) {
                        if (!(o instanceof java.util.Map)) continue;
                        @SuppressWarnings("unchecked")
                        java.util.Map<Object, Object> map = (java.util.Map<Object, Object>) o;
                        String zoneName = String.valueOf(map.getOrDefault("name", "<unnamed>"));
                        playersByZoneCfg.put(zoneName, new java.util.ArrayList<>());
                    }
                    MessageManager.sendMessage(sender, "afkzone.players.header", "&6Players in AFK Zones:");
                    for (java.util.Map.Entry<String, java.util.List<String>> e : playersByZoneCfg.entrySet()) {
                        String zn = e.getKey();
                        MessageManager.sendMessage(sender, "afkzone.players.entry", "&e%name%: &f%players%", java.util.Map.of("name", zn, "players", "<none>"));
                    }
                    return;
                }
                java.util.Map<String, java.util.List<String>> playersByZone = new java.util.LinkedHashMap<>();
                for (com.gyvex.ezafk.zone.Zone z : loadedZones) {
                    String zoneName = z.name == null || z.name.isEmpty() ? "<unnamed>" : z.name;
                    playersByZone.put(zoneName, new java.util.ArrayList<>());
                }
                for (org.bukkit.entity.Player online : org.bukkit.Bukkit.getOnlinePlayers()) {
                    com.gyvex.ezafk.zone.Zone z = AfkZoneManager.getZoneForPlayer(online);
                    if (z != null) {
                        String zn = z.name == null || z.name.isEmpty() ? "<unnamed>" : z.name;
                        playersByZone.computeIfAbsent(zn, k -> new java.util.ArrayList<>()).add(online.getName());
                    }
                }
                MessageManager.sendMessage(sender, "afkzone.players.header", "&6Players in AFK Zones:");
                for (java.util.Map.Entry<String, java.util.List<String>> e : playersByZone.entrySet()) {
                    String zn = e.getKey();
                    java.util.List<String> listPlayers = e.getValue();
                    String playersStr = listPlayers.isEmpty() ? "<none>" : String.join(", ", listPlayers);
                    MessageManager.sendMessage(sender, "afkzone.players.entry", "&e%name%: &f%players%", java.util.Map.of("name", zn, "players", playersStr));
                }
                return;
            case "add":
                if (!CommandUtil.checkPermission(sender, "ezafk.zone.manage", "command.usage", "&cYou don't have permission.")) return;
                if (!(sender instanceof Player)) {
                    MessageManager.sendMessage(sender, "afkzone.add.player-only", "&cOnly players can create AFK zones.");
                    return;
                }
                if (args.length != 3 && args.length != 9) {
                    MessageManager.sendMessage(sender, "command.usage", "&cUsage: /afk zone add <name> [x1 y1 z1 x2 y2 z2]");
                    return;
                }
                String name = args[2];
                Player p = (Player) sender;
                if (Registry.get().getZonesConfig().getMapList("regions").stream()
                        .anyMatch(existing -> name.equalsIgnoreCase(String.valueOf(existing.get("name"))))) {
                    MessageManager.sendMessage(sender, "afkzone.add.duplicate", "&cA zone with that name already exists.");
                    return;
                }
                java.util.Map<String, Object> region = new java.util.HashMap<>();
                region.put("name", name);

                // Attempt to use WorldEdit region selection if available, else fall back to stored pos1/pos2, else require explicit coordinates
                org.bukkit.Location minLoc = null;
                org.bukkit.Location maxLoc = null;
                boolean usedSelection = false;
                org.bukkit.Location[] sel = args.length == 3
                        ? WorldEditIntegration.getSelectionLocations(plugin, p) : null;
                if (sel != null && sel.length == 2) {
                    minLoc = sel[0];
                    maxLoc = sel[1];
                    usedSelection = true;
                }
                if (!usedSelection) {
                    // Check for stored pos1/pos2
                    java.util.UUID pu = p.getUniqueId();
                    org.bukkit.Location p1 = ZoneCache.zonePos1.get(pu);
                    org.bukkit.Location p2 = ZoneCache.zonePos2.get(pu);
                    if (args.length >= 9) {
                        try {
                            double ax1 = Double.parseDouble(args[3]);
                            double ay1 = Double.parseDouble(args[4]);
                            double az1 = Double.parseDouble(args[5]);
                            double ax2 = Double.parseDouble(args[6]);
                            double ay2 = Double.parseDouble(args[7]);
                            double az2 = Double.parseDouble(args[8]);
                            if (!Double.isFinite(ax1) || !Double.isFinite(ay1) || !Double.isFinite(az1)
                                    || !Double.isFinite(ax2) || !Double.isFinite(ay2) || !Double.isFinite(az2)) {
                                throw new NumberFormatException();
                            }
                            minLoc = new org.bukkit.Location(p.getWorld(), Math.min(ax1, ax2), Math.min(ay1, ay2), Math.min(az1, az2));
                            maxLoc = new org.bukkit.Location(p.getWorld(), Math.max(ax1, ax2), Math.max(ay1, ay2), Math.max(az1, az2));
                        } catch (NumberFormatException ex) {
                            MessageManager.sendMessage(sender, "afkzone.add.coords-invalid", "&cInvalid coordinates provided. Use numbers.");
                            return;
                        }
                    } else if (p1 != null && p2 != null) {
                        if (p1.getWorld() == null || !p1.getWorld().equals(p2.getWorld())) {
                            MessageManager.sendMessage(sender, "afkzone.add.world-mismatch", "&cBoth positions must be in the same world.");
                            return;
                        }
                        minLoc = new org.bukkit.Location(p1.getWorld(), Math.min(p1.getX(), p2.getX()), Math.min(p1.getY(), p2.getY()), Math.min(p1.getZ(), p2.getZ()));
                        maxLoc = new org.bukkit.Location(p1.getWorld(), Math.max(p1.getX(), p2.getX()), Math.max(p1.getY(), p2.getY()), Math.max(p1.getZ(), p2.getZ()));
                    } else {
                        MessageManager.sendMessage(sender, "afkzone.add.selection-missing", "&cNo WorldEdit selection found - please select a region or provide explicit coordinates, or set pos1/pos2.");
                        return;
                    }
                }

                region.put("world", minLoc.getWorld().getName());
                region.put("x1", minLoc.getX());
                region.put("y1", minLoc.getY());
                region.put("z1", minLoc.getZ());
                region.put("x2", maxLoc.getX());
                region.put("y2", maxLoc.getY());
                region.put("z2", maxLoc.getZ());

                List<?> rawRegions = Registry.get().getZonesConfig().getMapList("regions");
                java.util.List<java.util.Map<String, Object>> regions;
                if (rawRegions == null) {
                    regions = new java.util.ArrayList<>();
                } else {
                    regions = new java.util.ArrayList<>();
                    for (Object o : rawRegions) {
                        if (!(o instanceof java.util.Map)) continue;
                        @SuppressWarnings("unchecked")
                        java.util.Map<String, Object> m = (java.util.Map<String, Object>) o;
                        regions.add(m);
                    }
                }
                regions.add(region);
                Registry.get().getZonesConfig().set("regions", regions);
                Registry.get().getZonesConfig().set("enabled", true);
                Registry.get().saveZonesConfig();
                Registry.get().reloadZonesConfig();
                AfkZoneManager.load(plugin);
                // clear stored pos1/pos2 for this player if present
                ZoneCache.clearPositions(p.getUniqueId());
                MessageManager.sendMessage(sender, "afkzone.add.success", "&aAFK zone %name% added at your location.", Map.of("name", name));
                return;
            case "remove":
                if (!CommandUtil.checkPermission(sender, "ezafk.zone.manage", "command.usage", "&cYou don't have permission.")) return;
                if (args.length < 3) {
                    MessageManager.sendMessage(sender, "command.usage", "&cUsage: /afkzone remove <name>");
                    return;
                }
                String removeName = args[2];
                List<?> rawCurrent = Registry.get().getZonesConfig().getMapList("regions");
                java.util.List<java.util.Map<String, Object>> current = new java.util.ArrayList<>();
                if (rawCurrent != null) {
                    for (Object o : rawCurrent) {
                        if (!(o instanceof java.util.Map)) continue;
                        @SuppressWarnings("unchecked")
                        java.util.Map<String, Object> m = (java.util.Map<String, Object>) o;
                        current.add(m);
                    }
                }
                boolean removed = false;
                java.util.Iterator<java.util.Map<String, Object>> it = current.iterator();
                while (it.hasNext()) {
                    java.util.Map<String, Object> m = it.next();
                    Object n = m.get("name");
                    if (n != null && removeName.equalsIgnoreCase(n.toString())) {
                        it.remove();
                        removed = true;
                        break;
                    }
                }
                if (!removed) {
                    MessageManager.sendMessage(sender, "afkzone.remove.notfound", "&cAFK zone '%name%' not found.", Map.of("name", removeName));
                    return;
                }
                Registry.get().getZonesConfig().set("regions", current);
                Registry.get().saveZonesConfig();
                Registry.get().reloadZonesConfig();
                AfkZoneManager.load(Registry.get().getPlugin());
                MessageManager.sendMessage(sender, "afkzone.remove.success", "&aAFK zone '%name%' removed.", Map.of("name", removeName));
                return;
            case "pos1":
                if (!CommandUtil.checkPermission(sender, "ezafk.zone.manage", "command.usage", "&cYou don't have permission.")) return;
                if (!(sender instanceof Player)) {
                    MessageManager.sendMessage(sender, "afkzone.add.player-only", "&cOnly players can set positions.");
                    return;
                }
                Player pp1 = (Player) sender;
                ZoneCache.zonePos1.put(pp1.getUniqueId(), pp1.getLocation());
                ZoneCache.zonePos1Time.put(pp1.getUniqueId(), System.currentTimeMillis());
                MessageManager.sendMessage(sender, "afkzone.add.pos1.set", "&aPosition 1 set.");
                return;
            case "pos2":
                if (!CommandUtil.checkPermission(sender, "ezafk.zone.manage", "command.usage", "&cYou don't have permission.")) return;
                if (!(sender instanceof Player)) {
                    MessageManager.sendMessage(sender, "afkzone.add.player-only", "&cOnly players can set positions.");
                    return;
                }
                Player pp2 = (Player) sender;
                ZoneCache.zonePos2.put(pp2.getUniqueId(), pp2.getLocation());
                ZoneCache.zonePos2Time.put(pp2.getUniqueId(), System.currentTimeMillis());
                MessageManager.sendMessage(sender, "afkzone.add.pos2.set", "&aPosition 2 set.");
                return;
            case "clearpos":
                // /afk zone clearpos [player]
                if (args.length >= 3) {
                    if (!CommandUtil.checkPermission(sender, "ezafk.zone.manage", "command.usage", "&cYou don't have permission.")) return;
                    Player target = Bukkit.getPlayer(args[2]);
                    if (target == null) {
                        MessageManager.sendMessage(sender, "command.player-not-found", "&cPlayer not found.");
                        return;
                    }
                    ZoneCache.clearPositions(target.getUniqueId());
                    MessageManager.sendMessage(sender, "afkzone.add.pos-cleared-target", "&aCleared stored positions for %player%.", Map.of("player", target.getName()));
                    return;
                } else {
                    if (!(sender instanceof Player)) {
                        MessageManager.sendMessage(sender, "afkzone.add.player-only", "&cOnly players can clear their own stored positions.");
                        return;
                    }
                    Player self = (Player) sender;
                    ZoneCache.clearPositions(self.getUniqueId());
                    MessageManager.sendMessage(sender, "afkzone.add.pos-cleared-self", "&aCleared your stored positions.");
                    return;
                }
            case "reset":
                if (!CommandUtil.checkPermission(sender, "ezafk.zone.manage", "command.usage", "&cYou don't have permission.")) return;
                if (args.length < 3) {
                    MessageManager.sendMessage(sender, "command.usage", "&cUsage: /afkzone reset <player> [zone]");
                    return;
                }
                Player target = Bukkit.getPlayer(args[2]);
                if (target == null) {
                    MessageManager.sendMessage(sender, "command.player-not-found", "&cPlayer not found.");
                    return;
                }
                if (args.length >= 4) {
                    String zoneName = args[3];
                    com.gyvex.ezafk.manager.AfkZoneRewardManager.resetPlayerCountForZone(target.getUniqueId(), zoneName);
                    MessageManager.sendMessage(sender, "afkzone.reset.zone.success", "&aReset reward counts for %player% in zone %zone%.", Map.of("player", target.getName(), "zone", zoneName));
                } else {
                    com.gyvex.ezafk.manager.AfkZoneRewardManager.resetPlayerCounts(target.getUniqueId());
                    MessageManager.sendMessage(sender, "afkzone.reset.success", "&aReset reward counts for %player%.", Map.of("player", target.getName()));
                }
                return;
            default:
                MessageManager.sendMessage(sender, "command.usage", "&cUsage: /afkzone <list|add|remove> [name]");
                return;
        }
    }
}
