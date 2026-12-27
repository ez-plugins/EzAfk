package com.gyvex.ezafk.listener;

import com.gyvex.ezafk.bootstrap.Registry;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

/** A riding hologram can block teleports, so drop it before the player moves or dies. */
public class HologramListener implements Listener {
    @EventHandler(priority = EventPriority.LOWEST)
    public void onTeleport(PlayerTeleportEvent event) {
        Registry.get().getPresenceManager().removeHologram(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Registry.get().getPresenceManager().removeHologram(event.getEntity().getUniqueId());
    }
}
