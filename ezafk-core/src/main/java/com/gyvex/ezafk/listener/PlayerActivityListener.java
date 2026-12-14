package com.gyvex.ezafk.listener;

import com.gyvex.ezafk.EzAfk;
import com.gyvex.ezafk.bootstrap.Registry;
import com.gyvex.ezafk.state.ActivityPatterns;
import com.gyvex.ezafk.state.LastActiveState;
import org.bukkit.Location;
import org.bukkit.event.block.Action;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerInteractEvent;

public class PlayerActivityListener implements Listener {

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        // Stepping on plates / farmland is not deliberate input and can be triggered without the player.
        if (event.getAction() == Action.PHYSICAL) {
            return;
        }
        if (isRepetitiveInput(event)) {
            return;
        }
        LastActiveState.update(event.getPlayer());
    }

    @SuppressWarnings("deprecation") // AsyncPlayerChatEvent deprecated in Paper 1.19+; still fires on all supported versions
    @EventHandler
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        LastActiveState.update(event.getPlayer());
    }

    @EventHandler
    public void onPlayerCommand(PlayerCommandPreprocessEvent event) {
        LastActiveState.update(event.getPlayer());
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        HumanEntity human = event.getWhoClicked();

        if (!(human instanceof Player)) {
            return;
        }
        Player player = (Player) human;

        if (event.getClickedInventory() == null) {
            return;
        }

        if (event.getView().getTopInventory().equals(event.getClickedInventory())) {
            LastActiveState.update(player);
        }
    }

    /** Auto-clickers repeat interactions with a bit-identical view direction. */
    private boolean isRepetitiveInput(PlayerInteractEvent event) {
        EzAfk plugin = Registry.get().getPlugin();
        if (plugin == null || !plugin.getConfig().getBoolean("afk.anti.repetitive-input")) {
            return false;
        }
        int threshold = Math.max(5, plugin.getConfig().getInt("afk.anti.repetitive-input-threshold", 30));
        Location loc = event.getPlayer().getLocation();
        return !ActivityPatterns.isGenuineInput(event.getPlayer().getUniqueId(), loc.getYaw(), loc.getPitch(), threshold);
    }
}
