package com.gyvex.ezafk.gui;

import com.gyvex.ezafk.bootstrap.Registry;
import com.gyvex.ezafk.compatibility.LoreUtil;
import com.gyvex.ezafk.compatibility.inventory.InventoryCompat;
import com.gyvex.ezafk.manager.MessageManager;
import com.gyvex.ezafk.manager.ParticleManager;
import com.gyvex.ezafk.particle.ParticleEffect;
import com.gyvex.ezafk.particle.ParticleSpawner;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Inventory GUI where players pick their AFK particle effect. Effects are listed by priority
 * (highest first); effects the player lacks permission for are shown as locked.
 */
public class ParticleSelectorGui implements Listener {

    private static final int MAX_INVENTORY_SIZE = 54;
    private static final String DEFAULT_TITLE = "&8AFK Particles";

    /** Per-viewer map of inventory slot to effect id for the currently open menu. */
    private static final Map<UUID, Map<Integer, String>> openMenus = new HashMap<>();

    public static void open(Player player) {
        ParticleManager manager = Registry.get().getParticleManager();
        List<ParticleEffect> effects = manager.getEffects();

        int shown = Math.min(effects.size(), MAX_INVENTORY_SIZE);
        if (effects.size() > MAX_INVENTORY_SIZE) {
            Registry.get().getLogger().warning("particles.yml defines " + effects.size()
                    + " effects but the GUI only fits " + MAX_INVENTORY_SIZE + "; lowest priority ones are hidden.");
        }
        int size = Math.max(9, ((shown + 8) / 9) * 9);

        Inventory inventory = InventoryCompat.createInventory(null, size, title());
        populate(inventory, player);
        player.openInventory(inventory);
    }

    private static String title() {
        return MessageManager.getMessage("particles.gui.title", DEFAULT_TITLE);
    }

    /** (Re)fills the inventory for the player, recording which slot maps to which effect. */
    private static void populate(Inventory inventory, Player player) {
        ParticleManager manager = Registry.get().getParticleManager();
        List<ParticleEffect> effects = manager.getEffects();
        Optional<ParticleEffect> active = manager.resolveEffect(player.getUniqueId(), player::hasPermission);

        Map<Integer, String> slots = new HashMap<>();
        inventory.clear();
        for (int i = 0; i < effects.size() && i < inventory.getSize(); i++) {
            ParticleEffect effect = effects.get(i);
            boolean unlocked = ParticleManager.canUse(player::hasPermission, effect);
            boolean selected = active.isPresent() && active.get().getId().equals(effect.getId());
            inventory.setItem(i, createIcon(player, effect, unlocked, selected));
            slots.put(i, effect.getId());
        }
        openMenus.put(player.getUniqueId(), slots);
    }

    private static ItemStack createIcon(Player player, ParticleEffect effect, boolean unlocked, boolean selected) {
        Material material = Material.matchMaterial(effect.getIcon());
        if (material == null) {
            material = Material.NETHER_STAR;
        }
        if (!unlocked) {
            String lockedName = Registry.get().getConfigManager().getParticlesConfig()
                    .getString("gui.locked-material", "BARRIER");
            Material locked = Material.matchMaterial(lockedName);
            material = locked != null ? locked : Material.BARRIER;
        }

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return item;
        }

        Map<String, String> placeholders = Map.of("effect", stripColor(effect.getDisplayName()));
        List<String> lore = new ArrayList<>(effect.getDescription());
        lore.add("");
        if (!unlocked) {
            lore.add(MessageManager.getMessage("particles.gui.locked", "&cLocked", placeholders));
        } else if (selected) {
            lore.add(MessageManager.getMessage("particles.gui.selected", "&aSelected", placeholders));
        } else {
            lore.add(MessageManager.getMessage("particles.gui.click-to-select", "&eClick to select", placeholders));
        }

        String name = unlocked ? effect.getDisplayName() : "&c" + stripColor(effect.getDisplayName());
        LoreUtil.setDisplayName(meta, name, player, Registry.get().getLogger());
        LoreUtil.setLore(meta, lore, player, Registry.get().getLogger());
        item.setItemMeta(meta);
        return item;
    }

    private static String stripColor(String text) {
        return text == null ? "" : text.replaceAll("(?i)[&§][0-9a-fk-or]", "");
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        Player player = (Player) event.getWhoClicked();
        Map<Integer, String> slots = openMenus.get(player.getUniqueId());
        if (slots == null || !InventoryCompat.getInventoryTitle(event).equals(title())) {
            return;
        }

        event.setCancelled(true); // never let players take items out of the menu

        if (event.getClickedInventory() == null || event.getView().getTopInventory() != event.getClickedInventory()) {
            return;
        }

        String effectId = slots.get(event.getSlot());
        if (effectId == null) {
            return;
        }

        ParticleManager manager = Registry.get().getParticleManager();
        Optional<ParticleEffect> effect = manager.getCatalog().get(effectId);
        if (effect.isEmpty()) {
            return;
        }

        Map<String, String> placeholders = Map.of("effect", stripColor(effect.get().getDisplayName()));

        if (!player.hasPermission("ezafk.particles")) {
            MessageManager.sendMessage(player, "particles.no-permission", "&cYou don't have permission to choose AFK particles.");
            player.closeInventory();
            return;
        }

        if (!manager.select(player.getUniqueId(), effectId, player::hasPermission)) {
            MessageManager.sendMessage(player, "particles.locked", "&cYou haven't unlocked the %effect% effect.", placeholders);
            return;
        }

        MessageManager.sendMessage(player, "particles.selected", "&aYour AFK particle effect is now &e%effect%&a.", placeholders);
        ParticleSpawner.play(player, effect.get()); // preview
        populate(event.getView().getTopInventory(), player);
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (event.getPlayer() instanceof Player
                && openMenus.containsKey(event.getPlayer().getUniqueId())
                && InventoryCompat.getInventoryTitle(event).equals(title())) {
            openMenus.remove(event.getPlayer().getUniqueId());
        }
    }
}
