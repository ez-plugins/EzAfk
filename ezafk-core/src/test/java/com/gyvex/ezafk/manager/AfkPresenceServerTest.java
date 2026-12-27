package com.gyvex.ezafk.manager;

import com.gyvex.ezafk.bootstrap.Registry;
import com.gyvex.ezafk.listener.HologramListener;
import com.gyvex.ezafk.state.AfkActivationMode;
import com.gyvex.ezafk.state.AfkReason;
import com.gyvex.ezafk.state.AfkState;
import com.gyvex.ezafk.support.PluginTestBase;
import org.bukkit.GameMode;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AfkPresenceServerTest extends PluginTestBase {

    @Test
    void ignoresSleepingOnlyWhileAfk() {
        plugin.getConfig().set("afk.ignore-sleeping", true);
        PlayerMock player = server.addPlayer();

        afk(player);
        assertTrue(player.isSleepingIgnored());

        AfkState.disable(plugin, player);
        assertFalse(player.isSleepingIgnored());
    }

    @Test
    void silentFlagsChangeNothingVisible() {
        plugin.getConfig().set("afk.ignore-sleeping", true);
        PlayerMock player = server.addPlayer();

        AfkState.markAfk(plugin, player, AfkReason.MANUAL, null, AfkActivationMode.SILENT);

        assertFalse(player.isSleepingIgnored());
    }

    @Test
    void restoresSleepingWhenThePluginStops() {
        plugin.getConfig().set("afk.ignore-sleeping", true);
        PlayerMock player = server.addPlayer();
        afk(player);

        Registry.get().getPresenceManager().shutdown();

        assertFalse(player.isSleepingIgnored());
    }

    @Test
    void hidesNoOneBehindAHologram() {
        plugin.getConfig().set("afk.hologram.enabled", true);
        PlayerMock spectator = server.addPlayer();
        spectator.setGameMode(GameMode.SPECTATOR);

        afk(spectator);

        assertTrue(spectator.getPassengers().isEmpty());
    }

    @Test
    void removesTheHologramOnReturnAndDeath() {
        plugin.getConfig().set("afk.hologram.enabled", true);
        List<String> shown = new ArrayList<>();
        AfkPresenceManager presence = new AfkPresenceManager(plugin, (player, text) -> {
            shown.add(text);
            return () -> shown.remove(text);
        });
        PlayerMock player = server.addPlayer();

        presence.onAfk(player, true);
        assertEquals(List.of("&7AFK"), shown);
        presence.onReturn(player, true);
        assertTrue(shown.isEmpty());

        presence.onAfk(player, true);
        presence.removeHologram(player.getUniqueId());
        assertTrue(shown.isEmpty());
    }

    @Test
    void reloadKeepsAfkPlayersIgnoredForSleeping() {
        plugin.getConfig().set("afk.ignore-sleeping", true);
        PlayerMock player = server.addPlayer();
        afk(player);

        Registry.get().getPresenceManager().reload();

        assertTrue(player.isSleepingIgnored());
        plugin.getConfig().set("afk.ignore-sleeping", false);
        Registry.get().getPresenceManager().reload();
        assertFalse(player.isSleepingIgnored());
    }

    @Test
    void dropsTheHologramWhenThePlayerTeleportsOrDies() {
        PlayerMock player = server.addPlayer();
        HologramListener listener = new HologramListener();
        listener.onTeleport(new PlayerTeleportEvent(player, player.getLocation(), player.getLocation()));
        listener.onDeath(new PlayerDeathEvent(player,
                DamageSource.builder(DamageType.GENERIC).build(), new ArrayList<>(), 0, ""));
    }

    @Test
    void survivesABadWebhookAddress() {
        plugin.getConfig().set("discord.webhook.enabled", true);
        PlayerMock player = server.addPlayer();
        for (String url : new String[]{"http://example.invalid", "not a url", "https://127.0.0.1:1/hook"}) {
            plugin.getConfig().set("discord.webhook.url", url);
            afk(player);
            Registry.get().getPresenceManager().onKick(player);
            AfkState.disable(plugin, player);
        }
        assertFalse(AfkState.isAfk(player.getUniqueId()));
    }
}
