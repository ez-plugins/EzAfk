package com.gyvex.ezafk.manager;

import com.gyvex.ezafk.bootstrap.Registry;
import com.gyvex.ezafk.support.PluginTestBase;
import com.gyvex.ezafk.zone.Zone;
import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.ServicePriority;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ZoneRewardServerTest extends PluginTestBase {

    private int count(PlayerMock player, Material material) {
        int total = 0;
        for (var stack : player.getInventory().getContents()) {
            if (stack != null && stack.getType() == material) total += stack.getAmount();
        }
        return total;
    }

    private List<String> captureCommands() {
        List<String> calls = new ArrayList<>();
        server.getCommandMap().register("test", new Command("capture") {
            @Override
            public boolean execute(CommandSender sender, String label, String[] args) {
                calls.add(String.join(" ", args));
                return true;
            }
        });
        return calls;
    }

    private List<Double> installEconomy(boolean succeed) {
        List<Double> deposits = new ArrayList<>();
        Economy economy = stub(Economy.class, (method, args) -> {
            if (method.equals("getName")) return "stub";
            if (!method.equals("depositPlayer")) return null;
            double amount = (double) args[1];
            deposits.add(amount);
            return new EconomyResponse(amount, amount,
                    succeed ? EconomyResponse.ResponseType.SUCCESS : EconomyResponse.ResponseType.FAILURE, "no");
        });
        server.getServicesManager().register(Economy.class, economy, MockBukkit.createMockPlugin("Vault"),
                ServicePriority.Normal);
        plugin.getConfig().set("economy.enabled", true);
        plugin.getConfig().set("economy.cost.enter.enabled", false);
        IntegrationManager.getIntegration("economy").load();
        return deposits;
    }

    @Test
    void paysEveryRewardInTheList() {
        List<String> commands = captureCommands();
        List<Double> deposits = installEconomy(true);
        writeZone("""
                enabled: true
                interval-seconds: 1
                rewards:
                  - type: economy
                    amount: 5
                  - type: command
                    amount: 2
                    command: "capture %player% %amount%"
                  - type: item
                    item:
                      material: DIAMOND
                      amount: 100
                  - type: command
                    chance: 0
                    command: "capture never"
                """);
        PlayerMock player = playerInZone();
        afk(player);

        payOneInterval();

        assertEquals(List.of(5.0), deposits);
        assertEquals(List.of(player.getName() + " 2.0"), commands);
        assertEquals(100, count(player, Material.DIAMOND));
    }

    @Test
    void appliesTheHighestPermissionMultiplier() {
        writeZone("""
                enabled: true
                interval-seconds: 1
                type: item
                item:
                  material: EMERALD
                  amount: 2
                multipliers:
                  - permission: test.vip
                    multiplier: 3
                """);
        PlayerMock player = playerInZone();
        player.addAttachment(plugin, "test.vip", true);
        afk(player);

        payOneInterval();

        assertEquals(6, count(player, Material.EMERALD));
    }

    @Test
    void limitsRewardedPlayersPerAddress() {
        writeZone("""
                enabled: true
                interval-seconds: 1
                max-per-ip: 1
                type: item
                item:
                  material: EMERALD
                """);
        InetSocketAddress shared = new InetSocketAddress("127.0.0.1", 25565);
        PlayerMock first = playerInZone();
        PlayerMock second = playerInZone();
        first.setAddress(shared);
        second.setAddress(shared);
        afk(first);
        afk(second);

        payOneInterval();

        assertEquals(1, count(first, Material.EMERALD) + count(second, Material.EMERALD));
    }

    @Test
    void failedOrMisconfiguredRewardsPayNothing() {
        List<Double> deposits = installEconomy(false);
        writeZone("""
                enabled: true
                interval-seconds: 1
                rewards:
                  - type: economy
                    amount: 5
                  - type: command
                  - type: item
                    item:
                      material: NOT_A_MATERIAL
                  - type: something
                """);
        PlayerMock player = playerInZone();
        player.setOp(true);
        afk(player);

        payOneInterval();

        assertEquals(List.of(5.0), deposits);
        assertEquals(0, ZoneRewardStatsManager.getTotalGrantsAllZones(player.getUniqueId()));
    }

    @Test
    void appliesGlobalDefaults() {
        writeZonesFile("""
                enabled: true
                defaults:
                  reward:
                    enabled: true
                    interval-seconds: 42
                    max-per-ip: 2
                    rewards:
                      - type: command
                        command: "capture shared"
                    multipliers:
                      - permission: test.vip
                        multiplier: 2
                    notification:
                      enabled: false
                regions:
                  - name: inherits
                    world: world
                  - name: overrides
                    world: world
                    reward:
                      type: item
                      item:
                        material: EMERALD
                """);
        Registry.get().reloadZonesConfig();
        AfkZoneManager.load(plugin);

        List<Zone> zones = AfkZoneManager.getZones();
        assertEquals(42, zones.get(0).rewardIntervalSeconds);
        assertEquals(2, zones.get(0).rewardMaxPerIp);
        assertEquals("command", zones.get(0).effectiveRewards().get(0).type());
        assertEquals(1, zones.get(0).multipliers.size());
        assertEquals("item", zones.get(1).effectiveRewards().get(0).type());
    }

    @Test
    void loadsZonesWhenThePluginStarts() {
        writeZone("enabled: true");
        server.getPluginManager().disablePlugin(plugin);
        AfkZoneManager.load(null);
        assertTrue(AfkZoneManager.getZones().isEmpty());

        server.getPluginManager().enablePlugin(plugin);

        assertEquals("pool", AfkZoneManager.getZones().get(0).name);
    }
}
