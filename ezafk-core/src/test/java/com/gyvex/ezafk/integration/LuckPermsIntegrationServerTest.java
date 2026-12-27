package com.gyvex.ezafk.integration;

import com.gyvex.ezafk.manager.IntegrationManager;
import com.gyvex.ezafk.support.PluginTestBase;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.context.ContextCalculator;
import net.luckperms.api.context.ContextManager;
import org.bukkit.entity.Player;
import org.bukkit.plugin.ServicePriority;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class LuckPermsIntegrationServerTest extends PluginTestBase {

    @Test
    @SuppressWarnings("unchecked")
    void reportsTheAfkContext() {
        List<ContextCalculator<Player>> calculators = new ArrayList<>();
        List<Object> updates = new ArrayList<>();
        ContextManager contexts = stub(ContextManager.class, (method, args) -> {
            if (method.equals("registerCalculator")) calculators.add((ContextCalculator<Player>) args[0]);
            if (method.equals("unregisterCalculator")) calculators.remove(args[0]);
            if (method.equals("signalContextUpdate")) updates.add(args[0]);
            return null;
        });
        server.getServicesManager().register(LuckPerms.class,
                stub(LuckPerms.class, (method, args) -> contexts),
                MockBukkit.createMockPlugin("LuckPerms"), ServicePriority.Normal);
        LuckPermsIntegration integration = new LuckPermsIntegration();
        integration.load();
        IntegrationManager.addIntegration("luckperms", integration);
        var player = server.addPlayer();

        afk(player);

        assertEquals(List.of(player), updates);
        List<String> reported = new ArrayList<>();
        calculators.get(0).calculate(player, (key, value) -> reported.add(key + "=" + value));
        assertEquals(List.of("ezafk:afk=true"), reported);

        integration.unload();
        assertEquals(0, calculators.size());
        assertFalse(IntegrationManager.hasIntegration("luckperms"));
    }
}
