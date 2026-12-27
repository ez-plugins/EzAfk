package com.gyvex.ezafk.support;

import com.gyvex.ezafk.EzAfk;
import com.gyvex.ezafk.bootstrap.Registry;
import com.gyvex.ezafk.manager.AfkZoneManager;
import com.gyvex.ezafk.manager.AfkZoneRewardManager;
import com.gyvex.ezafk.state.AfkActivationMode;
import com.gyvex.ezafk.state.AfkReason;
import com.gyvex.ezafk.state.AfkState;
import org.bukkit.Location;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;
import org.mockbukkit.mockbukkit.world.WorldMock;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/** Boots the real plugin on a mock server. */
public abstract class PluginTestBase {
    protected ServerMock server;
    protected EzAfk plugin;
    protected WorldMock world;

    @BeforeEach
    void startServer() {
        server = MockBukkit.mock();
        world = server.addSimpleWorld("world");
        plugin = MockBukkit.load(EzAfk.class);
    }

    @AfterEach
    void stopServer() {
        AfkZoneRewardManager.reset();
        AfkState.afkPlayers.clear();
        MockBukkit.unmock();
    }

    /** A player standing inside the zone written by {@link #writeZone}. */
    protected PlayerMock playerInZone() {
        PlayerMock player = server.addPlayer();
        player.teleport(new Location(world, 5, 65, 5));
        return player;
    }

    protected void afk(PlayerMock player) {
        AfkState.markAfk(plugin, player, AfkReason.MANUAL, null, AfkActivationMode.STANDARD);
    }

    protected void writeZonesFile(String yaml) {
        try {
            Files.writeString(new File(plugin.getDataFolder(), "zones.yml").toPath(), yaml, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new AssertionError(e);
        }
    }

    /** Writes and loads one zone; {@code reward} holds the lines below {@code reward:}. */
    protected void writeZone(String reward) {
        writeZonesFile("""
                enabled: true
                regions:
                  - name: pool
                    world: world
                    x1: 0
                    y1: 60
                    z1: 0
                    x2: 10
                    y2: 70
                    z2: 10
                    reward:
                """ + reward.indent(6));
        Registry.get().reloadZonesConfig();
        AfkZoneManager.load(plugin);
    }

    /** Runs the reward tick once to start the timer and again after the one second interval. */
    protected void payOneInterval() {
        AfkZoneRewardManager.processRewards();
        try {
            Thread.sleep(1050);
        } catch (InterruptedException e) {
            throw new AssertionError(e);
        }
        AfkZoneRewardManager.processRewards();
    }

    /** An interface stub; methods the handler does not answer return null. */
    protected static <T> T stub(Class<T> type, java.util.function.BiFunction<String, Object[], Object> handler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type},
                (proxy, method, args) -> switch (method.getName()) {
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == args[0];
                    case "toString" -> type.getSimpleName() + " stub";
                    default -> handler.apply(method.getName(), args);
                }));
    }
}
