package com.gyvex.ezafk.compatibility.display;

import org.bukkit.ChatColor;
import org.bukkit.entity.Display;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.util.Transformation;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;

/** Text display riding the player. Needs Minecraft 1.19.4+, so only load this class behind a check. */
public final class HologramCompat {
    private HologramCompat() {}

    public static boolean isSupported() {
        try {
            Class.forName("org.bukkit.entity.TextDisplay");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    /** Spawns the hologram and returns a handle that removes it. */
    public static Runnable show(Player player, String text) {
        TextDisplay display = player.getWorld().spawn(player.getLocation(), TextDisplay.class, spawned -> {
            spawned.setPersistent(false);
            spawned.setBillboard(Display.Billboard.CENTER);
            spawned.setText(ChatColor.translateAlternateColorCodes('&', text));
            spawned.setTransformation(new Transformation(new Vector3f(0f, 0.4f, 0f),
                    new AxisAngle4f(), new Vector3f(1f, 1f, 1f), new AxisAngle4f()));
        });
        player.addPassenger(display);
        return display::remove;
    }
}
