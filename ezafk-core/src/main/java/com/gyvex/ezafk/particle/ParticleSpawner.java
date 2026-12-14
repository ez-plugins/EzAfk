package com.gyvex.ezafk.particle;

import com.gyvex.ezafk.compatibility.ParticleCompat;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.entity.Player;

/**
 * Plays a {@link ParticleEffect} around a player.
 */
public final class ParticleSpawner {

    private ParticleSpawner() {
    }

    public static void play(Player player, ParticleEffect effect) {
        if (player == null || effect == null || effect.isNone()) {
            return;
        }
        if (effect.isClassic()) {
            playClassic(player);
            return;
        }

        Particle particle = ParticleCompat.resolve(effect.getParticleType());
        if (particle == null) {
            return; // not available on this server version
        }
        Location location = player.getLocation().add(0, effect.getYOffset(), 0);
        double spread = effect.getSpread();
        try {
            player.getWorld().spawnParticle(particle, location, effect.getCount(), spread, spread, spread, effect.getSpeed());
        } catch (IllegalArgumentException ignored) {
            // Particle types that need extra data (e.g. DUST, BLOCK) are not supported in particles.yml.
        }
    }

    /** The original AFK-enable animation, kept byte-for-byte equivalent for backwards compatibility. */
    private static void playClassic(Player player) {
        Particle happyVillager = ParticleCompat.getHappyVillager();

        if (happyVillager != null) {
            player.getWorld().spawnParticle(happyVillager, player.getLocation(), 20, 1, 1, 1, 0.1);
        }

        Particle blockParticle = ParticleCompat.getBlock();
        if (blockParticle != null) {
            try {
                // createBlockData() is available on MC 1.13+; guarded here as a safety net.
                Object blockData = Material.OAK_LOG.getClass().getMethod("createBlockData").invoke(Material.OAK_LOG);
                player.getWorld().spawnParticle(blockParticle, player.getLocation(), 30, 1, 1, 1, 1, blockData);
            } catch (Exception ignored) {
                player.getWorld().spawnParticle(blockParticle, player.getLocation(), 30, 1, 1, 1, 1);
            }
        }

        Particle cherryLeaves = ParticleCompat.getCherryLeaves();

        if (cherryLeaves != null) {
            player.getWorld().spawnParticle(cherryLeaves, player.getLocation().add(0, 2, 0), 20, 1, 1, 1, 0.1);
        }
    }
}
