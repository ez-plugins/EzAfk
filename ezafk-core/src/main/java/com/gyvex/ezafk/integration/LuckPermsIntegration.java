package com.gyvex.ezafk.integration;

import com.gyvex.ezafk.state.AfkState;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.context.ContextCalculator;
import net.luckperms.api.context.ContextConsumer;
import net.luckperms.api.context.ContextSet;
import net.luckperms.api.context.ImmutableContextSet;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.jetbrains.annotations.NotNull;

/** Exposes the {@code ezafk:afk} LuckPerms context. */
public class LuckPermsIntegration extends Integration {
    private static final String KEY = "ezafk:afk";

    private LuckPerms luckPerms;
    private ContextCalculator<Player> calculator;

    @Override
    public void load() {
        RegisteredServiceProvider<LuckPerms> provider =
                Bukkit.getServicesManager().getRegistration(LuckPerms.class);
        if (provider == null) return;

        luckPerms = provider.getProvider();
        calculator = new ContextCalculator<Player>() {
            @Override
            public void calculate(@NotNull Player target, @NotNull ContextConsumer consumer) {
                consumer.accept(KEY, String.valueOf(AfkState.isAfk(target.getUniqueId())));
            }

            @Override
            public @NotNull ContextSet estimatePotentialContexts() {
                return ImmutableContextSet.builder().add(KEY, "true").add(KEY, "false").build();
            }
        };
        luckPerms.getContextManager().registerCalculator(calculator);
        isSetup = true;
    }

    @Override
    public void unload() {
        if (luckPerms != null && calculator != null) {
            luckPerms.getContextManager().unregisterCalculator(calculator);
        }
        calculator = null;
        isSetup = false;
    }

    public void update(Player player) {
        luckPerms.getContextManager().signalContextUpdate(player);
    }
}
