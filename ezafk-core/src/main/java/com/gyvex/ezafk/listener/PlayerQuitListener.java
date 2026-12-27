package com.gyvex.ezafk.listener;

import com.gyvex.ezafk.bootstrap.Registry;
import com.gyvex.ezafk.manager.AfkZoneRewardManager;
import com.gyvex.ezafk.manager.EconomyManager;
import com.gyvex.ezafk.manager.AfkTimeManager;
import com.gyvex.ezafk.manager.ZoneRewardStatsManager;
import com.gyvex.ezafk.state.AfkState;
import com.gyvex.ezafk.zone.ZoneCache;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.UUID;

public class PlayerQuitListener implements Listener {
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        UUID playerId = player.getUniqueId();
        Registry.get().getPresenceManager().clear(player);
        if (Registry.get().getParticleManager() != null) {
            Registry.get().getParticleManager().forget(playerId);
        }
        AfkTimeManager.flushActiveSessions(java.util.Map.of(playerId, System.currentTimeMillis()));

        // Ensure any stored zone positions are cleared when the player quits
        ZoneCache.clearPositions(playerId);
        MoveListener.clearZoneState(playerId);

        // Clean up zone reward countdowns and session stats
        AfkZoneRewardManager.stopAllZoneCountdowns(playerId);
        ZoneRewardStatsManager.clearPlayer(playerId);

        if (!AfkState.afkPlayers.contains(playerId)) {
            AfkState.forgetDisplayName(playerId);
            EconomyManager.onDisable(playerId);
            return;
        }

        AfkState.afkPlayers.remove(playerId);
        AfkState.forgetDisplayName(playerId);
        EconomyManager.onDisable(playerId);
    }
}
